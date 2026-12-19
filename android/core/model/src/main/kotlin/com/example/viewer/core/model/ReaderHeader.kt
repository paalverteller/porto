package com.example.viewer.core.model

import java.io.IOException
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.CharBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction

object ReaderHeader {
    private val png = byteArrayOf(0x89.toByte(), 0x50, 0x4e, 0x47)
    private val jpeg = byteArrayOf(0xff.toByte(), 0xd8.toByte(), 0xff.toByte())
    private val gif = "GIF8".toByteArray(Charsets.US_ASCII)
    private val archive = byteArrayOf(0x50, 0x4b, 0x03, 0x04)
    private val emptyArchive = byteArrayOf(0x50, 0x4b, 0x05, 0x06)
    private val compound = byteArrayOf(0xd0.toByte(), 0xcf.toByte(), 0x11, 0xe0.toByte())
    private val pdf = "%PDF-".toByteArray(Charsets.US_ASCII)

    fun read(
        input: InputStream,
        limit: Int = BridgePolicy.HEADER_BYTES,
        checkpoint: () -> Unit = {},
    ): ByteArray {
        require(limit in 0..BridgePolicy.HEADER_BYTES)
        val buffer = ByteArray(limit)
        var offset = 0
        while (offset < limit) {
            checkpoint()
            val count = input.read(buffer, offset, limit - offset)
            if (count < 0) break
            if (count == 0) throw IOException("Provider returned zero bytes")
            offset += count
        }
        checkpoint()
        return if (offset == limit) buffer else buffer.copyOf(offset)
    }

    fun isPdf(bytes: ByteArray): Boolean = matches(bytes, pdf)

    fun isArchive(bytes: ByteArray): Boolean =
        matches(bytes, archive) || matches(bytes, emptyArchive)

    fun isCompound(bytes: ByteArray): Boolean = matches(bytes, compound)

    fun binary(bytes: ByteArray): Boolean {
        if (matches(bytes, png) || matches(bytes, jpeg) || matches(bytes, gif)) return true
        if (isCompound(bytes) || isArchive(bytes)) return true
        val bom = CharsetSniffer.bom(bytes)
        if (bom == "UTF-16LE" || bom == "UTF-16BE") return false
        val end = minOf(bytes.size, BridgePolicy.HEADER_BYTES)
        if (end == 0) return false
        var controls = 0
        for (index in 0 until end) {
            val value = bytes[index].toInt() and 0xff
            if (value == 0) return true
            if (value in 1..8 || value in 14..31) controls++
        }
        return controls >= 4 && controls * 10 > end
    }

    fun charset(bytes: ByteArray): Charset {
        val sample = if (bytes.size > BridgePolicy.HEADER_BYTES) {
            bytes.copyOf(BridgePolicy.HEADER_BYTES)
        } else {
            bytes
        }
        val name = CharsetSniffer.sniff(sample) { detect(it) }
        return try {
            Charset.forName(name)
        } catch (expected: IllegalArgumentException) {
            Charsets.UTF_8
        }
    }

    private fun detect(bytes: ByteArray): String {
        if (bytes.isEmpty()) return "UTF-8"
        val decoder = Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
        val result = decoder.decode(
            ByteBuffer.wrap(bytes),
            CharBuffer.allocate(bytes.size),
            bytes.size < BridgePolicy.HEADER_BYTES,
        )
        return if (result.isError) "windows-1251" else "UTF-8"
    }

    private fun matches(bytes: ByteArray, signature: ByteArray): Boolean =
        bytes.size >= signature.size && signature.indices.all { bytes[it] == signature[it] }
}
