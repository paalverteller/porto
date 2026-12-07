package com.example.viewer.ui

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The Porto-files folder: a private copy of every file that was opened, one folder per source (`Porto-files/<id>/<name>`).
 * It lives in the app's own storage (`filesDir`): no permission, other apps cannot read it, it is removed with the app.
 * Files are handed out as FileProvider addresses, so the history keeps working after a restart, whatever permission
 * the original address came with. Every method blocks on disk: call them off the main thread.
 */
@Singleton
class PortoFiles @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val root: File get() = File(context.filesDir, DIR)
    private val authority = context.packageName + ".reports"

    /**
     * Returns the address of a private copy of [source], or null when the file cannot be copied (too big, no space, read
     * error): the caller then uses the original address. An address that already points into the folder is returned as is.
     * Opening the same source again replaces its copy, so the copy never gets stale.
     */
    fun copyIn(source: Uri, name: String): Uri? {
        if (fileOf(source) != null) return source
        val input = context.contentResolver.openInputStream(source) ?: return null
        val dir = File(root, entryId(source))
        return try {
            dir.deleteRecursively()
            val file = File(dir, safeFileName(name))
            if (copyLimited(input, file, MAX_COPY_BYTES)) {
                FileProvider.getUriForFile(context, authority, file)
            } else {
                dir.deleteRecursively()
                null
            }
        } catch (expected: IOException) {
            dir.deleteRecursively()
            null
        } catch (expected: SecurityException) {
            dir.deleteRecursively()
            null
        }
    }

    /** Deletes the copy behind [uri]. Does nothing for an address that is not in the folder. */
    fun delete(uri: Uri) {
        val dir = fileOf(uri)?.parentFile ?: return
        if (dir.parentFile?.canonicalPath == root.canonicalPath) dir.deleteRecursively()
    }

    /** Deletes the whole folder. */
    fun deleteAll() {
        root.deleteRecursively()
    }

    /** Deletes copies that no history entry points to (left over after a crash). Recent copies are kept: one may be in use. */
    fun prune(keepUris: Collection<String>) {
        val keep = keepUris.mapNotNull { fileOf(Uri.parse(it))?.parentFile?.name }.toSet()
        val cutoff = System.currentTimeMillis() - PRUNE_AGE_MS
        root.listFiles()?.forEach { dir ->
            if (dir.name !in keep && dir.lastModified() < cutoff) dir.deleteRecursively()
        }
    }

    // The file behind one of our own addresses, or null for any other address. Folds ".." so an address cannot leave the folder.
    private fun fileOf(uri: Uri): File? {
        if (uri.scheme != SCHEME || uri.authority != authority) return null
        val segments = uri.pathSegments
        if (segments.size < MIN_SEGMENTS || segments[0] != URI_ROOT) return null
        val file = File(root, segments.drop(1).joinToString("/"))
        return if (file.canonicalPath.startsWith(root.canonicalPath + File.separator)) file else null
    }

    private fun entryId(source: Uri): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(source.toString().toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(ID_LENGTH)
    }

    private companion object {
        const val DIR = "Porto-files"
        const val URI_ROOT = "porto_files"
        const val SCHEME = "content"
        const val MIN_SEGMENTS = 3
        const val ID_LENGTH = 16
        const val MAX_COPY_BYTES = 100L * 1024 * 1024
        const val PRUNE_AGE_MS = 10L * 60 * 1000
    }
}
