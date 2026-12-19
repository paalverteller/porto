package com.example.viewer.ui

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

internal object BoundedCopy {
    private const val BUFFER_BYTES = 64 * 1024

fun transfer(
    input: InputStream,
    output: OutputStream,
    limit: Long,
    checkpoint: () -> Unit = {},
): Boolean {
    require(limit >= 0L)
    val buffer = ByteArray(BUFFER_BYTES)
    var remaining = limit
    while (true) {
        checkpoint()
        val request = if (remaining >= buffer.size) {
            buffer.size
        } else {
            remaining.toInt() + 1
        }
        val count = input.read(buffer, 0, request)
        if (count < 0) return true
        if (count == 0) throw IOException("Source returned an empty read")
        if (count.toLong() > remaining) return false
        checkpoint()
        output.write(buffer, 0, count)
        remaining -= count
    }
}

fun toFile(
    input: InputStream,
    target: File,
    limit: Long,
    checkpoint: () -> Unit = {},
): Boolean {
    var completed = false
    try {
        val copied = input.use { source ->
            target.outputStream().buffered().use { output ->
                transfer(source, output, limit, checkpoint)
            }
        }
        checkpoint()
        completed = copied
        return copied
    } finally {
        if (!completed) target.delete()
    }
}

}
