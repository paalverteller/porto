package com.example.viewer.core.model

import java.io.File
import java.security.MessageDigest
import java.util.UUID

enum class FingerprintLevel { QUICK, FULL, VOLATILE }

enum class DocumentKind { LIBRARY, TRANSIENT }

enum class DocStatus { READY, COPYING, FAILED, ORIGINAL_ONLY }

data class IngestedDocument(
    val documentId: Long,
    val kind: DocumentKind,
    val status: DocStatus,
    val spoolKey: String?,
)

data class SpoolHandle(
    val key: String,
    val file: File,
    val sizeBytes: Long,
    val sha256Hex: String,
)

sealed interface SnapshotResult {
    data class Copied(val handle: SpoolHandle) : SnapshotResult
    data object TooLargeForSnapshot : SnapshotResult
}

object Fingerprints {
    fun quick(sizeBytes: Long?, header8k: ByteArray): String {
        val size = sizeBytes?.toString() ?: "u"
        return "q1:$size:${sha256(header8k)}"
    }

    fun full(sha256Hex: String): String = "f1:$sha256Hex"

    fun volatile(): String = "v1:${UUID.randomUUID()}"

    fun level(raw: String): FingerprintLevel = when {
        raw.startsWith("f1:") -> FingerprintLevel.FULL
        raw.startsWith("q1:") -> FingerprintLevel.QUICK
        else -> FingerprintLevel.VOLATILE
    }

    fun sha256(bytes: ByteArray): String = hex(MessageDigest.getInstance("SHA-256").digest(bytes))

    fun hex(bytes: ByteArray): String {
        val out = CharArray(bytes.size * 2)
        val alphabet = "0123456789abcdef".toCharArray()
        bytes.forEachIndexed { index, byte ->
            val v = byte.toInt() and 0xff
            out[index * 2] = alphabet[v ushr 4]
            out[index * 2 + 1] = alphabet[v and 0x0f]
        }
        return String(out)
    }
}

object BridgePolicy {
    const val TTL_MILLIS: Long = 14L * 24L * 60L * 60L * 1000L
    const val SNAPSHOT_LIMIT_BYTES: Long = 100L * 1024L * 1024L
    const val SMALL_FILE_BYTES: Long = 4L * 1024L * 1024L
    const val AUTO_PIN_CAP_BYTES: Long = 1024L * 1024L * 1024L
    const val CACHE_MAX_BYTES: Long = 512L * 1024L * 1024L
    const val PERSISTED_GRANT_CAP: Int = 128
    const val HEADER_BYTES: Int = 8192
    const val HARD_LINE_CHARS: Int = 4096
    const val SEARCH_RESULT_CAP: Int = 1000
    const val ZIP_RATIO_LIMIT: Int = 100
    const val ZIP_ENTRY_LIMIT: Long = 512L * 1024L * 1024L
    const val ZIP_TOTAL_LIMIT: Long = 1024L * 1024L * 1024L
    const val SEND_MULTIPLE_CAP: Int = 20

    fun ttlExpiresAt(nowMillis: Long): Long = nowMillis + TTL_MILLIS

    fun autoPinForProgress(progress: Float): Boolean = progress >= 0.02f && progress < 0.98f

    fun clearAutoPin(progress: Float): Boolean = progress >= 0.98f

    fun sizesMatch(left: Long?, right: Long?): Boolean =
        left != null && right != null && left == right

    fun reserveBytes(freeBytes: Long): Long = minOf(256L * 1024L * 1024L, freeBytes / 10L)

    fun releaseCountForGrantCap(persisted: Int, cap: Int = PERSISTED_GRANT_CAP): Int {
        val room = cap - 2
        return if (persisted >= room) persisted - room + 1 else 0
    }
}
