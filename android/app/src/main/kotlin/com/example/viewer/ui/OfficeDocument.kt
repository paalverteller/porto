package com.example.viewer.ui

import android.util.Xml
import com.example.viewer.core.model.XmlSafety
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserException
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipFile

/** One run of text with the character formatting that survives into the interim viewer. */
data class DocRun(val text: String, val bold: Boolean, val italic: Boolean)

sealed interface DocBlock {
    /** [heading] is 0 for body text and 1..9 for headings. */
    data class Para(val runs: List<DocRun>, val heading: Int, val listItem: Boolean) : DocBlock

    data class Table(val rows: List<List<String>>) : DocBlock
}

data class OfficeDocument(val blocks: List<DocBlock>, val truncated: Boolean)

internal const val MAX_OFFICE_FILE_BYTES = 100L * 1024 * 1024
internal const val MAX_OFFICE_BLOCKS = 20000
private const val MAX_PART_BYTES = 40 * 1024 * 1024

internal val OFFICE_MIMES = setOf(
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
    "application/vnd.oasis.opendocument.text",
    "application/epub+zip",
)

/**
 * Text of a DOCX or ODT file (interim viewer): headings, paragraphs, bold and italic, list items and tables as
 * plain cells. Images, footnotes, headers, comments and page layout are not shown. The file is opened as a zip and
 * only the one or two XML parts that are needed are read (each limited to [MAX_PART_BYTES]).
 */
object OfficeReader {
    /** Throws IOException when the file is not a readable DOCX or ODT. */
    fun read(file: File): OfficeDocument =
        try {
            ZipFile(file).use { zip -> readZip(zip) }
        } catch (e: XmlPullParserException) {
            throw IOException("Invalid document XML", e)
        }

    private fun readZip(zip: ZipFile): OfficeDocument {
        ArchiveSafety.inspect(zip)
        val docx = zip.getEntry("word/document.xml")
        if (docx != null) {
            val styles = zip.getEntry("word/styles.xml")?.let { readPart(zip, it) }
            return DocxReader(docxStyles(styles)).read(readPart(zip, docx))
        }
        if (zip.getEntry("META-INF/container.xml") != null) return EpubReader.read(zip)
        val odt = zip.getEntry("content.xml") ?: throw IOException("Not a DOCX or ODT file")
        return OdtReader().read(readPart(zip, odt))
    }

    private fun readPart(zip: ZipFile, entry: ZipEntry): ByteArray =
        ArchiveSafety.read(zip, entry, MAX_PART_BYTES)
            ?: throw IOException("Document part is too large")
}

/** Pull parser with namespace support. The platform parser does not expand external entities. */
internal fun newParser(xml: ByteArray): XmlPullParser {
    val parser = Xml.newPullParser()
    parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
    parser.setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL, false)
    parser.setInput(ByteArrayInputStream(xml), null)
    return parser
}

internal inline fun XmlPullParser.forEachEvent(handle: (Int) -> Unit) {
    var event = eventType
    while (event != XmlPullParser.END_DOCUMENT) {
        if (depth > XmlSafety.MAX_DEPTH) {
            throw IOException("XML depth limit")
        }
        handle(event)
        event = next()
    }
}

/** Collects paragraphs and tables for both readers and enforces the block limit. */
internal class DocBuilder {
    private val blocks = ArrayList<DocBlock>()
    private val runs = ArrayList<DocRun>()
    private val rows = ArrayList<List<String>>()
    private var cells = ArrayList<String>()
    private val cell = StringBuilder()
    private var heading = 0
    private var listItem = false
    private var tableDepth = 0
    private var truncated = false

    fun startParagraph() {
        runs.clear()
        heading = 0
        listItem = false
    }

    fun setHeading(level: Int) {
        heading = level
    }

    fun setListItem(value: Boolean) {
        listItem = value
    }

    fun addText(text: String, bold: Boolean, italic: Boolean) {
        if (text.isNotEmpty()) runs.add(DocRun(text, bold, italic))
    }

    fun endParagraph() {
        val text = runs.joinToString("") { it.text }
        if (text.isNotBlank()) {
            if (tableDepth > 0) appendToCell(text) else add(DocBlock.Para(runs.toList(), heading, listItem))
        }
        runs.clear()
    }

    fun startTable() {
        tableDepth++
    }

    fun startRow() {
        if (tableDepth == 1) cells = ArrayList()
    }

    fun startCell() {
        if (tableDepth == 1) cell.setLength(0)
    }

    fun endCell() {
        if (tableDepth == 1) cells.add(cell.toString().trim())
    }

    fun endRow() {
        if (tableDepth == 1) rows.add(cells)
    }

    fun endTable() {
        tableDepth = (tableDepth - 1).coerceAtLeast(0)
        if (tableDepth == 0 && rows.isNotEmpty()) {
            add(DocBlock.Table(rows.toList()))
            rows.clear()
        }
    }

    fun build(): OfficeDocument = OfficeDocument(blocks, truncated)

    private fun appendToCell(text: String) {
        if (cell.isNotEmpty()) cell.append(' ')
        cell.append(text.trim())
    }

    private fun add(block: DocBlock) {
        if (blocks.size < MAX_OFFICE_BLOCKS) blocks.add(block) else truncated = true
    }
}
