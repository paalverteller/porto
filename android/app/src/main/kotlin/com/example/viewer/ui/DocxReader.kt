package com.example.viewer.ui

import org.xmlpull.v1.XmlPullParser
import java.util.Locale

private const val W_NS = "http://schemas.openxmlformats.org/wordprocessingml/2006/main"
private const val MC_NS = "http://schemas.openxmlformats.org/markup-compatibility/2006"

private fun XmlPullParser.attr(name: String): String? = getAttributeValue(W_NS, name)

// A missing val means "on"; "0" and "false" switch the property off.
private fun XmlPullParser.flag(): Boolean {
    val value = attr("val") ?: return true
    return value != "0" && !value.equals("false", ignoreCase = true)
}

/**
 * word/document.xml. [styles] maps a style id to a heading level (1..9) or to -1 for a list style (see [docxStyles]).
 * Text inside mc:Fallback is skipped: Word writes text boxes twice, once for new and once for old readers.
 */
internal class DocxReader(private val styles: Map<String, Int>) {
    private val doc = DocBuilder()
    private var bold = false
    private var italic = false
    private var inParaProps = false
    private var skip = 0

    fun read(xml: ByteArray): OfficeDocument {
        val parser = newParser(xml)
        parser.forEachEvent { event ->
            when (event) {
                XmlPullParser.START_TAG -> onStart(parser)
                XmlPullParser.END_TAG -> onEnd(parser)
            }
        }
        return doc.build()
    }

    private fun onStart(parser: XmlPullParser) {
        val name = parser.name
        if (parser.namespace == MC_NS && name == "Fallback") skip++
        if (skip > 0 || parser.namespace != W_NS) return
        when (name) {
            "p" -> doc.startParagraph()
            "pPr" -> inParaProps = true
            "pStyle" -> applyStyle(parser.attr("val"))
            "numId" -> doc.setListItem(parser.attr("val") != "0")
            "r" -> resetRun()
            "b" -> if (!inParaProps) bold = parser.flag()
            "i" -> if (!inParaProps) italic = parser.flag()
            "t" -> doc.addText(parser.nextText(), bold, italic)
            "tab" -> doc.addText("    ", bold, italic)
            "br", "cr" -> doc.addText("\n", bold, italic)
            "tbl" -> doc.startTable()
            "tr" -> doc.startRow()
            "tc" -> doc.startCell()
        }
    }

    private fun onEnd(parser: XmlPullParser) {
        val name = parser.name
        if (parser.namespace == MC_NS && name == "Fallback") {
            skip = (skip - 1).coerceAtLeast(0)
            return
        }
        if (skip > 0 || parser.namespace != W_NS) return
        when (name) {
            "pPr" -> inParaProps = false
            "p" -> doc.endParagraph()
            "tc" -> doc.endCell()
            "tr" -> doc.endRow()
            "tbl" -> doc.endTable()
        }
    }

    private fun resetRun() {
        bold = false
        italic = false
    }

    private fun applyStyle(id: String?) {
        val kind = if (id == null) 0 else styles[id] ?: 0
        doc.setHeading(kind.coerceAtLeast(0))
        doc.setListItem(kind < 0)
    }
}

/**
 * word/styles.xml: style id to heading level (from the style name "heading N", "title" or the outline level) or -1 for
 * list styles. Missing or unreadable styles only mean that headings are shown as body text.
 */
internal fun docxStyles(xml: ByteArray?): Map<String, Int> {
    if (xml == null) return emptyMap()
    val result = HashMap<String, Int>()
    val parser = newParser(xml)
    var id = ""
    var name = ""
    var outline = 0
    parser.forEachEvent { event ->
        if (event == XmlPullParser.START_TAG && parser.namespace == W_NS) {
            when (parser.name) {
                "style" -> {
                    id = parser.attr("styleId") ?: ""
                    name = ""
                    outline = 0
                }
                "name" -> name = (parser.attr("val") ?: "").lowercase(Locale.ROOT)
                "outlineLvl" -> outline = (parser.attr("val")?.toIntOrNull() ?: -1) + 1
            }
        } else if (event == XmlPullParser.END_TAG && parser.namespace == W_NS && parser.name == "style") {
            val kind = styleKind(name, outline)
            if (id.isNotEmpty() && kind != 0) result[id] = kind
        }
    }
    return result
}

private fun styleKind(name: String, outline: Int): Int {
    val level = name.removePrefix("heading").trim().toIntOrNull()
    return when {
        name.startsWith("heading") && level != null && level in 1..9 -> level
        name == "title" -> 1
        outline in 1..9 -> outline
        name.startsWith("list") -> -1
        else -> 0
    }
}
