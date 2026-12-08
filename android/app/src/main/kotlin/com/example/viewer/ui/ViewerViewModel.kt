package com.example.viewer.ui

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viewer.core.io.IoDispatcher
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.Locale
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

sealed interface ViewerState {
    data object Idle : ViewerState
    data object Loading : ViewerState
    data object Failed : ViewerState
    data class Text(
        val uri: Uri,
        val name: String,
        val lines: List<String>,
        val monospace: Boolean,
        val truncated: Boolean,
    ) : ViewerState
    data class External(val uri: Uri, val name: String, val mime: String?) : ViewerState
    data class Pdf(val uri: Uri, val name: String, val pages: PdfPages) : ViewerState
    data class PdfProtected(val uri: Uri, val name: String) : ViewerState
    data class Doc(val uri: Uri, val name: String, val doc: OfficeDocument) : ViewerState
}

// INTERIM viewer: shows text-like files as plain source (first 2 MB). Replace with the
// engine-based viewer (see HANDOFF.md) and delete this class.
@HiltViewModel
class ViewerViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val io: CoroutineDispatcher,
    private val historyStore: HistoryStore,
    private val portoFiles: PortoFiles,
    private val pdfSigner: PdfSigner,
    private val signatureStore: SignatureStore,
) : ViewModel() {
    private val mutable = MutableStateFlow<ViewerState>(ViewerState.Idle)
    val state: StateFlow<ViewerState> = mutable.asStateFlow()
    val history: StateFlow<List<HistoryEntry>> = historyStore.entries
    private var job: Job? = null
    private val shareChannel = Channel<ShareEvent>(Channel.BUFFERED)
    val shareEvents: Flow<ShareEvent> = shareChannel.receiveAsFlow()
    private val signMutable = MutableStateFlow(false)
    val signing: StateFlow<Boolean> = signMutable.asStateFlow()
    private val signChannel = Channel<SignEvent>(Channel.BUFFERED)
    val signEvents: Flow<SignEvent> = signChannel.receiveAsFlow()

    fun open(uri: Uri) {
        job?.cancel()
        releasePdf()
        mutable.value = ViewerState.Loading
        job = viewModelScope.launch {
            mutable.value = withContext(io) { openTracked(uri) }
        }
    }

    fun close() {
        job?.cancel()
        releasePdf()
        mutable.value = ViewerState.Idle
    }

    fun clearHistory() {
        viewModelScope.launch { withContext(io) { historyStore.clear() } }
    }

    // Sign button: writes a signed copy of the open PDF into Porto-files; the screen then opens it.
    fun signCurrent(placement: SignaturePlacement) {
        val current = mutable.value as? ViewerState.Pdf ?: return
        val signature = signatureStore.signature.value ?: return
        if (signMutable.value) return
        signMutable.value = true
        viewModelScope.launch {
            val event = withContext(io) { writeSigned(current.uri, current.name, signature, placement) }
            signMutable.value = false
            signChannel.send(event)
        }
    }

    // The PDF is copied to a real file first (the renderer needs one), then written page by page.
    private fun writeSigned(source: Uri, name: String, signature: Bitmap, placement: SignaturePlacement): SignEvent {
        val input = File(File(context.cacheDir, "sign"), "input.pdf")
        return try {
            val stream = context.contentResolver.openInputStream(source) ?: return SignEvent.Failed
            if (!copyLimited(stream, input, MAX_SIGN_BYTES)) return SignEvent.Failed
            val saved = portoFiles.saveNew(signedName(name), "application/pdf") { out ->
                pdfSigner.sign(input, signature, placement, out)
            }
            if (saved != null) SignEvent.Saved(saved) else SignEvent.Failed
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SignEvent.Failed
        } finally {
            input.delete()
        }
    }

    private fun signedName(name: String): String = name.substringBeforeLast('.', name) + "-signed.pdf"

    // Share button: copy the file on the IO dispatcher, then let the screen open the share sheet.
    fun share(source: Uri, name: String) {
        viewModelScope.launch { shareChannel.send(withContext(io) { prepareShare(context, source, name) }) }
    }

    // Runs on the IO dispatcher. The file is copied into the Porto-files folder first, so its history entry still opens
    // after a restart; when the copy is not possible the original address is used, as before. A file that cannot be
    // opened any more (deleted, no permission) leaves the history and its copy is removed.
    private fun openTracked(source: Uri): ViewerState {
        val name = displayName(source)
        val hint = mimeOf(source)
        val target = copyIntoPortoFiles(source, name) ?: source
        val result = load(target, hint)
        trackHistory(target, name, result)
        return result
    }

    private fun mimeOf(uri: Uri): String? =
        try {
            context.contentResolver.getType(uri)
        } catch (expected: RuntimeException) {
            null
        }

    private fun copyIntoPortoFiles(source: Uri, name: String): Uri? =
        try {
            portoFiles.copyIn(source, name)
        } catch (expected: RuntimeException) {
            null
        }

    private fun trackHistory(uri: Uri, name: String, result: ViewerState) {
        try {
            if (result == ViewerState.Failed) {
                historyStore.remove(uri)
                portoFiles.delete(uri)
            } else {
                historyStore.record(uri, name)
            }
        } catch (expected: RuntimeException) {
            // History is a convenience: it must never stop a file from opening.
        }
    }

    private fun load(uri: Uri, mimeHint: String?): ViewerState {
        return try {
            val resolver = context.contentResolver
            val mime = mimeHint ?: resolver.getType(uri)
            val name = displayName(uri)
            val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
            if (isPdf(ext, mime)) return openPdf(uri, name)
            if (isOffice(ext, mime)) return openOffice(uri, name)
            if (!isTextLike(ext, mime)) return ViewerState.External(uri, name, mime)
            val buffer = ByteArray(MAX_BYTES + 1)
            var read = 0
            val stream = resolver.openInputStream(uri) ?: return ViewerState.Failed
            stream.use { input ->
                while (read < buffer.size) {
                    val n = input.read(buffer, read, buffer.size - read)
                    if (n < 0) break
                    read += n
                }
            }
            val text = String(buffer, 0, minOf(read, MAX_BYTES), Charsets.UTF_8)
            val lines = text.lineSequence()
                .flatMap { line -> if (line.isEmpty()) sequenceOf("") else line.chunked(MAX_LINE).asSequence() }
                .toList()
            ViewerState.Text(uri, name, lines, ext in MONO_EXT, read > MAX_BYTES)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ViewerState.Failed
        }
    }

    private fun isOffice(ext: String, mime: String?): Boolean =
        ext == "docx" || ext == "odt" || ext == "epub" || (mime != null && mime in OFFICE_MIMES)

    // The zip reader needs a file; the copy is deleted as soon as the text has been extracted.
    private fun openOffice(uri: Uri, name: String): ViewerState {
        val file = File(File(context.cacheDir, "office"), "document.zip")
        val input = context.contentResolver.openInputStream(uri) ?: return ViewerState.Failed
        return try {
            if (copyLimited(input, file, MAX_OFFICE_FILE_BYTES)) ViewerState.Doc(uri, name, OfficeReader.read(file)) else ViewerState.Failed
        } catch (e: IOException) {
            ViewerState.Failed
        } finally {
            file.delete()
        }
    }

    private fun isPdf(ext: String, mime: String?): Boolean = ext == "pdf" || mime == "application/pdf"

    // PdfRenderer needs a seekable file; some providers only hand out a pipe, so the PDF is copied to the cache first.
    private fun openPdf(uri: Uri, name: String): ViewerState {
        val dir = File(context.cacheDir, "pdf")
        dir.listFiles()?.forEach { it.delete() }
        dir.mkdirs()
        val file = File(dir, "view.pdf")
        val input = context.contentResolver.openInputStream(uri) ?: return ViewerState.Failed
        input.use { source -> file.outputStream().use { target -> source.copyTo(target) } }
        return try {
            ViewerState.Pdf(uri, name, PdfPages.open(file, io))
        } catch (e: SecurityException) {
            file.delete()
            ViewerState.PdfProtected(uri, name)
        } catch (e: IOException) {
            file.delete()
            ViewerState.Failed
        }
    }

    private fun releasePdf() {
        (mutable.value as? ViewerState.Pdf)?.pages?.close()
    }

    override fun onCleared() {
        releasePdf()
    }

    private fun isTextLike(ext: String, mime: String?): Boolean {
        if (ext in TEXT_EXT) return true
        if (mime == null) return false
        return mime.startsWith("text/") || mime in TEXT_MIME
    }

    private fun displayName(uri: Uri): String {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (column >= 0) cursor.getString(column)?.let { return it }
            }
        }
        return uri.lastPathSegment.orEmpty()
    }

    private companion object {
        const val MAX_BYTES = 2 * 1024 * 1024
        const val MAX_LINE = 2000
        const val MAX_SIGN_BYTES = 100L * 1024 * 1024
        val TEXT_EXT = setOf(
            "txt", "log", "md", "markdown", "json", "xml", "csv", "tsv", "html", "htm", "xhtml",
            "yaml", "yml", "toml", "ini", "cfg", "conf", "srt", "vtt",
        )
        val MONO_EXT = setOf(
            "json", "xml", "csv", "tsv", "log", "html", "htm", "xhtml", "yaml", "yml", "toml", "ini", "cfg", "conf",
        )
        val TEXT_MIME = setOf("application/json", "application/xml")
    }
}
