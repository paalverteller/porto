package com.example.viewer.core.data.spool

import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import com.example.viewer.core.io.IoDispatcher
import com.example.viewer.core.model.BridgePolicy
import com.example.viewer.core.model.EngineError
import com.example.viewer.core.model.EngineException
import com.example.viewer.core.model.SnapshotResult
import com.example.viewer.core.model.SpoolHandle
import com.example.viewer.core.model.StreamCopy
import com.example.viewer.core.model.SnapshotLimitException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpoolLocks @Inject constructor() {
    private val stripes = Array(64) { Mutex() }
    fun forKey(key: String): Mutex = stripes[(key.hashCode() and Int.MAX_VALUE) % stripes.size]
}

@Singleton
class Spool @Inject constructor(
    @IoDispatcher private val io: CoroutineDispatcher,
) {
    suspend fun spoolSnapshot(
        snapshotDir: File,
        input: InputStream,
        limitBytes: Long = BridgePolicy.SNAPSHOT_LIMIT_BYTES,
        onProgress: (Long, Long?) -> Unit = { _, _ -> },
    ): SnapshotResult = withContext(io) {
        snapshotDir.mkdirs()
        val key = UUID.randomUUID().toString()
        val target = File(snapshotDir, key)
        val tmp = File(snapshotDir, "$key.tmp")
        try {
            val sha = input.readCancellable(io) { stream ->
                copyLimited(stream, tmp, target, limitBytes, onProgress)
            }
            SnapshotResult.Copied(SpoolHandle(key, target, target.length(), sha))
        } catch (_: SnapshotLimitException) {
            tmp.delete()
            target.delete()
            SnapshotResult.TooLargeForSnapshot
        } catch (e: EngineException) {
            tmp.delete()
            throw e
        } catch (e: IOException) {
            tmp.delete()
            throw e
        }
    }

    fun sweepTmp(dir: File, olderThanMillis: Long, now: Long) {
        dir.listFiles()?.forEach { file ->
            if (file.name.endsWith(".tmp") && now - file.lastModified() > olderThanMillis) file.delete()
        }
    }

    fun reconcileSnapshots(dir: File, liveKeys: Set<String>) {
        dir.listFiles()?.forEach { file ->
            if (!file.name.endsWith(".tmp") && file.name !in liveKeys) file.delete()
        }
    }

    private fun copyLimited(
        input: InputStream,
        tmp: File,
        target: File,
        limitBytes: Long,
        onProgress: (Long, Long?) -> Unit,
    ): String {
        val parent = target.parentFile ?: error("spool parent")
        if (!parent.exists() && !parent.mkdirs()) error("mkdirs")
        val free = parent.usableSpace
        val reserve = BridgePolicy.reserveBytes(free)
        if (free < reserve) {
            throw EngineException(EngineError.InsufficientStorage(reserve, free))
        }
        try {
            tmp.outputStream().use { out ->
                val sha = StreamCopy.copyLimited(input, out, limitBytes) { copied ->
                    onProgress(copied, null)
                }
                if (!tmp.renameTo(target)) {
                    throw IOException("rename")
                }
                return sha
            }
        } catch (e: ErrnoException) {
            tmp.delete()
            if (e.errno == OsConstants.ENOSPC) {
                throw EngineException(EngineError.InsufficientStorage(reserve, parent.usableSpace))
            }
            throw IOException(e)
        }
    }
}

private suspend fun <T> InputStream.readCancellable(
    io: CoroutineDispatcher,
    block: (InputStream) -> T,
): T = coroutineScope {
    val stream = this@readCancellable
    val closer = launch(Dispatchers.Unconfined) {
        try {
            awaitCancellation()
        } finally {
            try {
                stream.close()
            } catch (_: IOException) {
            }
        }
    }
    try {
        runInterruptible(io) { block(stream) }
    } finally {
        closer.cancel()
    }
}

internal fun isSeekable(pfd: android.os.ParcelFileDescriptor): Boolean = try {
    Os.lseek(pfd.fileDescriptor, 0L, OsConstants.SEEK_CUR)
    true
} catch (_: ErrnoException) {
    false
}
