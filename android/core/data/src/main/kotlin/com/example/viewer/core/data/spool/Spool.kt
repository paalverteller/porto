package com.example.viewer.core.data.spool

import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import com.example.viewer.core.io.IoDispatcher
import com.example.viewer.core.model.BridgePolicy
import com.example.viewer.core.model.EngineError
import com.example.viewer.core.model.EngineException
import com.example.viewer.core.model.SnapshotLimitException
import com.example.viewer.core.model.SnapshotResult
import com.example.viewer.core.model.SpoolHandle
import com.example.viewer.core.model.StorageBudget
import com.example.viewer.core.model.StreamCopy
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.nio.file.Files
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpoolLocks @Inject constructor() {
    private val stripes = Array(64) { Mutex() }

    fun forKey(key: String): Mutex =
        stripes[(key.hashCode() and Int.MAX_VALUE) % stripes.size]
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
    ): SnapshotResult {
        var temporary: File? = null
        var published: File? = null
        var delivered = false
        try {
            val result = withContext(io) {
                require(limitBytes in 0L..BridgePolicy.SNAPSHOT_LIMIT_BYTES)
                ensureDirectory(snapshotDir)
                val key = UUID.randomUUID().toString()
                val tmp = File(snapshotDir, "$key.tmp")
                val target = File(snapshotDir, key)
                if (!tmp.createNewFile()) throw IOException("Cannot reserve snapshot")
                temporary = tmp
                val task = currentCoroutineContext()
                val sha = input.readCancellable(io) { stream ->
                    writeSnapshot(stream, tmp, limitBytes, { task.ensureActive() }, onProgress)
                }
                task.ensureActive()
                if (target.exists() || !tmp.renameTo(target)) {
                    throw IOException("Cannot publish snapshot")
                }
                published = target
                task.ensureActive()
                SnapshotResult.Copied(SpoolHandle(key, target, target.length(), sha))
            }
            delivered = true
            return result
        } catch (expected: SnapshotLimitException) {
            return SnapshotResult.TooLargeForSnapshot
        } catch (expected: IOException) {
            if (noSpace(expected)) {
                throw EngineException(EngineError.InsufficientStorage(1L, snapshotDir.usableSpace))
            }
            throw expected
        } catch (expected: ErrnoException) {
            if (expected.errno == OsConstants.ENOSPC) {
                throw EngineException(EngineError.InsufficientStorage(1L, snapshotDir.usableSpace))
            }
            throw IOException(expected)
        } finally {
            withContext(kotlinx.coroutines.NonCancellable + io) {
                try {
                    input.close()
                } catch (expected: IOException) {
                    // Closing an already closed provider stream may fail.
                }
                temporary?.delete()
                if (!delivered) published?.delete()
            }
        }
    }

    fun sweepTmp(dir: File, olderThanMillis: Long, now: Long) {
        require(olderThanMillis >= 0L)
        if (!dir.isDirectory || Files.isSymbolicLink(dir.toPath())) return
        dir.listFiles().orEmpty()
            .filter { it.name.endsWith(".tmp") }
            .filter { !Files.isSymbolicLink(it.toPath()) && it.isFile }
            .filter { it.lastModified() > 0L && now - it.lastModified() > olderThanMillis }
            .forEach { it.delete() }
    }

    private fun ensureDirectory(dir: File) {
        if (!dir.exists()) dir.mkdirs()
        if (!dir.isDirectory || Files.isSymbolicLink(dir.toPath())) {
            throw IOException("Unsafe snapshot directory")
        }
    }

    private fun writeSnapshot(
        input: InputStream,
        tmp: File,
        limit: Long,
        checkpoint: () -> Unit,
        onProgress: (Long, Long?) -> Unit,
    ): String {
        val parent = tmp.parentFile ?: throw IOException("Missing snapshot parent")
        val initialFree = parent.usableSpace
        val reserve = BridgePolicy.reserveBytes(initialFree)
        var available = initialFree
        var checkedBytes = 0L
        return FileOutputStream(tmp).use { output ->
            val digest = StreamCopy.copyLimited(
                input,
                output,
                limit,
                checkpoint = checkpoint,
                beforeWrite = { next ->
                    if (checkedBytes >= SPACE_CHECK_INTERVAL) {
                        available = minOf(available, parent.usableSpace)
                        checkedBytes = 0L
                    }
                    if (!StorageBudget.canWrite(available, reserve, next)) {
                        throw EngineException(EngineError.InsufficientStorage(reserve + next, available))
                    }
                    available -= next
                    checkedBytes += next
                },
                onProgress = { copied -> onProgress(copied, null) },
            )
            checkpoint()
            output.fd.sync()
            checkpoint()
            digest
        }
    }

    private fun noSpace(error: IOException): Boolean {
        var current: Throwable? = error
        repeat(8) {
            val cause = current ?: return false
            if (cause is ErrnoException && cause.errno == OsConstants.ENOSPC) return true
            if (cause.message?.contains("ENOSPC") == true) return true
            current = cause.cause
        }
        return false
    }

    private companion object {
        const val SPACE_CHECK_INTERVAL = 1024L * 1024L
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
            } catch (expected: IOException) {
                // Provider already closed.
            }
        }
    }
    try {
        runInterruptible(io) { block(stream) }
    } finally {
        closer.cancel()
    }
}

internal fun isSeekable(pfd: android.os.ParcelFileDescriptor): Boolean =
    try {
        Os.lseek(pfd.fileDescriptor, 0L, OsConstants.SEEK_CUR)
        true
    } catch (expected: ErrnoException) {
        false
    }
