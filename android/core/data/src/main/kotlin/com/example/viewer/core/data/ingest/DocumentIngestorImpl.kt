package com.example.viewer.core.data.ingest

import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.OpenableColumns
import com.example.viewer.core.data.db.DocumentEntity
import com.example.viewer.core.data.repo.DocumentRepository
import com.example.viewer.core.data.spool.Spool
import com.example.viewer.core.data.spool.SpoolDirs
import com.example.viewer.core.io.DocumentIngestor
import com.example.viewer.core.io.IoDispatcher
import com.example.viewer.core.io.TextShareIngestor
import com.example.viewer.core.model.BridgePolicy
import com.example.viewer.core.model.DocStatus
import com.example.viewer.core.model.DocumentKind
import com.example.viewer.core.model.EngineError
import com.example.viewer.core.model.EngineException
import com.example.viewer.core.model.EngineResult
import com.example.viewer.core.model.Fingerprints
import com.example.viewer.core.model.IngestedDocument
import com.example.viewer.core.model.ReaderHeader
import com.example.viewer.core.model.SnapshotResult
import com.example.viewer.core.model.engineCall
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class DocumentIngestorImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: DocumentRepository,
    private val spool: Spool,
    private val dirs: SpoolDirs,
    @IoDispatcher private val io: CoroutineDispatcher,
) : DocumentIngestor, TextShareIngestor {
    private val ownAuthorities by lazy { providerAuthorities() }
    private val allowedAuthority = Regex("[A-Za-z0-9_.-]+")

    override suspend fun ingest(
        uri: Uri,
        intentFlags: Int,
    ): EngineResult<IngestedDocument> = withContext(io) {
        engineCall {
            validate(uri)
            val meta = readMeta(uri)
            val mime = readMime(uri)
            val task = currentCoroutineContext()
            task.ensureActive()
            val input = context.contentResolver.openInputStream(uri)
                ?: throw EngineException(EngineError.NotFound)

            input.buffered(BridgePolicy.HEADER_BYTES).use { stream ->
                stream.mark(BridgePolicy.HEADER_BYTES)
                val header = ReaderHeader.read(stream) { task.ensureActive() }
                stream.reset()
                val size = meta.size
                val snapshotEligible = size != null && size <= BridgePolicy.SNAPSHOT_LIMIT_BYTES
                val result = if (snapshotEligible) {
                    spool.spoolSnapshot(dirs.snapshots, stream)
                } else {
                    null
                }
                task.ensureActive()
                storeTransient(
                    uri.toString(),
                    meta.name ?: "file",
                    mime,
                    size,
                    header,
                    result,
                    null,
                )
            }
        }
    }

    override suspend fun ingestText(
        text: String,
        displayName: String,
    ): EngineResult<IngestedDocument> = withContext(io) {
        engineCall {
            if (text.length > BridgePolicy.SMALL_FILE_BYTES) {
                throw EngineException(EngineError.TooLarge(BridgePolicy.SMALL_FILE_BYTES))
            }
            val bytes = text.toByteArray(Charsets.UTF_8)
            if (bytes.size > BridgePolicy.SMALL_FILE_BYTES) {
                throw EngineException(EngineError.TooLarge(BridgePolicy.SMALL_FILE_BYTES))
            }
            val result = spool.spoolSnapshot(
                dirs.snapshots,
                ByteArrayInputStream(bytes),
                BridgePolicy.SMALL_FILE_BYTES,
            )
            if (result !is SnapshotResult.Copied) {
                throw EngineException(EngineError.TooLarge(BridgePolicy.SMALL_FILE_BYTES))
            }
            storeTransient(
                "share-text:${UUID.randomUUID()}",
                displayName.ifBlank { "document.txt" },
                "text/plain",
                bytes.size.toLong(),
                bytes.copyOf(minOf(bytes.size, BridgePolicy.HEADER_BYTES)),
                result,
                "txt",
            )
        }
    }

    private suspend fun storeTransient(
        uri: String,
        displayName: String,
        mime: String?,
        declaredSize: Long?,
        header: ByteArray,
        result: SnapshotResult?,
        format: String?,
    ): IngestedDocument {
        val handle = (result as? SnapshotResult.Copied)?.handle
        val now = System.currentTimeMillis()
        val fingerprint = if (handle != null) {
            Fingerprints.full(handle.sha256Hex)
        } else {
            Fingerprints.quick(declaredSize, header)
        }
        val status = if (handle != null) DocStatus.READY else DocStatus.ORIGINAL_ONLY
        val candidate = DocumentEntity(
            uri = uri,
            kind = DocumentKind.TRANSIENT,
            status = status,
            spoolKey = handle?.key,
            displayName = displayName,
            mimeType = mime,
            sizeBytes = handle?.sizeBytes ?: declaredSize,
            sourceLastModified = null,
            fingerprint = fingerprint,
            createdAt = now,
            lastOpenedAt = now,
            positionJson = null,
            ttlExpiresAt = BridgePolicy.ttlExpiresAt(now),
            detectedFormat = format,
        )
        currentCoroutineContext().ensureActive()
        val id = repository.reuseOrInsert(candidate)
        val saved = repository.get(id) ?: throw EngineException(EngineError.NotFound)
        return IngestedDocument(saved.documentId, saved.kind, saved.status, saved.spoolKey)
    }

    private fun validate(uri: Uri) {
        if (uri.scheme != "content") throw EngineException(EngineError.Rejected)
        val authority = uri.encodedAuthority ?: throw EngineException(EngineError.Rejected)
        if (authority != uri.authority || !allowedAuthority.matches(authority)) {
            throw EngineException(EngineError.Rejected)
        }
        if (authority.lowercase(Locale.ROOT) in ownAuthorities) {
            throw EngineException(EngineError.Rejected)
        }
    }

    @Suppress("DEPRECATION")
    private fun providerAuthorities(): Set<String> {
        val info = try {
            context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PROVIDERS)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (expected: Exception) {
            throw EngineException(EngineError.Rejected)
        }
        val all = info.providers.orEmpty().mapNotNull { it.authority }
        return (all + (context.packageName + ".reports"))
            .flatMap { it.split(';') }
            .map { it.trim().lowercase(Locale.ROOT) }
            .filter { it.isNotEmpty() }
            .toSet()
    }

    private fun readMime(uri: Uri): String? =
        try {
            context.contentResolver.getType(uri)
                ?.substringBefore(';')
                ?.trim()
                ?.lowercase(Locale.ROOT)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (expected: RuntimeException) {
            null
        }

    private fun readMeta(uri: Uri): Meta {
        val columns = arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)
        return try {
            context.contentResolver.query(uri, columns, null, null, null)?.use { cursor ->
                if (!cursor.moveToFirst()) return@use Meta(null, null)
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                val name = if (nameIndex >= 0 && !cursor.isNull(nameIndex)) {
                    cursor.getString(nameIndex)?.take(512)
                } else {
                    null
                }
                val size = if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                    cursor.getLong(sizeIndex).takeIf { it >= 0L }
                } else {
                    null
                }
                Meta(name, size)
            } ?: Meta(null, null)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (expected: SecurityException) {
            throw expected
        } catch (expected: RuntimeException) {
            Meta(null, null)
        }
    }

    private data class Meta(val name: String?, val size: Long?)
}
