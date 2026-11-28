package com.example.viewer.core.model

import kotlinx.collections.immutable.persistentListOf

object Fb2Blocks {
    fun parse(xml: String): List<DocumentBlock> {
        XmlSafety.rejectDangerous(xml)
        val blocks = ArrayList<DocumentBlock>()
        var nextId = 1
        fun id(): Int = nextId++
        val title = tagText(xml, "book-title").firstOrNull()
        if (!title.isNullOrBlank()) {
            blocks.add(DocumentBlock.Heading(id(), 1, RichText(title), anchor = null))
        }
        val body = extract(xml, "body").firstOrNull() ?: xml
        walk(body, blocks, ::id, depth = 0)
        if (blocks.isEmpty()) {
            throw EngineException(EngineError.CorruptedOrUnsupported(IllegalArgumentException("empty fb2")))
        }
        return blocks
    }

    private fun walk(xml: String, blocks: MutableList<DocumentBlock>, id: () -> Int, depth: Int) {
        if (depth > XmlSafety.MAX_DEPTH) {
            throw EngineException(EngineError.CorruptedOrUnsupported(IllegalArgumentException("depth")))
        }
        var cursor = 0
        while (cursor < xml.length) {
            val next = xml.indexOf('<', cursor)
            if (next < 0) break
            if (xml.startsWith("<section", next)) {
                val inner = innerOf(xml, next, "section")
                val title = extract(inner.xml, "title").firstOrNull()?.let { stripTags(it) }
                if (!title.isNullOrBlank()) {
                    blocks.add(DocumentBlock.Heading(id(), (depth + 2).coerceAtMost(6), RichText(decode(title)), null))
                }
                walk(inner.xml, blocks, id, depth + 1)
                cursor = inner.end
            } else if (xml.startsWith("<p", next) || xml.startsWith("<v", next)) {
                val name = if (xml.startsWith("<v", next)) "v" else "p"
                val inner = innerOf(xml, next, name)
                val text = decode(stripTags(inner.xml)).trim()
                if (text.isNotEmpty()) {
                    blocks.add(DocumentBlock.Paragraph(id(), RichText(text, persistentListOf())))
                }
                cursor = inner.end
            } else if (xml.startsWith("<empty-line", next)) {
                blocks.add(DocumentBlock.ThematicBreak(id()))
                cursor = xml.indexOf('>', next).let { if (it < 0) xml.length else it + 1 }
            } else if (xml.startsWith("<image", next)) {
                val end = xml.indexOf('>', next).let { if (it < 0) xml.length else it + 1 }
                val tag = xml.substring(next, end)
                val href = attr(tag, "href") ?: attr(tag, "l:href") ?: ""
                blocks.add(DocumentBlock.Image(id(), href.removePrefix("#"), altText = null, aspectRatio = null))
                cursor = end
            } else {
                cursor = next + 1
            }
        }
    }

    private data class Slice(val xml: String, val end: Int)

    private fun innerOf(xml: String, start: Int, name: String): Slice {
        val openEnd = xml.indexOf('>', start)
        if (openEnd < 0) return Slice("", xml.length)
        if (xml[openEnd - 1] == '/') return Slice("", openEnd + 1)
        val close = "</$name>"
        var depth = 1
        var index = openEnd + 1
        while (index < xml.length && depth > 0) {
            val nextOpen = xml.indexOf("<$name", index)
            val nextClose = xml.indexOf(close, index)
            if (nextClose < 0) return Slice(xml.substring(openEnd + 1), xml.length)
            if (nextOpen in 0 until nextClose) {
                depth++
                index = nextOpen + name.length + 1
            } else {
                depth--
                if (depth == 0) {
                    return Slice(xml.substring(openEnd + 1, nextClose), nextClose + close.length)
                }
                index = nextClose + close.length
            }
        }
        return Slice(xml.substring(openEnd + 1), xml.length)
    }

    private fun extract(xml: String, name: String): List<String> {
        val out = ArrayList<String>()
        var index = 0
        while (index < xml.length) {
            val start = xml.indexOf("<$name", index)
            if (start < 0) break
            val slice = innerOf(xml, start, name)
            out.add(slice.xml)
            index = slice.end
        }
        return out
    }

    private fun tagText(xml: String, name: String): List<String> =
        extract(xml, name).map { decode(stripTags(it)).trim() }

    private fun stripTags(xml: String): String = xml.replace(Regex("<[^>]+>"), "")

    private fun attr(tag: String, name: String): String? {
        val match = Regex("""$name\s*=\s*["']([^"']+)["']""").find(tag) ?: return null
        return match.groupValues[1]
    }

    fun decode(text: String): String {
        val amp = '&'
        return text
            .replace("${amp}lt;", "<")
            .replace("${amp}gt;", ">")
            .replace("${amp}quot;", "\"")
            .replace("${amp}apos;", "'")
            .replace("${amp}amp;", "&")
    }
}
