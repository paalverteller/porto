package com.example.viewer.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viewer.core.io.IoDispatcher
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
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
    private val intake: DocumentIntake,
    private val pdfSigner: PdfSigner,
    private val signatureStore: SignatureStore,
) : ViewModel() {
    private val mutable = MutableStateFlow<ViewerState>(ViewerState.Idle)
    val state: StateFlow<ViewerState> = mutable.asStateFlow()
    val history: StateFlow<List<HistoryEntry>> = historyStore.entries
    private val requests = ReaderRequests()
    private var job: Job? = null
    private var shareJob: Job? = null
    private var signJob: Job? = null

    private val shareChannel = Channel<Pair<Long, ShareEvent>>(Channel.BUFFERED)
    val shareEvents: Flow<ShareEvent> = shareChannel.receiveAsFlow()
    .filter { requests.current(it.first) }
    .map { it.second }

private val signMutable = MutableStateFlow(false)
    val signing: StateFlow<Boolean> = signMutable.asStateFlow()

    private val signChannel = Channel<Pair<Long, SignEvent>>(Channel.BUFFERED)
    val signEvents: Flow<SignEvent> = signChannel.receiveAsFlow()
    .filter { requests.current(it.first) }
    .map { it.second }

fun open(uri: Uri) {
    open(uri, 0)
}

fun open(uri: Uri, intentFlags: Int) {
    val request = requests.next()
    cancelOperations()
    releasePdf()
    mutable.value = ViewerState.Loading
    job = viewModelScope.launch {
        openRequest(uri, intentFlags, request)
    }
}

fun close() {
    requests.next()
    cancelOperations()
    releasePdf()
    mutable.value = ViewerState.Idle
}

fun clearHistory() {
    viewModelScope.launch {
        withContext(io) { historyStore.clear() }
    }
}

private fun cancelOperations() {
    job?.cancel()
    shareJob?.cancel()
    signJob?.cancel()
    signMutable.value = false
}

private suspend fun openRequest(source: Uri, flags: Int, request: Long) {
    var pending: ViewerState? = null
    var delivered = false
    try {
        withContext(io) {
            pending = openTracked(source, flags, request)
        }
        currentCoroutineContext().ensureActive()
        if (requests.current(request)) {
            mutable.value = pending ?: ViewerState.Failed
            delivered = true
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (expected: Exception) {
        if (requests.current(request)) mutable.value = ViewerState.Failed
    } finally {
        if (!delivered) {
            (pending as? ViewerState.Pdf)?.pages?.let { closePages(it) }
        }
    }
}

private suspend fun openTracked(source: Uri, flags: Int, request: Long): ViewerState {
    val task = currentCoroutineContext()
    task.ensureActive()
    if (!intake.accepts(source)) return ViewerState.Failed
    val name = intake.name(source)
    val mime = intake.mime(source)
    task.ensureActive()
    val target = copyIntoPortoFiles(source, name) { task.ensureActive() } ?: source
    task.ensureActive()
    val result = load(target, name, mime)
    var transferred = false
    try {
        task.ensureActive()
        if (!requests.current(request)) throw CancellationException("Replaced reader request")
        val persistable = target == source && hasPersistableRead(flags)
        trackHistory(target, name, result, persistable) {
            task.isActive && requests.current(request)
        }
        task.ensureActive()
        transferred = true
        return result
    } finally {
        if (!transferred) (result as? ViewerState.Pdf)?.pages?.let { closePages(it) }
    }
}

private fun hasPersistableRead(flags: Int): Boolean {
    val required = Intent.FLAG_GRANT_READ_URI_PERMISSION or
        Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
    return flags and required == required
}

    private fun copyIntoPortoFiles(
        source: Uri,
    name: String,
    checkpoint: () -> Unit,
): Uri? =
    try {
        portoFiles.copyIn(source, name, checkpoint)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (expected: IOException) {
        null
    } catch (expected: RuntimeException) {
        null
    }

private fun trackHistory(
    uri: Uri,
    name: String,
    result: ViewerState,
    persistable: Boolean,
    current: () -> Boolean,
) {
    try {
        when (result) {
            ViewerState.Failed -> historyStore.remove(uri, current)
            is ViewerState.External -> Unit
            else -> historyStore.record(uri, name, persistable, current)
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (expected: RuntimeException) {
        // An unavailable history store must not invalidate an open reader.
    }
}

private suspend fun load(uri: Uri, displayName: String, mimeHint: String?): ViewerState {
    return try {
        val mime = mimeHint ?: intake.mime(uri)
        val ext = displayName.substringAfterLast('.', "").lowercase(Locale.ROOT)
        when {
            isPdf(ext, mime) -> openPdf(uri, displayName)
            isOffice(ext, mime) -> openOffice(uri, displayName)
            unsupportedMime(mime, ext) -> ViewerState.External(uri, displayName, mime)
            isTextLike(ext, mime) -> openText(uri, displayName, mime, ext)
            else -> ViewerState.External(uri, displayName, mime)
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (expected: Exception) {
        ViewerState.Failed
    }
}

    private fun isTextLike(ext: String, mime: String?): Boolean {
        if (ext in TEXT_EXT) return true
        if (mime == null) return false
        return mime.startsWith("text/") || mime in TEXT_MIME
    }

private fun unsupportedMime(mime: String?, ext: String): Boolean =
    mime == "text/vcard" || mime == "text/calendar" ||
        (mime == "application/vnd.ms-excel" && ext != "csv")

private suspend fun openText(
    uri: Uri,
    name: String,
    mime: String?,
    ext: String,
): ViewerState {
    val task = currentCoroutineContext()
    val buffer = ByteArray(MAX_BYTES + 1)
    var read = 0
    val stream = context.contentResolver.openInputStream(uri) ?: return ViewerState.Failed
    stream.use { input ->
        while (read < buffer.size) {
            task.ensureActive()
            val count = input.read(buffer, read, buffer.size - read)
            if (count < 0) break
            if (count == 0) throw IOException("Invalid provider read")
            read += count
        }
    }
    task.ensureActive()
    if (IncomingPolicy.binary(buffer, read)) return ViewerState.External(uri, name, mime)
    val charset = textCharset(buffer, read)
    val text = String(buffer, 0, minOf(read, MAX_BYTES), charset)
        .removePrefix("\uFEFF")
    val lines = text.lineSequence()
        .flatMap { line -> if (line.isEmpty()) sequenceOf("") else line.chunked(MAX_LINE).asSequence() }
        .onEach { task.ensureActive() }
        .toList()
    return ViewerState.Text(uri, name, lines, ext in MONO_EXT, read > MAX_BYTES)
}

private fun textCharset(buffer: ByteArray, length: Int): java.nio.charset.Charset =
    when {
        length < 2 -> Charsets.UTF_8
        buffer[0] == 0xff.toByte() && buffer[1] == 0xfe.toByte() -> Charsets.UTF_16LE
        buffer[0] == 0xfe.toByte() && buffer[1] == 0xff.toByte() -> Charsets.UTF_16BE
        else -> Charsets.UTF_8
    }

private fun isOffice(ext: String, mime: String?): Boolean =
    ext in OFFICE_EXT || (mime != null && mime in OFFICE_MIMES)

private suspend fun openOffice(uri: Uri, name: String): ViewerState {
    val task = currentCoroutineContext()
    val file = ReaderWorkspace.create(context.cacheDir, "office", ".zip")
    return try {
        val input = context.contentResolver.openInputStream(uri) ?: return ViewerState.Failed
        val copied = BoundedCopy.toFile(input, file, MAX_OFFICE_FILE_BYTES) { task.ensureActive() }
        if (!copied) return ViewerState.Failed
        task.ensureActive()
        val document = OfficeReader.read(file)
        task.ensureActive()
        ViewerState.Doc(uri, name, document)
    } finally {
        file.delete()
    }
}

private fun isPdf(ext: String, mime: String?): Boolean =
    ext == "pdf" || mime == "application/pdf"

private suspend fun openPdf(uri: Uri, name: String): ViewerState {
    val task = currentCoroutineContext()
    val file = ReaderWorkspace.create(context.cacheDir, "pdf", ".pdf")
    var transferred = false
    return try {
        val input = context.contentResolver.openInputStream(uri) ?: return ViewerState.Failed
        val copied = BoundedCopy.toFile(input, file, MAX_PDF_BYTES) { task.ensureActive() }
        if (!copied) return ViewerState.Failed
        task.ensureActive()
        val pages = try {
            PdfPages.open(file, io)
        } catch (expected: SecurityException) {
            return ViewerState.PdfProtected(uri, name)
        }
        transferred = true
        ViewerState.Pdf(uri, name, pages)
    } finally {
        if (!transferred) file.delete()
    }
}

fun share(source: Uri, name: String) {
    val request = requests.snapshot()
    shareJob?.cancel()
    shareJob = viewModelScope.launch {
        val event = try {
            withContext(io) {
                if (intake.accepts(source)) {
                    prepareShare(context, source, name)
                } else {
                    ShareEvent.Failed
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (expected: Exception) {
            ShareEvent.Failed
        }
        currentCoroutineContext().ensureActive()
        if (requests.current(request)) shareChannel.send(request to event)
    }
}

fun signCurrent(placement: SignaturePlacement) {
    val current = mutable.value as? ViewerState.Pdf ?: return
    val signature = signatureStore.signature.value ?: return
    if (signMutable.value) return
    val request = requests.snapshot()
    signMutable.value = true
    signJob = viewModelScope.launch {
        try {
            val event = withContext(io) {
                writeSigned(current.uri, current.name, signature, placement)
            }
            currentCoroutineContext().ensureActive()
            if (requests.current(request)) signChannel.send(request to event)
        } finally {
            if (requests.current(request)) signMutable.value = false
        }
    }
}

    private suspend fun writeSigned(
        source: Uri,
    name: String,
    signature: Bitmap,
    placement: SignaturePlacement,
): SignEvent {
    val task = currentCoroutineContext()
    var inputFile: File? = null
    return try {
        val input = ReaderWorkspace.create(context.cacheDir, "sign", ".pdf")
        inputFile = input
        val stream = context.contentResolver.openInputStream(source) ?: return SignEvent.Failed
        val copied = BoundedCopy.toFile(stream, input, MAX_SIGN_BYTES) { task.ensureActive() }
        if (!copied) return SignEvent.Failed
        task.ensureActive()
        val saved = portoFiles.saveNew(signedName(name), "application/pdf") { output ->
            task.ensureActive()
            val written = pdfSigner.sign(input, signature, placement, output)
            task.ensureActive()
            written
        }
        if (saved != null) SignEvent.Saved(saved) else SignEvent.Failed
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (expected: Exception) {
        SignEvent.Failed
    } finally {
        inputFile?.delete()
    }
}

private fun signedName(name: String): String =
    name.substringBeforeLast('.', name) + "-signed.pdf"

private fun releasePdf() {
    (mutable.value as? ViewerState.Pdf)?.pages?.let { closePages(it) }
}

private fun closePages(pages: PdfPages) {
    CoroutineScope(io).launch {
        try {
            pages.close()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (expected: IOException) {
            // The reader has already relinquished this session.
        } catch (expected: RuntimeException) {
            // A renderer may already have been closed by Android.
        }
    }
}

override fun onCleared() {
    requests.next()
    cancelOperations()
    releasePdf()
    super.onCleared()
}

    private companion object {
        const val MAX_BYTES = 2 * 1024 * 1024
        const val MAX_LINE = 2000
        const val MAX_SIGN_BYTES = 100L * 1024 * 1024
        const val MAX_PDF_BYTES = 512L * 1024 * 1024
        val OFFICE_EXT = setOf("docx", "odt", "epub")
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
