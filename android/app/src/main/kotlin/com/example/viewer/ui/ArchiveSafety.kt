package com.example.viewer.ui

import com.example.viewer.core.model.BridgePolicy
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipFile

internal object ArchiveSafety {
    private const val BUFFER_BYTES = 8192
    private const val MAX_ENTRIES = 20000

    fun inspect(zip: ZipFile) {
        val entries = zip.entries()
        var total = 0L
        var count = 0
        while (entries.hasMoreElements()) {
            val entry = entries.nextElement()
            count++
            if (count > MAX_ENTRIES) throw IOException("Too many archive entries")
            if (!entry.isDirectory) {
                validate(entry)
                if (entry.size > BridgePolicy.ZIP_TOTAL_LIMIT - total) {
                    throw IOException("Archive expansion limit")
                }
                total += entry.size
            }
        }
    }

    fun read(zip: ZipFile, entry: ZipEntry, maxBytes: Int): ByteArray? {
        require(maxBytes >= 0)
        validate(entry)
        if (entry.size > maxBytes.toLong()) return null
        val output = ByteArrayOutputStream(minOf(maxBytes, BUFFER_BYTES))
        val buffer = ByteArray(BUFFER_BYTES)
        zip.getInputStream(entry).use { input ->
            while (true) {
                val remaining = maxBytes - output.size()
                val request = if (remaining >= buffer.size) buffer.size else remaining + 1
                val count = input.read(buffer, 0, request)
                if (count < 0) break
                if (count == 0) throw IOException("Empty archive read")
                if (count > remaining) return null
                val next = output.size().toLong() + count
                if (next > entry.size) throw IOException("Archive size mismatch")
                output.write(buffer, 0, count)
            }
        }
        if (output.size().toLong() != entry.size) throw IOException("Incomplete archive entry")
        return output.toByteArray()
    }

    private fun validate(entry: ZipEntry) {
        val size = entry.size
        val compressed = entry.compressedSize
        if (size < 0L || compressed < 0L) throw IOException("Unknown archive size")
        if (size > BridgePolicy.ZIP_ENTRY_LIMIT) throw IOException("Archive entry limit")
        if (size == 0L) return
        if (compressed == 0L) throw IOException("Invalid archive compression")
        val minimum = (size + BridgePolicy.ZIP_RATIO_LIMIT - 1L) / BridgePolicy.ZIP_RATIO_LIMIT
        if (compressed < minimum) throw IOException("Archive expansion ratio")
    }
}
