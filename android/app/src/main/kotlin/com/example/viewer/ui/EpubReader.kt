package com.example.viewer.ui

import android.net.Uri
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipFile

// porto-patch: 36

/**
 * An EPUB book (interim viewer): the chapters of the reading order (the OPF spine) one after another as text. No
 * images, cover, table of contents or styles; DRM-protected books show nothing. Limits: 8 MB per chapter, 120 MB in
 * total, [MAX_OFFICE_BLOCKS] blocks; a book above a limit shows the start and a note.
 */
internal object EpubReader {
    private const val CONTAINER_PATH = "META-INF/container.xml"
    private const val MAX_PART_BYTES = 8 * 1024 * 1024
    private const val MAX_TOTAL_BYTES = 120L * 1024 * 1024
    private const val BUFFER_BYTES = 8192

    private class PackageInfo(val items: Map<String, String>, val spine: List<String>)

    /** Throws IOException when [zip] is not a readable EPUB. */
    fun read(zip: ZipFile): OfficeDocument {
        val packagePath = packagePath(zip)
        val info = parsePackage(zip, packagePath)
        val base = packagePath.substringBeforeLast('/', "")
        val chapters = info.spine
            .mapNotNull { id -> info.items[id] }
            .mapNotNull { href -> zip.getEntry(resolve(base, href)) }
        val blocks = ArrayList<DocBlock>()
        var truncated = false
        var left = MAX_TOTAL_BYTES
        for (entry in chapters) {
            if (blocks.size >= MAX_OFFICE_BLOCKS || left <= 0) break
            val bytes = readEntry(zip, entry, minOf(MAX_PART_BYTES.toLong(), left).toInt())
            if (bytes == null) {
                truncated = true
            } else {
                left -= bytes.size
                val part = XhtmlReader().also { it.read(bytes) }.build()
                val room = (MAX_OFFICE_BLOCKS - blocks.size).coerceAtLeast(0)
                blocks.addAll(part.blocks.take(room))
                if (part.truncated || part.blocks.size > room) truncated = true
            }
        }
        if (blocks.size >= MAX_OFFICE_BLOCKS) truncated = true
        return OfficeDocument(blocks, truncated)
    }

    // META-INF/container.xml names the package (OPF) file.
    private fun packagePath(zip: ZipFile): String {
        val entry = zip.getEntry(CONTAINER_PATH) ?: throw IOException("Not an EPUB file")
        val xml = readEntry(zip, entry, MAX_PART_BYTES) ?: throw IOException("EPUB container is too large")
        val parser = XhtmlReader.parserFor(xml)
        var path: String? = null
        parser.forEachEvent { event ->
            if (path == null && event == XmlPullParser.START_TAG && parser.name == "rootfile") {
                path = parser.getAttributeValue(null, "full-path")
            }
        }
        return path ?: throw IOException("EPUB has no package file")
    }

    private fun parsePackage(zip: ZipFile, path: String): PackageInfo {
        val entry = zip.getEntry(path) ?: throw IOException("EPUB package file is missing")
        val xml = readEntry(zip, entry, MAX_PART_BYTES) ?: throw IOException("EPUB package file is too large")
        val items = LinkedHashMap<String, String>()
        val spine = ArrayList<String>()
        val parser = XhtmlReader.parserFor(xml)
        parser.forEachEvent { event ->
            if (event == XmlPullParser.START_TAG) readPackageTag(parser, items, spine)
        }
        return PackageInfo(items, spine)
    }

    // manifest/item: id -> href of the readable parts; spine/itemref: the reading order.
    private fun readPackageTag(parser: XmlPullParser, items: MutableMap<String, String>, spine: MutableList<String>) {
        when (parser.name) {
            "item" -> {
                val id = parser.getAttributeValue(null, "id")
                val href = parser.getAttributeValue(null, "href")
                val type = parser.getAttributeValue(null, "media-type").orEmpty()
                if (id != null && href != null && isReadable(type)) items[id] = href
            }
            "itemref" -> parser.getAttributeValue(null, "idref")?.let { spine.add(it) }
        }
    }

    // Only (X)HTML parts are chapters; an item without a media type is given the benefit of the doubt.
    private fun isReadable(type: String): Boolean = type.isEmpty() || type.contains("html")

    // An href is relative to the folder of the package file, may be percent-encoded and may carry a #fragment.
    private fun resolve(base: String, href: String): String {
        val target = Uri.decode(href.substringBefore('#'))
        val full = if (base.isEmpty()) target else "$base/$target"
        val parts = ArrayList<String>()
        for (segment in full.split('/')) {
            when (segment) {
                "", "." -> Unit
                ".." -> if (parts.isNotEmpty()) parts.removeAt(parts.size - 1)
                else -> parts.add(segment)
            }
        }
        return parts.joinToString("/")
    }

    // Null when the part is bigger than [max] bytes.
    private fun readEntry(zip: ZipFile, entry: ZipEntry, max: Int): ByteArray? {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(BUFFER_BYTES)
        zip.getInputStream(entry).use { input ->
            var n = input.read(buffer)
            while (n >= 0 && out.size() <= max) {
                out.write(buffer, 0, n)
                n = input.read(buffer)
            }
        }
        return if (out.size() <= max) out.toByteArray() else null
    }
}
