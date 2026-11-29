package com.example.viewer.core.data.repo

import com.example.viewer.core.data.db.DocumentDao
import com.example.viewer.core.data.db.DocumentEntity
import com.example.viewer.core.data.db.MetricDao
import com.example.viewer.core.data.db.MetricEntity
import com.example.viewer.core.data.spool.SpoolDirs
import com.example.viewer.core.model.BridgePolicy
import com.example.viewer.core.model.DocStatus
import com.example.viewer.core.model.DocumentKind
import com.example.viewer.core.model.ReadingPosition
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DocumentRepository @Inject constructor(
    private val documents: DocumentDao,
    private val metrics: MetricDao,
    private val dirs: SpoolDirs,
) {
    private val fingerprints = Mutex()
    private val json = Json { ignoreUnknownKeys = true }

    fun observeHistory(): Flow<List<DocumentEntity>> = documents.observeAll()

    suspend fun get(id: Long): DocumentEntity? = documents.get(id)

    suspend fun touchOnOpen(id: Long, now: Long = System.currentTimeMillis()): DocumentEntity? {
        val row = documents.get(id) ?: return null
        val updated = row.copy(
            lastOpenedAt = now,
            ttlExpiresAt = BridgePolicy.ttlExpiresAt(now),
        )
        documents.upsert(updated)
        return updated
    }

    suspend fun savePosition(id: Long, position: ReadingPosition, progress: Float) {
        val row = documents.get(id) ?: return
        val auto = when {
            row.pinned -> row.autoPinned
            BridgePolicy.clearAutoPin(progress) -> false
            BridgePolicy.autoPinForProgress(progress) -> true
            else -> row.autoPinned
        }
        documents.upsert(
            row.copy(
                positionJson = json.encodeToString(position),
                progress = progress.coerceIn(0f, 1f),
                autoPinned = auto,
            ),
        )
        enforceAutoPinCap()
    }

    fun decodePosition(raw: String?): ReadingPosition? =
        raw?.let { json.decodeFromString<ReadingPosition>(it) }

    suspend fun setUserPin(id: Long, pinned: Boolean) {
        val row = documents.get(id) ?: return
        documents.upsert(row.copy(pinned = pinned))
    }

    suspend fun removeFromHistory(id: Long) {
        val row = documents.get(id) ?: return
        row.spoolKey?.let { java.io.File(dirs.snapshots, it).delete() }
        documents.delete(id)
    }

    suspend fun insert(entity: DocumentEntity): Long = documents.upsert(entity)

    suspend fun reuseOrInsert(candidate: DocumentEntity): Long = fingerprints.withLock {
        if (candidate.kind == DocumentKind.LIBRARY) {
            val existing = documents.byUri(candidate.uri)
            if (existing != null) return existing.documentId
            return documents.upsert(candidate)
        }
        val level = com.example.viewer.core.model.Fingerprints.level(candidate.fingerprint)
        if (level == com.example.viewer.core.model.FingerprintLevel.QUICK) {
            val matches = documents.byFingerprint(candidate.fingerprint)
                .filter { BridgePolicy.sizesMatch(it.sizeBytes, candidate.sizeBytes) }
            if (matches.isNotEmpty()) return matches.minBy { it.createdAt }.documentId
        }
        if (level == com.example.viewer.core.model.FingerprintLevel.FULL) {
            val matches = documents.byFingerprint(candidate.fingerprint)
            if (matches.isNotEmpty()) return matches.minBy { it.createdAt }.documentId
        }
        documents.upsert(candidate)
    }

    suspend fun upgradeToFull(documentId: Long, fullFingerprint: String, spoolKey: String, size: Long) {
        fingerprints.withLock {
            val row = documents.get(documentId) ?: return
            val older = documents.byFingerprint(fullFingerprint).filter { it.documentId != documentId }
            if (older.isNotEmpty()) {
                val keep = older.minBy { it.createdAt }
                java.io.File(dirs.snapshots, spoolKey).delete()
                documents.delete(documentId)
                documents.upsert(keep.copy(status = DocStatus.READY, spoolKey = keep.spoolKey ?: spoolKey))
                return
            }
            documents.upsert(
                row.copy(
                    fingerprint = fullFingerprint,
                    status = DocStatus.READY,
                    spoolKey = spoolKey,
                    sizeBytes = size,
                ),
            )
        }
    }

    suspend fun markOriginalOnly(id: Long) {
        val row = documents.get(id) ?: return
        row.spoolKey?.let { java.io.File(dirs.snapshots, it).delete() }
        documents.upsert(row.copy(status = DocStatus.ORIGINAL_ONLY, spoolKey = null))
    }

    suspend fun markFailed(id: Long) {
        val row = documents.get(id) ?: return
        documents.upsert(row.copy(status = DocStatus.FAILED))
    }

    suspend fun expireDue(now: Long) {
        documents.expired(now).forEach { row ->
            row.spoolKey?.let { java.io.File(dirs.snapshots, it).delete() }
            documents.upsert(row.copy(status = DocStatus.ORIGINAL_ONLY, spoolKey = null))
        }
    }

    suspend fun clearUnpinnedCopies() {
        documents.all().forEach { row ->
            if (!row.pinned && row.spoolKey != null) {
                java.io.File(dirs.snapshots, row.spoolKey).delete()
                documents.upsert(row.copy(spoolKey = null, status = DocStatus.ORIGINAL_ONLY))
            }
        }
    }

    suspend fun liveSpoolKeys(): Set<String> = documents.all().mapNotNull { it.spoolKey }.toSet()

    suspend fun increment(name: String, dimension: String, amount: Long = 1L) {
        val day = dayStamp()
        val current = metrics.one(name, dimension, day)?.value ?: 0L
        metrics.upsert(MetricEntity(name, dimension, day, current + amount))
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
        var rows = documents.autoPinnedOldest()
        fun bytes() = rows.sumOf { it.sizeBytes ?: 0L }
        while (bytes() > BridgePolicy.AUTO_PIN_CAP_BYTES && rows.isNotEmpty()) {
            val oldest = rows.first()
            documents.upsert(oldest.copy(autoPinned = false))
            rows = rows.drop(1)
        }
    }

    private fun dayStamp(): String =
        DateTimeFormatter.ISO_LOCAL_DATE.format(Instant.now().atZone(ZoneOffset.UTC))
}
