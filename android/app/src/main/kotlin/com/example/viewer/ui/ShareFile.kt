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
import java.io.File
import java.io.IOException
import java.util.Locale

// Result of the share button: a private copy of the file that other apps may read, or a failure.
sealed interface ShareEvent {
    data class Ready(val uri: Uri, val mime: String, val name: String) : ShareEvent
    data object Failed : ShareEvent
}

private const val SHARE_DIR = "shared"
private const val MAX_NAME = 120
private const val MAX_EXT = 10
private const val FALLBACK_NAME = "document"
private const val ANY_MIME = "*/*"
private const val OCTET_MIME = "application/octet-stream"
private val BAD_NAME_CHARS = Regex("[\\\\/:*?\"<>|\\p{Cntrl}]")

// Copies the opened file into cache/shared (one file at a time) and wraps it in a FileProvider address.
// Runs on the IO dispatcher. Sharing a copy with the real file name works for every receiving app, whatever
// permission the original address came with.
internal fun prepareShare(context: Context, source: Uri, name: String): ShareEvent {
    return try {
        val dir = File(context.cacheDir, SHARE_DIR)
        dir.deleteRecursively()
        dir.mkdirs()
        val file = File(dir, safeFileName(name))
        val input = context.contentResolver.openInputStream(source) ?: return ShareEvent.Failed
        input.use { from -> file.outputStream().use { to -> from.copyTo(to) } }
        val shared = FileProvider.getUriForFile(context, context.packageName + ".reports", file)
        ShareEvent.Ready(shared, mimeOf(context, source, file.name), file.name)
    } catch (e: IOException) {
        ShareEvent.Failed
    } catch (e: SecurityException) {
        ShareEvent.Failed
    } catch (e: IllegalArgumentException) {
        ShareEvent.Failed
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
    } catch (e: ActivityNotFoundException) {
        false
    }
}

private fun safeFileName(name: String): String {
    val cleaned = name.replace(BAD_NAME_CHARS, "_").trim().trim('.')
    if (cleaned.isEmpty()) return FALLBACK_NAME
    if (cleaned.length <= MAX_NAME) return cleaned
    val ext = cleaned.substringAfterLast('.', "")
    return if (ext.length in 1..MAX_EXT) cleaned.take(MAX_NAME - ext.length - 1) + "." + ext else cleaned.take(MAX_NAME)
}

private fun mimeOf(context: Context, source: Uri, fileName: String): String {
    val provided = context.contentResolver.getType(source)
    if (provided != null && provided != OCTET_MIME) return provided
    val ext = fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
    return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: provided ?: ANY_MIME
}
