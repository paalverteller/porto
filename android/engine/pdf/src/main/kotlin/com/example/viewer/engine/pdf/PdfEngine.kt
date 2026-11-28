package com.example.viewer.engine.pdf

import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.ext.SdkExtensions
import androidx.pdf.ExperimentalPdfApi
import androidx.pdf.PdfDocument
import androidx.pdf.PdfPasswordException
import androidx.pdf.RenderParams
import androidx.pdf.SandboxedPdfLoader
import com.example.viewer.core.io.FileSource
import com.example.viewer.core.model.Confidence
import com.example.viewer.core.model.DocumentMetadata
import com.example.viewer.core.model.DocumentSession
import com.example.viewer.core.model.EngineError
import com.example.viewer.core.model.EngineException
import com.example.viewer.core.model.EngineResult
import com.example.viewer.core.model.FormatSniffer
import com.example.viewer.core.model.ReadingPosition
import com.example.viewer.core.model.RenderConfig
import com.example.viewer.core.model.SessionCapability
import com.example.viewer.core.model.engineCall
import com.example.viewer.engine.api.DocumentEngine
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalPdfApi::class)
@Singleton
class PdfDocumentEngine @Inject constructor(
    @ApplicationContext private val context: Context,
) : DocumentEngine {
    override val id: String = "pdf"

    override fun sniff(header: ByteArray, name: String?, mime: String?): Confidence {
        val hit = FormatSniffer.sniff(header, name, mime)
        return if (hit.format == "pdf") hit.confidence else Confidence.NONE
    }

    override suspend fun open(source: FileSource, config: RenderConfig): EngineResult<DocumentSession> =
        openWithPassword(source, null)

    suspend fun openWithPassword(source: FileSource, password: String?): EngineResult<DocumentSession> = engineCall {
        val pfd = source.requireSeekableDescriptor()
        val loader = SandboxedPdfLoader(context)
        val uri = Uri.parse(source.uri)
        try {
            val document = loader.openDocument(
                uri,
                pfd,
                password,
                RenderParams(RenderParams.RENDER_MODE_FOR_DISPLAY),
            )
            PdfSession(document, source.displayName, searchAvailable())
        } catch (e: PdfPasswordException) {
            throw EngineException(EngineError.PasswordRequired)
        }
    }

    private fun searchAvailable(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
        return SdkExtensions.getExtensionVersion(Build.VERSION_CODES.S) >= 13
    }
}

@OptIn(ExperimentalPdfApi::class)
class PdfSession(
    val pdfDocument: PdfDocument,
    title: String,
    private val searchable: Boolean,
) : DocumentSession, SessionCapability.Pageable {
    private val position = MutableStateFlow(ReadingPosition.Page(0, 0f))
    private var pendingPage: Int? = null
    override val metadata = DocumentMetadata(title, "pdf", null, pdfDocument.pageCount)
    override val capabilities: Set<SessionCapability> =
        if (searchable) setOf(this) else setOf(this)
    override val pageCount: Int = pdfDocument.pageCount
    override val initialPosition: ReadingPosition get() = position.value
    override fun observePosition(): Flow<ReadingPosition> = position
    override fun progressOf(position: ReadingPosition): Float {
        val page = (position as? ReadingPosition.Page)?.index ?: return 0f
        if (pageCount <= 1) return 0f
        return page.toFloat() / (pageCount - 1).toFloat()
    }

    override suspend fun jumpToPage(index: Int) {
        val clamped = index.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
        pendingPage = clamped
        position.value = ReadingPosition.Page(clamped, 0f)
    }

    fun consumeJump(): Int? = pendingPage.also { pendingPage = null }

    fun noteVisible(index: Int) {
        position.value = ReadingPosition.Page(index, 0f)
    }

    override suspend fun release() {
        pdfDocument.close()
    }
}
