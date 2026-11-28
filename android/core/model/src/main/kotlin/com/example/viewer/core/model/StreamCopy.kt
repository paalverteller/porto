package com.example.viewer.core.model

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest

class SnapshotLimitException : IOException("snapshot limit")

object StreamCopy {
    fun copyLimited(
        input: InputStream,
        output: OutputStream,
        limitBytes: Long,
        onProgress: (copied: Long) -> Unit = {},
    ): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(64 * 1024)
        var copied = 0L
        var sinceReport = 0L
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            copied += read
            if (copied > limitBytes) throw SnapshotLimitException()
            digest.update(buffer, 0, read)
            output.write(buffer, 0, read)
            sinceReport += read
            if (sinceReport >= 1024L * 1024L) {
                onProgress(copied)
                sinceReport = 0L
            }
        }
        output.flush()
        onProgress(copied)
        return Fingerprints.hex(digest.digest())
    }
}
