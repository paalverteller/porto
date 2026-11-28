package com.example.viewer.core.io

import android.net.Uri
import android.os.ParcelFileDescriptor
import com.example.viewer.core.model.EngineResult
import com.example.viewer.core.model.IngestedDocument
import kotlinx.coroutines.CoroutineDispatcher
import java.io.BufferedInputStream
import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

interface FileSource {
    val uri: String
    val displayName: String
    val mimeType: String?
    val sizeBytes: Long?
    val lastModified: Long?
    suspend fun peekHeader(bytes: Int = 8192): ByteArray
    suspend fun openBufferedStream(): BufferedInputStream
    suspend fun requireSeekableDescriptor(
        onProgress: (Long, Long?) -> Unit = { _, _ -> },
    ): ParcelFileDescriptor
}

interface DocumentIngestor {
    suspend fun ingest(uri: Uri, intentFlags: Int): EngineResult<IngestedDocument>
}

interface TextShareIngestor {
    suspend fun ingestText(text: String, displayName: String): EngineResult<IngestedDocument>
}
