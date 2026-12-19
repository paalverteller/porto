package com.example.viewer.ui

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserException
import java.io.StringReader
import java.util.Locale

// porto-patch: 36

/**
 * One XHTML chapter of an EPUB book (interim viewer): headings, paragraphs, bold and italic, list items and tables as
 * plain cells. Images, links, styles and page layout are not shown. A damaged chapter keeps the text read before the error.
 */
internal class XhtmlReader {
    private val doc = DocBuilder()
    private var bold = 0
    private var italic = 0
    private var skip = 0
    private var pre = 0
    private var listDepth = 0
    private var fresh = true

    fun read(xml: ByteArray) {
        try {
            val parser = parserFor(xml)
            parser.forEachEvent { event ->
                when (event) {
                    XmlPullParser.START_TAG -> onStart(parser.name.lowercase(Locale.ROOT))
                    XmlPullParser.END_TAG -> onEnd(parser.name.lowercase(Locale.ROOT))
                    XmlPullParser.TEXT -> onText(parser.text)
                }
            }
        } catch (expected: XmlPullParserException) {
            // The text read so far is kept.
        }
        flush()
    }

    fun build(): OfficeDocument = doc.build()

    private fun onStart(name: String) {
        if (name in SKIP_TAGS) skip++
        if (skip > 0) return
        when {
            name in HEADINGS -> block(HEADINGS.getValue(name))
            name == "li" -> {
                listDepth++
                block(0)
            }
            name == "pre" -> {
                pre++
                block(0)
            }
            name in BLOCKS -> block(0)
            name == "br" -> doc.addText("\n", bold > 0, italic > 0)
            name == "b" || name == "strong" -> bold++
            name == "i" || name == "em" || name == "cite" -> italic++
            name == "table" -> {
                flush()
                doc.startTable()
            }
            name == "tr" -> doc.startRow()
            name == "td" || name == "th" -> {
                flush()
                doc.startCell()
            }
        }
    }

    private fun onEnd(name: String) {
        if (name in SKIP_TAGS) {
            skip = (skip - 1).coerceAtLeast(0)
            return
        }
        if (skip > 0) return
        when {
            name in HEADINGS || name in BLOCKS -> flush()
            name == "li" -> {
                flush()
                listDepth = (listDepth - 1).coerceAtLeast(0)
            }
            name == "pre" -> {
                flush()
                pre = (pre - 1).coerceAtLeast(0)
            }
            name == "b" || name == "strong" -> bold = (bold - 1).coerceAtLeast(0)
            name == "i" || name == "em" || name == "cite" -> italic = (italic - 1).coerceAtLeast(0)
            name == "td" || name == "th" -> {
                flush()
                doc.endCell()
            }
            name == "tr" -> doc.endRow()
            name == "table" -> {
                flush()
                doc.endTable()
            }
        }
    }

    private fun onText(raw: String) {
        if (skip > 0) return
        val text = if (pre > 0) raw else WHITESPACE.replace(raw, " ")
        val shown = if (fresh && pre == 0) text.trimStart() else text
        if (shown.isEmpty()) return
        doc.addText(shown, bold > 0, italic > 0)
        fresh = false
    }

    private fun block(level: Int) {
        flush()
        doc.setHeading(level)
        doc.setListItem(listDepth > 0)
    }

    // Ends the paragraph in progress (if it has text) and starts an empty one.
    private fun flush() {
        doc.endParagraph()
        doc.startParagraph()
        fresh = true
    }

    companion object {
        private val SKIP_TAGS = setOf("head", "script", "style", "svg", "math", "nav")
        private val HEADINGS = mapOf("h1" to 1, "h2" to 2, "h3" to 3, "h4" to 4, "h5" to 5, "h6" to 6)
        private val BLOCKS = setOf(
            "p", "div", "blockquote", "dt", "dd", "figure", "figcaption", "caption", "ul", "ol", "dl",
            "section", "article", "aside", "header", "footer", "hr",
        )
        private val XML_ENTITIES = setOf("amp", "lt", "gt", "quot", "apos")

        // HTML names that XML does not know. An unknown name is dropped: the platform parser cannot load the XHTML DTD.
        private val NAMED = mapOf(
            "nbsp" to 160, "ensp" to 8194, "emsp" to 8195, "thinsp" to 8201, "shy" to 173,
            "ndash" to 8211, "mdash" to 8212, "lsquo" to 8216, "rsquo" to 8217, "sbquo" to 8218,
            "ldquo" to 8220, "rdquo" to 8221, "bdquo" to 8222, "laquo" to 171, "raquo" to 187,
            "hellip" to 8230, "bull" to 8226, "middot" to 183, "copy" to 169, "reg" to 174,
            "trade" to 8482, "deg" to 176, "times" to 215, "divide" to 247, "sect" to 167,
            "para" to 182, "euro" to 8364, "pound" to 163, "cent" to 162, "yen" to 165, "frac12" to 189,
        )
        private val DOCTYPE = Regex("<!DOCTYPE[^>\\[]*(\\[[^\\]]*\\])?\\s*>", RegexOption.IGNORE_CASE)
        private val ENTITY = Regex("&([A-Za-z][A-Za-z0-9]*);")
        private val WHITESPACE = Regex("\\s+")

        /**
         * A namespace-aware parser over [bytes] read as UTF-8. The DOCTYPE is removed (nothing is loaded or expanded) and
         * HTML entity names become numeric references.
         */
        fun parserFor(bytes: ByteArray): XmlPullParser {
            val parser = Xml.newPullParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL, false)
            parser.setInput(StringReader(clean(String(bytes, Charsets.UTF_8))))
            return parser
        }

        private fun clean(text: String): String {
            if (text.contains("<!ENTITY", ignoreCase = true)) {
                throw java.io.IOException("XML entity declarations are not supported")
            }
            val noDoctype = DOCTYPE.replace(text.removePrefix("\uFEFF"), "")
            return ENTITY.replace(noDoctype) { match -> entity(match.groupValues[1]) }
        }

        private fun entity(name: String): String =
            when {
                name in XML_ENTITIES -> "&$name;"
                else -> NAMED[name]?.let { "&#$it;" } ?: ""
            }
    }
}
