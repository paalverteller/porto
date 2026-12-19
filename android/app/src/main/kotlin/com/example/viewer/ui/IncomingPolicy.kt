package com.example.viewer.ui

import com.example.viewer.core.model.ReaderHeader
import java.util.Locale

internal object IncomingPolicy {
    private const val MAX_NAME_LENGTH = 512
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
        val end = length.coerceIn(0, bytes.size)
        return ReaderHeader.binary(if (end == bytes.size) bytes else bytes.copyOf(end))
    }
}
