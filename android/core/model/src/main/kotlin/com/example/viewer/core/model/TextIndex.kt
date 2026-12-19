package com.example.viewer.core.model

/**
 * Virtual lines: split on newline, then hard-split at [hardLimit] characters.
 * A file that is one enormous line still scrolls.
 */
fun virtualLines(text: String, hardLimit: Int = BridgePolicy.HARD_LINE_CHARS): List<String> {
    require(hardLimit > 0)
    val lines = ArrayList<String>()
    var start = 0
    var cursor = 0
    while (cursor < text.length) {
        val char = text[cursor]
        val newline = char == '\n' || char == '\r'
        if (newline) {
            lines.add(text.substring(start, cursor))
            if (char == '\r' && text.getOrNull(cursor + 1) == '\n') cursor++
            cursor++
            start = cursor
        } else {
            if (cursor - start >= hardLimit) {
                lines.add(text.substring(start, cursor))
                start = cursor
            }
            val pair = char.isHighSurrogate() &&
                text.getOrNull(cursor + 1)?.isLowSurrogate() == true
            if (pair && cursor > start && cursor - start + 2 > hardLimit) {
                lines.add(text.substring(start, cursor))
                start = cursor
            }
            cursor += if (pair) 2 else 1
        }
    }
    lines.add(text.substring(start))
    return lines
}

class SparseLineIndex(private val stride: Int = 64) {
    private val byteOffsets = ArrayList<Long>()

    init {
        require(stride > 0)
    }
    var lineCount: Int = 0
        private set

    fun append(byteOffsetOfLine: Long) {
        if (lineCount % stride == 0) byteOffsets.add(byteOffsetOfLine)
        lineCount++
    }

    fun nearest(line: Int): Pair<Int, Long> {
        if (lineCount == 0 || byteOffsets.isEmpty()) return 0 to 0L
        val clamped = line.coerceIn(0, lineCount - 1)
        val bucket = (clamped / stride).coerceAtMost(byteOffsets.lastIndex)
        return (bucket * stride) to byteOffsets[bucket]
    }
}

fun progressFromBytes(offset: Long, size: Long?): Float {
    if (size == null || size <= 0L) return 0f
    return (offset.toDouble() / size.toDouble()).toFloat().coerceIn(0f, 1f)
}

data class TextHit(val line: Int, val charOffset: Int, val preview: String)

fun searchVirtualLines(
    lines: Sequence<String>,
    query: String,
    cap: Int = BridgePolicy.SEARCH_RESULT_CAP,
): List<TextHit> {
    if (query.isEmpty() || cap <= 0) return emptyList()
    val needle = query.lowercase()
    val hits = ArrayList<TextHit>()
    lines.forEachIndexed { index, line ->
        if (hits.size >= cap) return hits
        val found = line.lowercase().indexOf(needle)
        if (found >= 0) {
            val start = (found - 24).coerceAtLeast(0)
            val end = (found + needle.length + 24).coerceAtMost(line.length)
            hits.add(TextHit(index, found, line.substring(start, end)))
        }
    }
    return hits
}
