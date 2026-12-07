package com.example.viewer.ui

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The Porto-files folder: `Documents/Porto-files` in the shared storage, visible in every file manager. It holds a copy
 * of every file that was opened and the signed copies of PDFs. Files are written through MediaStore, which needs no
 * permission and lets the app read and delete exactly the files it created. The history points at these copies, so it
 * keeps working after a restart whatever permission the original address came with.
 *
 * Other apps that have access to the shared storage can read this folder. Files stay after the app is removed, but the
 * app cannot see them any more after a reinstall. Every method blocks on disk: call them off the main thread.
 */
@Singleton
class PortoFiles @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val resolver: ContentResolver get() = context.contentResolver
    private val collection: Uri = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
    private val folder = Environment.DIRECTORY_DOCUMENTS + "/" + DIR + "/"
    private val index = context.getSharedPreferences(INDEX_PREFS, Context.MODE_PRIVATE)

    private class Row(val uri: Uri, val size: Long, val addedMs: Long)

    /**
     * Returns the address of a copy of [source] in the folder, or null when it cannot be copied (too big, no space, read
     * error): the caller then uses the original address. An address that already points into the folder is returned as
     * is. Opening the same source again replaces its copy, so the copy never gets stale.
     */
    fun copyIn(source: Uri, name: String): Uri? {
        if (isOwned(source)) return source
        val input = resolver.openInputStream(source) ?: return null
        val key = entryKey(source)
        return input.use { stream ->
            forgetKey(key)
            val saved = saveNew(name, mimeFor(name)) { out -> copyBounded(stream, out, MAX_COPY_BYTES) }
            if (saved != null) index.edit().putString(key, saved.toString()).apply()
            saved
        }
    }

    /**
     * Creates a new file in the folder and lets [write] fill it. Returns its address, or null when [write] returns false
     * or the file cannot be created (the half-written file is removed). A name that is taken gets a number added.
     */
    fun saveNew(name: String, mime: String, write: (OutputStream) -> Boolean): Uri? {
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, safeFileName(name))
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, folder)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val target = try {
            resolver.insert(collection, values)
        } catch (expected: RuntimeException) {
            null
        } ?: return null
        if (!writeInto(target, write)) {
            discardRow(target)
            return null
        }
        return publish(target)
    }

    /** True for an address of a file that Porto created in the folder. */
    fun isOwned(uri: Uri): Boolean {
        if (uri.scheme != SCHEME || uri.authority != MediaStore.AUTHORITY) return false
        return try {
            resolver.query(uri, arrayOf(MediaStore.MediaColumns.RELATIVE_PATH), null, null, null)?.use { cursor ->
                cursor.moveToFirst() && cursor.getString(0)?.trimEnd('/') == folder.trimEnd('/')
            } ?: false
        } catch (expected: RuntimeException) {
            false
        }
    }

    /** Deletes the file behind [uri]. Does nothing for an address that is not one of ours. */
    fun delete(uri: Uri) {
        if (!isOwned(uri)) return
        discardRow(uri)
        forgetUri(uri)
    }

    /** Deletes every file that Porto created in the folder. */
    fun deleteAll() {
        ownRows().forEach { row -> discardRow(row.uri) }
        index.edit().clear().apply()
    }

    /**
     * Deletes copies that no history entry points to (left over after a crash or a replaced source) and are at least
     * [minAgeMs] old, because a younger one may be in use. Returns the number of bytes freed.
     */
    fun prune(keepUris: Collection<String>, minAgeMs: Long = PRUNE_AGE_MS): Long {
        val keep = keepUris.toSet()
        val cutoff = System.currentTimeMillis() - minAgeMs
        var freed = 0L
        ownRows().forEach { row ->
            if (row.uri.toString() !in keep && row.addedMs < cutoff) {
                discardRow(row.uri)
                forgetUri(row.uri)
                freed += row.size
            }
        }
        return freed
    }

    private fun ownRows(): List<Row> {
        val rows = ArrayList<Row>()
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATE_ADDED,
        )
        try {
            val where = MediaStore.MediaColumns.RELATIVE_PATH + " = ?"
            resolver.query(collection, projection, where, arrayOf(folder), null)?.use { cursor ->
                while (cursor.moveToNext()) {
                    val uri = ContentUris.withAppendedId(collection, cursor.getLong(0))
                    rows.add(Row(uri, cursor.getLong(1), cursor.getLong(2) * MS_PER_SECOND))
                }
            }
        } catch (expected: RuntimeException) {
            // The list stays as far as it got: cleaning is best effort.
        }
        return rows
    }

    private fun writeInto(target: Uri, write: (OutputStream) -> Boolean): Boolean =
        try {
            resolver.openOutputStream(target)?.use(write) ?: false
        } catch (expected: IOException) {
            false
        } catch (expected: RuntimeException) {
            false
        }

    private fun publish(target: Uri): Uri? {
        val done = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
        return try {
            resolver.update(target, done, null, null)
            target
        } catch (expected: RuntimeException) {
            discardRow(target)
            null
        }
    }

    private fun discardRow(uri: Uri) {
        try {
            resolver.delete(uri, null, null)
        } catch (expected: RuntimeException) {
            // Not ours any more, or already gone.
        }
    }

    private fun forgetKey(key: String) {
        val old = index.getString(key, null) ?: return
        delete(Uri.parse(old))
        index.edit().remove(key).apply()
    }

    private fun forgetUri(uri: Uri) {
        val text = uri.toString()
        val keys = index.all.filterValues { it == text }.keys
        if (keys.isEmpty()) return
        val editor = index.edit()
        keys.forEach { editor.remove(it) }
        editor.apply()
    }

    private fun mimeFor(name: String): String {
        val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: DEFAULT_MIME
    }

    private fun entryKey(source: Uri): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(source.toString().toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(ID_LENGTH)
    }

    // Copies at most [max] bytes; false when the source is bigger.
    private fun copyBounded(input: InputStream, output: OutputStream, max: Long): Boolean {
        val buffer = ByteArray(BUFFER_BYTES)
        var total = 0L
        var n = input.read(buffer)
        while (n >= 0 && total <= max) {
            output.write(buffer, 0, n)
            total += n
            n = input.read(buffer)
        }
        return total <= max
    }

    private companion object {
        const val DIR = "Porto-files"
        const val INDEX_PREFS = "porto_files_index"
        const val SCHEME = "content"
        const val DEFAULT_MIME = "application/octet-stream"
        const val ID_LENGTH = 16
        const val BUFFER_BYTES = 64 * 1024
        const val MS_PER_SECOND = 1000L
        const val MAX_COPY_BYTES = 100L * 1024 * 1024
        const val PRUNE_AGE_MS = 10L * 60 * 1000
    }
}
