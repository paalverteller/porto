package com.example.viewer.ui

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The "Clean" button. Android does not let an app clean other apps or the system, so this cleans only what Porto
 * itself leaves behind: temporary copies in its cache (share copies, PDF and office work files, beta reports) and copies
 * in the Porto-files folder that no entry of the recent list points to. Files of the recent list and the signed copies
 * the reader saved on purpose are never touched. Blocks on disk: call it off the main thread.
 */
@Singleton
class StorageCleaner @Inject constructor(
    @ApplicationContext private val context: Context,
    private val portoFiles: PortoFiles,
    private val historyStore: HistoryStore,
) {
    /** Returns the number of bytes freed. */
    fun clean(): Long {
        var freed = clearDir(context.cacheDir) + clearDir(context.externalCacheDir)
        freed += portoFiles.prune(historyStore.entries.value.map { it.uri })
        return freed
    }

    // Deletes everything inside [dir] and keeps the folder itself.
    private fun clearDir(dir: File?): Long {
        if (dir == null || !dir.isDirectory) return 0L
        var freed = 0L
        dir.walkBottomUp().filter { it != dir }.forEach { file ->
            if (file.isFile) freed += file.length()
            file.delete()
        }
        return freed
    }
}
