package com.example.viewer.core.model

data class SniffHit(val format: String, val confidence: Confidence)

object FormatSniffer {
    private val refusedExtensions = setOf(
        "docx", "xlsx", "pptx", "odt", "rtf", "djvu",
        "doc", "xls", "ppt", "vcf", "ics",
    )

    private val refusedMime = setOf(
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "application/vnd.openxmlformats-officedocument.presentationml.presentation",
        "application/vnd.oasis.opendocument.text",
        "application/rtf",
        "text/rtf",
        "image/vnd.djvu",
        "text/vcard",
        "text/x-vcard",
        "text/calendar",
    )

    private val textExtensions = mapOf(
        "txt" to "txt",
        "log" to "log",
        "json" to "json",
        "xml" to "xml",
        "csv" to "csv",
        "tsv" to "tsv",
        "md" to "md",
        "markdown" to "md",
    )

    private val textMimes = mapOf(
        "text/plain" to "txt",
        "text/markdown" to "md",
        "text/x-markdown" to "md",
        "application/json" to "json",
        "application/xml" to "xml",
        "text/xml" to "xml",
        "text/csv" to "csv",
        "text/tab-separated-values" to "tsv",
    )

    private val mono = setOf("log", "json", "xml", "csv", "tsv")
    private val reflow = textExtensions.values.toSet() + setOf("fb2", "epub")

    fun sniff(header: ByteArray, name: String?, mime: String?): SniffHit {
        val ext = name?.substringBefore('?')?.substringAfterLast('.', "")?.lowercase().orEmpty()
        val type = mime?.substringBefore(';')?.trim()?.lowercase()
        if (ReaderHeader.isPdf(header)) return SniffHit("pdf", Confidence.EXACT)
        if (ReaderHeader.isCompound(header)) return unsupported("xls")
        if (ext in refusedExtensions || type in refusedMime) return unsupported(ext)
        if (ReaderHeader.isArchive(header)) return archive(ext, type)
        if (ReaderHeader.binary(header)) return unsupported("binary")
        if (ext == "pdf" || type == "application/pdf") return unsupported("pdf")
        if (ext == "epub" || type == "application/epub+zip") return unsupported("epub")
        val prefix = String(header, 0, minOf(header.size, 1024), Charsets.ISO_8859_1)
        if (prefix.contains("<FictionBook")) return SniffHit("fb2", Confidence.HIGH)
        if (ext == "fb2" || type?.contains("fictionbook") == true) {
            return SniffHit("fb2", Confidence.LOW)
        }
        if (type == "application/vnd.ms-excel" && ext != "csv") {
            return unsupported("xls")
        }
        textExtensions[ext]?.let { return SniffHit(it, Confidence.HIGH) }
        textMimes[type]?.let { return SniffHit(it, Confidence.HIGH) }
        if (type?.startsWith("text/") == true) return SniffHit("txt", Confidence.LOW)
        return SniffHit("unsupported", Confidence.LOW)
    }

    fun isMonospaceByDefault(format: String): Boolean = format in mono

    fun isReflow(format: String): Boolean = format in reflow

    private fun archive(ext: String, mime: String?): SniffHit =
        if (ext == "epub" || mime == "application/epub+zip") {
            SniffHit("epub", Confidence.HIGH)
        } else {
            unsupported("zip")
        }

    private fun unsupported(reason: String): SniffHit =
        SniffHit("unsupported:$reason", Confidence.EXACT)
}
