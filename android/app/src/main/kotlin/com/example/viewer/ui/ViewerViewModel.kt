package com.example.viewer.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viewer.core.io.IoDispatcher
import com.example.viewer.core.model.BridgePolicy
import com.example.viewer.core.model.ReaderHeader
import com.example.viewer.core.model.virtualLines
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
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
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
            val task = currentCoroutineContext()
            task.ensureActive()
            val mime = mimeHint ?: intake.mime(uri)
            val input = context.contentResolver.openInputStream(uri) ?: return ViewerState.Failed
            input.buffered(BridgePolicy.HEADER_BYTES).use { stream ->
                stream.mark(BridgePolicy.HEADER_BYTES)
                val header = ReaderHeader.read(stream) { task.ensureActive() }
                stream.reset()
                task.ensureActive()
                when (ReaderRoute.resolve(header, displayName, mime)) {
                    ReaderRoute.PDF -> openPdf(uri, displayName, stream)
                    ReaderRoute.ARCHIVE -> openOffice(uri, displayName, stream)
                    ReaderRoute.TEXT -> openText(uri, displayName, stream, header)
                    ReaderRoute.EXTERNAL -> ViewerState.External(uri, displayName, mime)
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (expected: Exception) {
            ViewerState.Failed
        }
    }

    private suspend fun openText(
        uri: Uri,
        name: String,
        input: InputStream,
        header: ByteArray,
    ): ViewerState {
        val task = currentCoroutineContext()
        val output = ByteArrayOutputStream(8192)
        val buffer = ByteArray(32 * 1024)
        while (output.size() <= MAX_BYTES) {
            task.ensureActive()
            val request = minOf(buffer.size, MAX_BYTES + 1 - output.size())
            val count = input.read(buffer, 0, request)
            if (count < 0) break
            if (count == 0) throw IOException("Invalid provider read")
            output.write(buffer, 0, count)
        }
        task.ensureActive()
        val bytes = output.toByteArray()
        val charset = ReaderHeader.charset(header)
        val text = String(bytes, 0, minOf(bytes.size, MAX_BYTES), charset)
            .removePrefix("\uFEFF")
        val lines = virtualLines(text, MAX_LINE)
        task.ensureActive()
        val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return ViewerState.Text(uri, name, lines, ext in MONO_EXT, bytes.size > MAX_BYTES)
    }

    private suspend fun openOffice(uri: Uri, name: String, input: InputStream): ViewerState {
        val task = currentCoroutineContext()
        val file = ReaderWorkspace.create(context.cacheDir, "office", ".zip")
        return try {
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

    private suspend fun openPdf(uri: Uri, name: String, input: InputStream): ViewerState {
        val task = currentCoroutineContext()
        val file = ReaderWorkspace.create(context.cacheDir, "pdf", ".pdf")
        var transferred = false
        return try {
            val copied = BoundedCopy.toFile(input, file, MAX_PDF_BYTES) { task.ensureActive() }
            if (!copied) return ViewerState.Failed
            task.ensureActive()
            val pages = try {
                PdfPages.open(file, io)
            } catch (expected: SecurityException) {
                return ViewerState.PdfProtected(uri, name)
            }
            try {
                task.ensureActive()
                val result = ViewerState.Pdf(uri, name, pages)
                transferred = true
                result
            } finally {
                if (!transferred) pages.close()
            }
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
                    val task = currentCoroutineContext()
                    prepareShare(context, source, name) { task.ensureActive() }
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
            val written = pdfSigner.sign(input, signature, placement, output) { task.ensureActive() }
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
        const val MAX_LINE = BridgePolicy.HARD_LINE_CHARS
        const val MAX_SIGN_BYTES = 100L * 1024 * 1024
        const val MAX_PDF_BYTES = BridgePolicy.CACHE_MAX_BYTES
        val MONO_EXT = setOf(
            "json", "xml", "csv", "tsv", "log", "html", "htm", "xhtml", "yaml", "yml", "toml", "ini", "cfg", "conf",
        )
    }
}
