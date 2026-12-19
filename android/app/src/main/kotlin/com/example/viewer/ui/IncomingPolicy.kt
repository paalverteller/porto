package com.example.viewer.ui

import java.util.Locale

internal object IncomingPolicy {
    private const val HEADER_BYTES = 8192
    private const val MAX_NAME_LENGTH = 512
    private const val UTF16_LE = 0xff
    private const val UTF16_BE = 0xfe
    private val authorityPattern = Regex("[A-Za-z0-9_.-]+")
    private val mimePattern = Regex("[a-z0-9!#&^.+-]+/[a-z0-9!#&^.+-]+")

    fun authorities(values: Iterable<String>): Set<String> =
    values.flatMap { it.split(';') }
        .map { it.trim().lowercase(Locale.ROOT) }
        .filter { it.isNotEmpty() }
        .toSet()

    fun accepts(scheme: String?, authority: String?, own: Set<String>): Boolean {
    if (scheme != "content") return false
    val value = authority ?: return false
    if (!authorityPattern.matches(value)) return false
    return value.lowercase(Locale.ROOT) !in own
}

fun displayName(providerName: String?, fallback: String?): String {
    val candidate = providerName?.takeIf { it.isNotBlank() }
        ?: fallback?.takeIf { it.isNotBlank() }
        ?: "document"
    val value = candidate.substringAfterLast('/').substringAfterLast('\\')
        .filterNot { it.isISOControl() }
        .trim()
        .take(MAX_NAME_LENGTH)
    return value.ifBlank { "document" }
}

fun mime(value: String?): String? {
    val normalized = value?.substringBefore(';')?.trim()?.lowercase(Locale.ROOT)
    return normalized?.takeIf { mimePattern.matches(it) }
}

fun binary(bytes: ByteArray, length: Int): Boolean {
    val end = minOf(length, bytes.size, HEADER_BYTES)
    if (end < 1) return false
    if (end >= 2 && utf16Bom(bytes)) return false
    return (0 until end).any { bytes[it] == 0.toByte() }
}

private fun utf16Bom(bytes: ByteArray): Boolean {
    val first = bytes[0].toInt() and UTF16_LE
    val second = bytes[1].toInt() and UTF16_LE
    return (first == UTF16_LE && second == UTF16_BE) ||
        (first == UTF16_BE && second == UTF16_LE)
}

}
