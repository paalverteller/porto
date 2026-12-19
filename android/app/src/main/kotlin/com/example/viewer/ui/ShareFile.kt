package com.example.viewer.ui

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import com.example.viewer.MainActivity
import com.example.viewer.core.model.BridgePolicy
import kotlin.coroutines.cancellation.CancellationException
import java.io.File
import java.io.IOException
import java.util.Locale


private const val MAX_NAME = 120
private const val MAX_EXT = 10
private const val FALLBACK_NAME = "document"
private const val ANY_MIME = "*/*"
private const val OCTET_MIME = "application/octet-stream"
private val BAD_NAME_CHARS = Regex("[\\\\/:*?\"<>|\\p{Cntrl}]")

// Each share has a separate, bounded private workspace.
internal fun prepareShare(
    context: Context,
    source: Uri,
    name: String,
    checkpoint: () -> Unit = {},
): ShareEvent {
    var directory: File? = null
    var target: File? = null
    var published = false
    return try {
        checkpoint()
        val dir = ReaderWorkspace.shareDirectory(context.cacheDir)
        directory = dir
        val file = File(dir, safeFileName(name))
        target = file
        val input = context.contentResolver.openInputStream(source) ?: return ShareEvent.Failed
        val copied = BoundedCopy.toFile(input, file, BridgePolicy.CACHE_MAX_BYTES, checkpoint)
        if (!copied) return ShareEvent.Failed
        checkpoint()
        val shared = FileProvider.getUriForFile(context, context.packageName + ".reports", file)
        val mime = mimeOf(context, source, file.name)
        checkpoint()
        val result = ShareEvent.Ready(shared, mime, file.name)
        published = true
        result
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (expected: IOException) {
        ShareEvent.Failed
    } catch (expected: RuntimeException) {
        ShareEvent.Failed
    } finally {
        if (!published) {
            target?.delete()
            directory?.delete()
        }
    }
}

// Opens Android's own share sheet. Porto itself is left out of the list. Returns false if nothing could start.
internal fun startShare(context: Context, event: ShareEvent.Ready): Boolean {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = event.mime
        putExtra(Intent.EXTRA_STREAM, event.uri)
        putExtra(Intent.EXTRA_TITLE, event.name)
        clipData = ClipData.newRawUri(event.name, event.uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(send, null).apply {
        putExtra(Intent.EXTRA_EXCLUDE_COMPONENTS, arrayOf(ComponentName(context, MainActivity::class.java)))
    }
    return try {
        context.startActivity(chooser)
        true
    } catch (expected: ActivityNotFoundException) {
        false
    } catch (expected: SecurityException) {
        false
    }
}

internal fun safeFileName(name: String): String {
    val cleaned = name.replace(BAD_NAME_CHARS, "_").trim().trim('.')
    if (cleaned.isEmpty()) return FALLBACK_NAME
    if (cleaned.length <= MAX_NAME) return cleaned
    val ext = cleaned.substringAfterLast('.', "")
    return if (ext.length in 1..MAX_EXT) cleaned.take(MAX_NAME - ext.length - 1) + "." + ext else cleaned.take(MAX_NAME)
}

private fun mimeOf(context: Context, source: Uri, fileName: String): String {
    val provided = try {
        IncomingPolicy.mime(context.contentResolver.getType(source))
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (expected: RuntimeException) {
        null
    }
    if (provided != null && provided != OCTET_MIME) return provided
    val ext = fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
    return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: provided ?: ANY_MIME
}
