package com.example.viewer.core.model

import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipFile

object EpubBlocks {
    fun parse(zip: ZipFile): List<DocumentBlock> {
        guard(zip)
        val container = readText(zip, "META-INF/container.xml")
            ?: throw EngineException(EngineError.CorruptedOrUnsupported(IllegalArgumentException("container")))
        XmlSafety.rejectDangerous(container)
        val opfPath = attr(container, "full-path")
            ?: throw EngineException(EngineError.CorruptedOrUnsupported(IllegalArgumentException("opf")))
        val opf = readText(zip, opfPath)
            ?: throw EngineException(EngineError.CorruptedOrUnsupported(IllegalArgumentException("opf missing")))
        XmlSafety.rejectDangerous(opf)
        val base = opfPath.substringBeforeLast('/', "")
        val manifest = manifest(opf)
        val spine = spine(opf)
        val blocks = ArrayList<DocumentBlock>()
        var nextId = 1
        fun id(): Int = nextId++
        val title = tagInner(opf, "dc:title") ?: tagInner(opf, "title")
        if (!title.isNullOrBlank()) {
            blocks.add(DocumentBlock.Heading(id(), 1, RichText(decodeBasic(title)), null))
        }
        for (idref in spine) {
            val href = manifest[idref] ?: continue
            val path = join(base, href)
            val html = readText(zip, path) ?: continue
            blocks.addAll(htmlBlocks(html, ::id, path))
        }
        if (blocks.isEmpty()) {
            throw EngineException(EngineError.CorruptedOrUnsupported(IllegalArgumentException("empty epub")))
        }
        return blocks
    }

    fun outline(blocks: List<DocumentBlock>): List<OutlineNode> =
        blocks.mapNotNull { block ->
            if (block is DocumentBlock.Heading) {
                OutlineNode(block.text.text, ReadingPosition.Block(block.id), emptyList())
            } else {
                null
            }
        }

    private fun htmlBlocks(html: String, id: () -> Int, path: String): List<DocumentBlock> {
        val document = Jsoup.parse(html)
        document.select("script, style").remove()
        val blocks = ArrayList<DocumentBlock>()
        val body = document.body() ?: return blocks
        for (child in body.children()) {
            appendElement(child, blocks, id, path, depth = 0)
        }
        if (blocks.isEmpty()) {
            val text = body.text().trim()
            if (text.isNotEmpty()) blocks.add(DocumentBlock.Paragraph(id(), RichText(text)))
        }
        return blocks
    }

    private fun appendElement(
        element: Element,
        blocks: MutableList<DocumentBlock>,
        id: () -> Int,
        path: String,
        depth: Int,
    ) {
        if (depth > XmlSafety.MAX_DEPTH) {
            throw EngineException(EngineError.ZipBombDetected("xhtml depth"))
        }
        when (element.tagName().lowercase()) {
            "h1", "h2", "h3", "h4", "h5", "h6" -> {
                val level = element.tagName().substring(1).toInt()
                blocks.add(DocumentBlock.Heading(id(), level, RichText(element.text()), element.id().ifBlank { null }))
            }
            "p" -> {
                val text = element.text().trim()
                if (text.isNotEmpty()) blocks.add(DocumentBlock.Paragraph(id(), RichText(text)))
            }
            "blockquote" -> blocks.add(DocumentBlock.Quote(id(), RichText(element.text())))
            "pre", "code" -> {
                if (element.tagName() == "pre" || element.parent()?.tagName() != "pre") {
                    blocks.add(DocumentBlock.CodeBlock(id(), null, element.text()))
                }
            }
            "li" -> blocks.add(DocumentBlock.ListItem(id(), depth, "•", RichText(element.text())))
            "img" -> {
                val src = element.attr("src")
                blocks.add(
                    DocumentBlock.Image(
                        id(),
                        join(path.substringBeforeLast('/', ""), src),
                        element.attr("alt").ifBlank { null },
                        null,
                    ),
                )
            }
            "hr" -> blocks.add(DocumentBlock.ThematicBreak(id()))
            else -> {
                if (element.children().isEmpty()) {
                    val text = element.text().trim()
                    if (text.isNotEmpty() && element.tagName() !in setOf("script", "style", "head")) {
                        blocks.add(DocumentBlock.Paragraph(id(), RichText(text)))
                    }
                } else {
                    for (child in element.children()) appendElement(child, blocks, id, path, depth + 1)
                }
            }
        }
    }

