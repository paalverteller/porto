package com.example.viewer.ui

import org.xmlpull.v1.XmlPullParser

private const val TEXT_NS = "urn:oasis:names:tc:opendocument:xmlns:text:1.0"
private const val TABLE_NS = "urn:oasis:names:tc:opendocument:xmlns:table:1.0"
private const val STYLE_NS = "urn:oasis:names:tc:opendocument:xmlns:style:1.0"
private const val FO_NS = "urn:oasis:names:tc:opendocument:xmlns:xsl-fo-compatible:1.0"
private const val OFFICE_NS = "urn:oasis:names:tc:opendocument:xmlns:office:1.0"
private val NO_FLAGS = false to false

// Footnotes, comments and tracked changes sit inside paragraphs and would break them up, so they are skipped.
private fun isSkipped(ns: String, name: String): Boolean =
    (ns == TEXT_NS && (name == "note" || name == "tracked-changes")) || (ns == OFFICE_NS && name == "annotation")

/**
 * content.xml of an ODT file. Bold and italic come from the automatic styles that content.xml itself defines
 * (they are listed before the body), applied to paragraphs and text:span.
 */
internal class OdtReader {
    private val doc = DocBuilder()
    private val styles = HashMap<String, Pair<Boolean, Boolean>>()
    private val flags = ArrayList<Pair<Boolean, Boolean>>()
    private var styleName: String? = null
    private var inPara = false
    private var listDepth = 0
    private var skip = 0

    fun read(xml: ByteArray): OfficeDocument {
        val parser = newParser(xml)
        parser.forEachEvent { event ->
            when (event) {
                XmlPullParser.START_TAG -> onStart(parser)
                XmlPullParser.END_TAG -> onEnd(parser)
                XmlPullParser.TEXT -> if (inPara && skip == 0) addText(parser.text)
            }
        }
        return doc.build()
    }

    private fun onStart(parser: XmlPullParser) {
        val ns = parser.namespace
        if (isSkipped(ns, parser.name)) skip++
        if (skip > 0) return
        when (ns) {
            TEXT_NS -> onTextStart(parser)
            TABLE_NS -> onTableStart(parser.name)
            STYLE_NS -> onStyleStart(parser)
        }
    }

    private fun onTextStart(parser: XmlPullParser) {
        when (parser.name) {
            "h" -> startParagraph(parser, parser.getAttributeValue(TEXT_NS, "outline-level")?.toIntOrNull() ?: 1)
            "p" -> startParagraph(parser, 0)
            "list" -> listDepth++
            "span" -> flags.add(styleFlags(parser.getAttributeValue(TEXT_NS, "style-name")))
            "s" -> addText(" ".repeat((parser.getAttributeValue(TEXT_NS, "c")?.toIntOrNull() ?: 1).coerceIn(1, 200)))
            "tab" -> addText("    ")
            "line-break" -> addText("\n")
        }
    }

    private fun onTableStart(name: String) {
        when (name) {
            "table" -> doc.startTable()
            "table-row" -> doc.startRow()
            "table-cell" -> doc.startCell()
        }
    }

    private fun onStyleStart(parser: XmlPullParser) {
        when (parser.name) {
            "style" -> styleName = parser.getAttributeValue(STYLE_NS, "name")
            "text-properties" -> recordStyle(parser)
        }
    }

    private fun recordStyle(parser: XmlPullParser) {
        val key = styleName ?: return
        val bold = parser.getAttributeValue(FO_NS, "font-weight") == "bold"
        val italic = parser.getAttributeValue(FO_NS, "font-style") == "italic"
        if (bold || italic) styles[key] = bold to italic
    }

    private fun onEnd(parser: XmlPullParser) {
        val ns = parser.namespace
        if (isSkipped(ns, parser.name)) {
            skip = (skip - 1).coerceAtLeast(0)
            return
        }
        if (skip > 0) return
        when (ns) {
            TEXT_NS -> onTextEnd(parser.name)
            TABLE_NS -> onTableEnd(parser.name)
            STYLE_NS -> if (parser.name == "style") styleName = null
        }
    }

    private fun onTextEnd(name: String) {
        when (name) {
            "h", "p" -> endParagraph()
            "list" -> listDepth = (listDepth - 1).coerceAtLeast(0)
            "span" -> if (flags.size > 1) flags.removeAt(flags.lastIndex)
        }
    }

    private fun onTableEnd(name: String) {
        when (name) {
            "table-cell" -> doc.endCell()
            "table-row" -> doc.endRow()
            "table" -> doc.endTable()
        }
    }

    private fun startParagraph(parser: XmlPullParser, level: Int) {
        inPara = true
        flags.clear()
        flags.add(styleFlags(parser.getAttributeValue(TEXT_NS, "style-name")))
        doc.startParagraph()
        doc.setHeading(level)
        doc.setListItem(listDepth > 0)
    }

    private fun endParagraph() {
        if (inPara) doc.endParagraph()
        inPara = false
    }

    private fun addText(text: String) {
        val (bold, italic) = flags.lastOrNull() ?: NO_FLAGS
        doc.addText(text, bold, italic)
    }

    private fun styleFlags(name: String?): Pair<Boolean, Boolean> = if (name == null) NO_FLAGS else styles[name] ?: NO_FLAGS
}
