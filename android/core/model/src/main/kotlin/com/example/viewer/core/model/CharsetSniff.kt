package com.example.viewer.core.model

fun interface CharsetDetector {
    fun detect(sample: ByteArray): String?
}

object CharsetSniffer {
    fun sniff(bytes: ByteArray, detector: CharsetDetector): String {
        bom(bytes)?.let { return it }
        xmlEncoding(bytes)?.let { return it }
        return detector.detect(bytes) ?: "UTF-8"
    }

    fun bom(bytes: ByteArray): String? {
        if (bytes.size >= 3 &&
            bytes[0] == 0xEF.toByte() &&
            bytes[1] == 0xBB.toByte() &&
            bytes[2] == 0xBF.toByte()
        ) {
            return "UTF-8"
        }
        if (bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) return "UTF-16LE"
        if (bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) return "UTF-16BE"
        return null
    }

    fun xmlEncoding(bytes: ByteArray): String? {
        val window = String(bytes, 0, minOf(bytes.size, 240), Charsets.ISO_8859_1)
        if (!window.contains("<?xml")) return null
        val match = ENCODING.find(window) ?: return null
        return match.groupValues[1]
    }

    private val ENCODING = Regex("""encoding\s*=\s*["']([A-Za-z0-9._\-]+)["']""", RegexOption.IGNORE_CASE)
}