    private fun guard(zip: ZipFile) {
        var total = 0L
        val entries = zip.entries()
        while (entries.hasMoreElements()) {
            val entry = entries.nextElement()
            if (entry.isDirectory) continue
            checkEntry(entry)
            val size = if (entry.size >= 0) entry.size else 0L
            total += size
            if (total > BridgePolicy.ZIP_TOTAL_LIMIT) {
                throw EngineException(EngineError.ZipBombDetected("total"))
            }
        }
    }

    fun checkEntry(entry: ZipEntry) {
        if (entry.size > BridgePolicy.ZIP_ENTRY_LIMIT) {
            throw EngineException(EngineError.ZipBombDetected("entry"))
        }
        if (entry.compressedSize > 0 && entry.size > 0) {
            val ratio = entry.size / entry.compressedSize
            if (ratio > BridgePolicy.ZIP_RATIO_LIMIT) {
                throw EngineException(EngineError.ZipBombDetected("ratio"))
            }
        }
    }

    private fun readText(zip: ZipFile, path: String): String? {
        val entry = zip.getEntry(path.trimStart('/')) ?: zip.getEntry(path) ?: return null
        checkEntry(entry)
        val stream: InputStream = zip.getInputStream(entry)
        stream.use { input ->
            val buffer = ByteArray(8192)
            val out = java.io.ByteArrayOutputStream()
            var readTotal = 0L
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                readTotal += n
                if (readTotal > BridgePolicy.ZIP_ENTRY_LIMIT) {
                    throw EngineException(EngineError.ZipBombDetected("stream"))
                }
                out.write(buffer, 0, n)
            }
            val bytes = out.toByteArray()
            val charset = CharsetSniffer.sniff(bytes) { null }
            return String(bytes, charset(charset))
        }
    }

    private fun charset(name: String) = try {
        java.nio.charset.Charset.forName(name)
    } catch (_: Exception) {
        Charsets.UTF_8
    }

    private fun manifest(opf: String): Map<String, String> {
        val map = LinkedHashMap<String, String>()
        val item = Regex("""<item\b[^>]*>""", RegexOption.IGNORE_CASE)
        item.findAll(opf).forEach { match ->
            val tag = match.value
            val id = attr(tag, "id") ?: return@forEach
            val href = attr(tag, "href") ?: return@forEach
            map[id] = href
        }
        return map
    }

    private fun spine(opf: String): List<String> {
        val body = Regex("""<spine\b[^>]*>(.*?)</spine>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
            .find(opf)?.groupValues?.get(1) ?: return emptyList()
        return Regex("""idref\s*=\s*["']([^"']+)["']""").findAll(body).map { it.groupValues[1] }.toList()
    }

    private fun attr(tag: String, name: String): String? =
        Regex("""\b$name\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE).find(tag)?.groupValues?.get(1)

    private fun tagInner(xml: String, name: String): String? {
        val match = Regex("""<$name\b[^>]*>(.*?)</$name>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
            .find(xml) ?: return null
        return match.groupValues[1].replace(Regex("<[^>]+>"), "").trim()
    }

    private fun join(base: String, href: String): String {
        val clean = href.substringBefore('#')
        if (clean.startsWith("/")) return clean.trimStart('/')
        if (base.isEmpty()) return clean
        return "$base/$clean".replace("./", "")
    }

    private fun decodeBasic(text: String): String = Fb2Blocks.decode(text)
}
