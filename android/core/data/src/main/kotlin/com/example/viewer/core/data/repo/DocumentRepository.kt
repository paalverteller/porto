package com.example.viewer.core.data.repo

import androidx.room.withTransaction
import com.example.viewer.core.data.db.DocumentEntity
import com.example.viewer.core.data.db.MetricEntity
import com.example.viewer.core.data.db.PortoDatabase
import com.example.viewer.core.data.spool.SpoolDirs
import com.example.viewer.core.io.IoDispatcher
import com.example.viewer.core.model.BridgePolicy
import com.example.viewer.core.model.DocStatus
import com.example.viewer.core.model.DocumentKind
import com.example.viewer.core.model.FingerprintLevel
import com.example.viewer.core.model.Fingerprints
import com.example.viewer.core.model.ReadingPosition
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.security.MessageDigest
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DocumentRepository @Inject constructor(
    private val database: PortoDatabase,
    private val dirs: SpoolDirs,
    @IoDispatcher private val io: CoroutineDispatcher,
) {
    private val documents = database.documents()
    private val metrics = database.metrics()
    private val mutation = Mutex()
    private val json = Json { ignoreUnknownKeys = true }

    private val oldestFirst = compareBy<DocumentEntity> { it.createdAt }
        .thenBy { it.documentId }

    private val validKey =
        Regex("[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}")

    private val fullIdentity = Regex("f1:[0-9a-f]{64}")

    fun observeHistory(): Flow<List<DocumentEntity>> = documents.observeAll()

    suspend fun get(id: Long): DocumentEntity? = documents.get(id)

    suspend fun touchOnOpen(
        id: Long,
        now: Long = System.currentTimeMillis(),
    ): DocumentEntity? = change {
        val row = documents.get(id) ?: return@change null
        val updated = normalizeSnapshot(row).copy(
            lastOpenedAt = now,
            ttlExpiresAt = BridgePolicy.ttlExpiresAt(now),
        )
        documents.upsert(updated)
        updated
    }

    suspend fun savePosition(id: Long, position: ReadingPosition, progress: Float) {
        if (!progress.isFinite()) return
        val bounded = progress.coerceIn(0f, 1f)
        val encoded = json.encodeToString(position)
        change {
            documents.updatePosition(
                id,
                encoded,
                bounded,
                BridgePolicy.autoPinForProgress(bounded),
            )
            enforceAutoPinCap()
        }
    }

    fun decodePosition(raw: String?): ReadingPosition? {
        if (raw.isNullOrBlank()) return null
        return try {
            json.decodeFromString<ReadingPosition>(raw)
        } catch (expected: SerializationException) {
            null
        } catch (expected: IllegalArgumentException) {
            null
        }
    }

    suspend fun setUserPin(id: Long, pinned: Boolean) {
        change { documents.updateUserPin(id, pinned) }
    }

    suspend fun removeFromHistory(id: Long) {
        change {
            val row = documents.get(id) ?: return@change
            documents.delete(id)
            retire(row.spoolKey)
        }
    }

    suspend fun insert(entity: DocumentEntity): Long = change {
        require(entity.documentId == 0L)
        documents.upsert(normalizeSnapshot(entity))
    }

    suspend fun reuseOrInsert(candidate: DocumentEntity): Long = change {
        require(candidate.documentId == 0L)
        val safe = normalizeSnapshot(candidate)
        if (safe.kind == DocumentKind.LIBRARY) {
            return@change reuseLibrary(safe)
        }
        val level = Fingerprints.level(safe.fingerprint)
        if (level != FingerprintLevel.FULL || !fullIdentity.matches(safe.fingerprint)) {
            return@change documents.upsert(safe)
        }
        val existing = documents.byFingerprint(safe.fingerprint)
            .filter { it.kind == DocumentKind.TRANSIENT }
            .minWithOrNull(oldestFirst)
            ?: return@change documents.upsert(safe)

        val previous = normalizeSnapshot(existing)
        val key = previous.spoolKey ?: safe.spoolKey
        val latest = maxOf(previous.lastOpenedAt, safe.lastOpenedAt)
        val updated = previous.copy(
            lastOpenedAt = latest,
            ttlExpiresAt = BridgePolicy.ttlExpiresAt(latest),
            status = if (key != null) DocStatus.READY else safe.status,
            spoolKey = key,
            sizeBytes = if (key == safe.spoolKey) safe.sizeBytes else previous.sizeBytes,
            pinned = previous.pinned || safe.pinned,
        )
        documents.upsert(updated)
        if (safe.spoolKey != key) retire(safe.spoolKey)
        updated.documentId
    }

    private suspend fun reuseLibrary(candidate: DocumentEntity): Long {
        val previous = documents.libraryByUri(candidate.uri)
            ?: return documents.upsert(candidate)
        val changed = previous.fingerprint != candidate.fingerprint
        val latest = maxOf(previous.lastOpenedAt, candidate.lastOpenedAt)
        val updated = previous.copy(
            displayName = candidate.displayName,
            mimeType = candidate.mimeType,
            sizeBytes = candidate.sizeBytes,
            sourceLastModified = candidate.sourceLastModified,
            fingerprint = candidate.fingerprint,
            lastOpenedAt = latest,
            ttlExpiresAt = BridgePolicy.ttlExpiresAt(latest),
            positionJson = if (changed) null else previous.positionJson,
            progress = if (changed) 0f else previous.progress,
            autoPinned = if (changed) false else previous.autoPinned,
            detectedFormat = if (changed) candidate.detectedFormat else previous.detectedFormat,
            status = candidate.status,
        )
        documents.upsert(updated)
        return updated.documentId
    }

    suspend fun upgradeToFull(
        documentId: Long,
        fullFingerprint: String,
        spoolKey: String,
        size: Long,
    ) {
        withContext(io) {
            mutation.withLock {
                val incoming = snapshotFile(spoolKey)
                val valid = incoming != null &&
                    fullIdentity.matches(fullFingerprint) &&
                    validContent(incoming, size, fullFingerprint)

                if (!valid) {
                    database.withTransaction {
                        repairMissing(documentId)
                    }
                    return@withLock
                }

                val retirements = Retirements()
                val rows = documents.byFingerprint(fullFingerprint)
                    .filter { it.kind == DocumentKind.TRANSIENT }
                val verified = verifiedKeys(rows, size, fullFingerprint)
                val context = currentCoroutineContext()
                context.ensureActive()

                database.withTransaction {
                    val row = documents.get(documentId)
                    if (row == null || row.kind != DocumentKind.TRANSIENT) {
                        return@withTransaction
                    }
                    val existingFull = Fingerprints.level(row.fingerprint) == FingerprintLevel.FULL
                    if (existingFull && row.fingerprint != fullFingerprint) {
                        return@withTransaction
                    }
                    if (!usable(spoolKey, size)) {
                        repairMissing(documentId)
                        return@withTransaction
                    }
                    mergeFull(row, fullFingerprint, spoolKey, size, verified, retirements)
                    enforceAutoPinCap()
                }
                cleanup(retirements)
            }
        }
    }

    private suspend fun mergeFull(
        incoming: DocumentEntity,
        fingerprint: String,
        incomingKey: String,
        size: Long,
        verified: Set<String>,
        retirements: Retirements,
    ) {
        val matches = documents.byFingerprint(fingerprint)
            .filter { it.kind == DocumentKind.TRANSIENT }
        val rows = (matches + incoming)
            .distinctBy { it.documentId }
            .sortedWith(oldestFirst)

        val keeper = rows.first()
        val chosen = rows.mapNotNull { it.spoolKey }
            .firstOrNull { it in verified && usable(it, size) }
            ?: incomingKey
        val latest = rows.maxOf { it.lastOpenedAt }

        val retained = keeper.copy(
            fingerprint = fingerprint,
            status = DocStatus.READY,
            spoolKey = chosen,
            sizeBytes = size,
            lastOpenedAt = latest,
            ttlExpiresAt = BridgePolicy.ttlExpiresAt(latest),
            pinned = rows.any { it.pinned },
        )

        documents.upsert(retained)
        rows.drop(1).forEach { documents.delete(it.documentId) }
        rows.mapNotNull { it.spoolKey }
            .filter { it != chosen }
            .forEach { retirements.retire(it) }

        if (incomingKey != chosen) retirements.retire(incomingKey)
    }

    private suspend fun verifiedKeys(
        rows: List<DocumentEntity>,
        size: Long,
        fingerprint: String,
    ): Set<String> {
        val verified = mutableSetOf<String>()
        for (key in rows.mapNotNull { it.spoolKey }.distinct()) {
            val file = snapshotFile(key)
            if (file != null && validContent(file, size, fingerprint)) {
                verified.add(key)
            }
        }
        return verified
    }

    private suspend fun validContent(file: File, size: Long, fingerprint: String): Boolean {
        if (size !in 0L..BridgePolicy.SNAPSHOT_LIMIT_BYTES) return false
        if (!file.isFile || file.length() != size) return false
        val digest = MessageDigest.getInstance("SHA-256")
        return try {
            if (!digestSnapshotContent(file, size, digest)) return false
            currentCoroutineContext().ensureActive()
            Fingerprints.full(Fingerprints.hex(digest.digest())) == fingerprint
        } catch (expected: IOException) {
            false
        } catch (expected: SecurityException) {
            false
        }
    }

    private suspend fun digestSnapshotContent(
        file: File,
        size: Long,
        digest: MessageDigest,
    ): Boolean {
        val task = currentCoroutineContext()
        return file.inputStream().buffered().use { input ->
            val buffer = ByteArray(64 * 1024)
            var remaining = size
            while (remaining > 0) {
                task.ensureActive()
                val count = input.read(buffer, 0, minOf(remaining, buffer.size.toLong()).toInt())
                if (count <= 0) return false
                digest.update(buffer, 0, count)
                remaining -= count
            }
            input.read() == -1
        }
    }

    suspend fun markOriginalOnly(id: Long) {
        change {
            val row = documents.get(id) ?: return@change
            detach(row)
        }
    }

    suspend fun markFailed(id: Long) {
        change {
            val row = documents.get(id) ?: return@change
            val safe = normalizeSnapshot(row)
            if (safe.spoolKey == null) {
                documents.upsert(safe.copy(status = DocStatus.FAILED))
            }
        }
    }

    suspend fun expireDue(now: Long) {
        change {
            documents.expired(now)
                .filter { it.kind == DocumentKind.TRANSIENT && it.spoolKey != null }
                .forEach { detach(it) }
        }
    }

    suspend fun clearUnpinnedCopies() {
        change {
            documents.all()
                .filter { it.kind == DocumentKind.TRANSIENT }
                .filter { !it.pinned && !it.autoPinned && it.spoolKey != null }
                .forEach { detach(it) }
        }
    }

    suspend fun reconcileMissingSnapshots(): Int = change {
        var repaired = 0
        for (row in documents.all()) {
            val safe = normalizeSnapshot(row)
            if (safe != row) {
                documents.upsert(safe)
                repaired++
            }
        }
        repaired
    }

    suspend fun liveSpoolKeys(): Set<String> = documents.liveKeys().toSet()

    suspend fun increment(name: String, dimension: String, amount: Long = 1L) {
        database.withTransaction {
            val day = dayStamp()
            val current = metrics.one(name, dimension, day)?.value ?: 0L
            metrics.upsert(MetricEntity(name, dimension, day, current + amount))
        }
    }

    suspend fun metricSnapshot(): Map<String, Map<String, Long>> {
        val grouped = linkedMapOf<String, MutableMap<String, Long>>()
        metrics.all().forEach { row ->
            val bucket = grouped.getOrPut(row.name) { linkedMapOf() }
            bucket["${row.dimension}@${row.dayBucket}"] = row.value
        }
        return grouped
    }

    private suspend fun enforceAutoPinCap() {
        val rows = documents.autoPinnedOldest().filter { it.spoolKey != null }
        var bytes = rows.sumOf { it.sizeBytes?.coerceAtLeast(0L) ?: 0L }
        for (row in rows) {
            if (bytes <= BridgePolicy.AUTO_PIN_CAP_BYTES) break
            documents.updateAutoPin(row.documentId, false)
            bytes -= row.sizeBytes?.coerceAtLeast(0L) ?: 0L
        }
    }

    private fun normalizeSnapshot(row: DocumentEntity): DocumentEntity {
        if (row.kind == DocumentKind.LIBRARY) return row
        val key = row.spoolKey
        if (key != null && usable(key, row.sizeBytes)) return row
        if (key == null && row.status != DocStatus.READY) return row
        return row.copy(status = DocStatus.ORIGINAL_ONLY, spoolKey = null)
    }

    private suspend fun repairMissing(id: Long) {
        val row = documents.get(id) ?: return
        val safe = normalizeSnapshot(row)
        if (row != safe) documents.upsert(safe)
    }

    private fun usable(key: String, size: Long?): Boolean {
        val file = snapshotFile(key) ?: return false
        if (!file.isFile || !file.canRead()) return false
        return size == null || file.length() == size
    }

    private fun snapshotFile(key: String): File? {
        if (!validKey.matches(key)) return null
        val parent = dirs.snapshots
        if (Files.isSymbolicLink(parent.toPath())) return null
        val file = File(parent, key)
        if (Files.isSymbolicLink(file.toPath())) return null
        return file
    }

    private class Retirements {
        val keys = linkedSetOf<String>()

        fun retire(key: String?) {
            if (key != null) keys.add(key)
        }
    }

    private suspend fun Retirements.detach(row: DocumentEntity) {
        documents.upsert(row.copy(status = DocStatus.ORIGINAL_ONLY, spoolKey = null))
        retire(row.spoolKey)
    }

    private suspend fun <T> change(block: suspend Retirements.() -> T): T =
        withContext(io) {
            mutation.withLock {
                val retirements = Retirements()
                val result = database.withTransaction { retirements.block() }
                cleanup(retirements)
                result
            }
        }

    private suspend fun cleanup(retirements: Retirements) {
        for (key in retirements.keys) {
            currentCoroutineContext().ensureActive()
            val file = snapshotFile(key) ?: continue
            if (documents.referenceCount(key) == 0 && file.isFile) {
                try {
                    file.delete()
                } catch (expected: SecurityException) {
                    // A failed cleanup must not invalidate committed document metadata.
                }
            }
        }
    }

    private fun dayStamp(): String =
        DateTimeFormatter.ISO_LOCAL_DATE.format(Instant.now().atZone(ZoneOffset.UTC))
}
