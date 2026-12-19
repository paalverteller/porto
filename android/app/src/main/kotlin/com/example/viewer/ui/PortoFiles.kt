package com.example.viewer.ui

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.io.OutputStream
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class PortoFiles @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val resolver: ContentResolver
        get() = context.contentResolver

    private val collection =
        MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)

    private val folder =
        Environment.DIRECTORY_DOCUMENTS + "/" + DIR + "/"

    fun copyIn(
        source: Uri,
        name: String,
        checkpoint: () -> Unit = {},
    ): Uri? {
        checkpoint()
        if (isOwned(source)) return source
        val input = resolver.openInputStream(source) ?: return null
        return input.use { stream ->
            checkpoint()
            saveNew(name, mimeFor(name)) { output ->
                BoundedCopy.transfer(
                    stream, output, MAX_COPY_BYTES, checkpoint,
                )
            }
        }
    }

    fun saveNew(
        name: String,
        mime: String,
        write: (OutputStream) -> Boolean,
    ): Uri? {
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, safeFileName(name))
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, folder)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val target = insert(values) ?: return null
        var published = false
        return try {
            val written = resolver.openOutputStream(target)?.use(write) == true
            if (written) published = publish(target)
            target.takeIf { published }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (expected: IOException) {
            null
        } catch (expected: RuntimeException) {
            null
        } finally {
            if (!published) discardPending(target)
        }
    }

    fun isOwned(uri: Uri): Boolean {
        if (uri.scheme != SCHEME || uri.authority != MediaStore.AUTHORITY) {
            return false
        }
        return try {
            val columns = arrayOf(MediaStore.MediaColumns.RELATIVE_PATH)
            resolver.query(uri, columns, null, null, null)?.use { cursor ->
                cursor.moveToFirst() &&
                    cursor.getString(0)?.trimEnd('/') == folder.trimEnd('/')
            } ?: false
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (expected: RuntimeException) {
            false
        }
    }

    private fun insert(values: ContentValues): Uri? =
        try {
            resolver.insert(collection, values)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (expected: RuntimeException) {
            null
        }

    private fun publish(target: Uri): Boolean {
        val done = ContentValues().apply {
            put(MediaStore.MediaColumns.IS_PENDING, 0)
        }
        return resolver.update(target, done, null, null) == 1
    }

    private fun discardPending(target: Uri) {
        try {
            val pending = MediaStore.MediaColumns.IS_PENDING + " = ?"
            resolver.delete(target, pending, arrayOf("1"))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (expected: RuntimeException) {
            // Never fall back to unconditional deletion.
        }
    }

    private fun mimeFor(name: String): String {
        val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return MimeTypeMap.getSingleton()
            .getMimeTypeFromExtension(ext) ?: DEFAULT_MIME
    }

    private companion object {
        const val DIR = "Porto-files"
        const val SCHEME = "content"
        const val DEFAULT_MIME = "application/octet-stream"
        const val MAX_COPY_BYTES = 100L * 1024 * 1024
    }
}
