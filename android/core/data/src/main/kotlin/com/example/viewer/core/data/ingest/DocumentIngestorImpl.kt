package com.example.viewer.core.data.ingest

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.viewer.core.data.db.DocumentEntity
import com.example.viewer.core.data.repo.DocumentRepository
import com.example.viewer.core.io.DocumentIngestor
import com.example.viewer.core.io.TextShareIngestor
import com.example.viewer.core.model.BridgePolicy
import com.example.viewer.core.model.DocStatus
import com.example.viewer.core.model.DocumentKind
import com.example.viewer.core.model.EngineError
import com.example.viewer.core.model.EngineException
import com.example.viewer.core.model.EngineResult
import com.example.viewer.core.model.Fingerprints
import com.example.viewer.core.model.IngestedDocument
import com.example.viewer.core.model.engineCall
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DocumentIngestorImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: DocumentRepository,
) : DocumentIngestor, TextShareIngestor {
    override suspend fun ingest(uri: Uri, intentFlags: Int): EngineResult<IngestedDocument> = engineCall {
        if (uri.scheme != "content") throw EngineException(EngineError.Rejected)
        val own = context.packageName + ".reports"
        if (uri.authority == own || uri.authority?.startsWith(context.packageName) == true &&
            uri.authority?.contains("reports") == true
        ) {
            throw EngineException(EngineError.Rejected)
        }
        val meta = readMeta(uri)
        val header = context.contentResolver.openInputStream(uri)?.use { input ->
            val buf = ByteArray(BridgePolicy.HEADER_BYTES)
            val n = input.read(buf)
            if (n <= 0) ByteArray(0) else buf.copyOf(n)
        } ?: throw EngineException(EngineError.NotFound)
        val small = meta.size != null && meta.size <= BridgePolicy.SMALL_FILE_BYTES
        val fingerprint = if (small) {
            val all = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: throw EngineException(EngineError.NotFound)
            Fingerprints.full(Fingerprints.sha256(all))
        } else {
            Fingerprints.quick(meta.size, header)
        }
        val now = System.currentTimeMillis()
        val id = repository.reuseOrInsert(
            DocumentEntity(
                uri = uri.toString(),
                kind = DocumentKind.TRANSIENT,
                status = DocStatus.READY,
                spoolKey = null,
                displayName = meta.name ?: "file",
                mimeType = context.contentResolver.getType(uri),
                sizeBytes = meta.size,
                sourceLastModified = null,
                fingerprint = fingerprint,
                createdAt = now,
                lastOpenedAt = now,
                positionJson = null,
                ttlExpiresAt = BridgePolicy.ttlExpiresAt(now),
            ),
        )
        IngestedDocument(id, DocumentKind.TRANSIENT, DocStatus.READY, null)
    }

    override suspend fun ingestText(text: String, displayName: String): EngineResult<IngestedDocument> = engineCall {
        val bytes = text.toByteArray()
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        val now = System.currentTimeMillis()
        val id = repository.reuseOrInsert(
            DocumentEntity(
                uri = "share-text:$now",
                kind = DocumentKind.TRANSIENT,
                status = DocStatus.READY,
                spoolKey = null,
                displayName = displayName,
                mimeType = "text/plain",
                sizeBytes = bytes.size.toLong(),
                sourceLastModified = now,
                fingerprint = Fingerprints.full(Fingerprints.hex(digest)),
                createdAt = now,
                lastOpenedAt = now,
                positionJson = null,
                ttlExpiresAt = BridgePolicy.ttlExpiresAt(now),
                detectedFormat = "txt",
            ),
        )
        IngestedDocument(id, DocumentKind.TRANSIENT, DocStatus.READY, null)
    }

    private fun readMeta(uri: Uri): Meta {
        val cursor = context.contentResolver.query(uri, null, null, null, null) ?: return Meta(null, null)
        cursor.use {
            if (!it.moveToFirst()) return Meta(null, null)
            val nameIdx = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIdx = it.getColumnIndex(OpenableColumns.SIZE)
            val name = if (nameIdx >= 0) it.getString(nameIdx) else null
            val size = if (sizeIdx >= 0 && !it.isNull(sizeIdx)) it.getLong(sizeIdx) else null
            return Meta(name, size)
        }
    }

    private data class Meta(val name: String?, val size: Long?)
}
