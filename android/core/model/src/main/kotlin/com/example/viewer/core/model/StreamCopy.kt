package com.example.viewer.core.model

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest

class SnapshotLimitException : IOException("snapshot limit")

object StreamCopy {
    private const val BUFFER_BYTES = 64 * 1024
    private const val REPORT_BYTES = 1024L * 1024L

    fun copyLimited(
        input: InputStream,
        output: OutputStream,
        limitBytes: Long,
        checkpoint: () -> Unit = {},
        beforeWrite: (Long) -> Unit = {},
        onProgress: (copied: Long) -> Unit = {},
    ): String {
        require(limitBytes >= 0L)
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(BUFFER_BYTES)
        var copied = 0L
        var reported = 0L
        while (true) {
            checkpoint()
            val remaining = limitBytes - copied
            val request = if (remaining >= buffer.size) {
                buffer.size
            } else {
                remaining.toInt() + 1
            }
            val count = input.read(buffer, 0, request)
            if (count < 0) break
            if (count == 0) throw IOException("Provider returned zero bytes")
            if (count.toLong() > remaining) throw SnapshotLimitException()
            checkpoint()
            beforeWrite(count.toLong())
            output.write(buffer, 0, count)
            digest.update(buffer, 0, count)
            copied += count
            if (copied - reported >= REPORT_BYTES) {
                onProgress(copied)
                reported = copied
            }
        }
        checkpoint()
        output.flush()
        if (reported != copied || copied == 0L) onProgress(copied)
        checkpoint()
        return Fingerprints.hex(digest.digest())
    }
}
