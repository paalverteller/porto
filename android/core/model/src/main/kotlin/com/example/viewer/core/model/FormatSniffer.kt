package com.example.viewer.core.model

data class SniffHit(val format: String, val confidence: Confidence)

object FormatSniffer {
    private val supported = setOf(
        "txt", "log", "json", "xml", "csv", "tsv", "md", "pdf", "fb2", "epub",
    )

    private val refusedExtensions = setOf(
        "docx", "xlsx", "pptx", "odt", "rtf", "djvu", "doc", "xls", "ppt", "vcf", "ics",
    )

    fun sniff(header: ByteArray, name: String?, mime: String?): SniffHit {
        val ext = extension(name)
        val normalizedMime = mime?.substringBefore(';')?.trim()?.lowercase()
        if (ext in refusedExtensions || normalizedMime in REFUSED_MIME) {
            return SniffHit("unsupported:$ext", Confidence.EXACT)
        }
        if (isOleCompound(header) && ext != "csv" && ext != "tsv") {
            return SniffHit("unsupported:xls", Confidence.EXACT)
        }
        if (startsWith(header, PDF_MAGIC)) {
            return SniffHit("pdf", Confidence.EXACT)
        }
        if (startsWith(header, ZIP_MAGIC)) {
            return when {
                ext == "epub" || normalizedMime == "application/epub+zip" ->
                    SniffHit("epub", Confidence.HIGH)
                ext in refusedExtensions -> SniffHit("unsupported:$ext", Confidence.EXACT)
                else -> SniffHit("epub", Confidence.LOW)
            }
        }
        val latin = latin(header)
        if (latin.contains("<FictionBook") || ext == "fb2" || normalizedMime?.contains("fictionbook") == true) {
            val confidence = if (latin.contains("<FictionBook")) Confidence.HIGH else Confidence.LOW
            return SniffHit("fb2", confidence)
        }
        if (normalizedMime == "text/vcard" || normalizedMime == "text/calendar" || normalizedMime == "text/x-vcard") {
            return SniffHit("unsupported:vcard", Confidence.EXACT)
        }
        if (ext == "md" || normalizedMime == "text/markdown") return SniffHit("md", Confidence.HIGH)
        if (ext == "json" || normalizedMime == "application/json") return SniffHit("json", Confidence.HIGH)
        if (ext == "xml" || normalizedMime == "application/xml" || normalizedMime == "text/xml") {
            return SniffHit("xml", Confidence.HIGH)
        }
        if (ext == "csv" || normalizedMime == "text/csv" || normalizedMime == "application/vnd.ms-excel") {
            return SniffHit("csv", Confidence.HIGH)
        }
        if (ext == "tsv" || normalizedMime == "text/tab-separated-values") return SniffHit("tsv", Confidence.HIGH)
        if (ext == "log") return SniffHit("log", Confidence.HIGH)
        if (ext == "txt" || normalizedMime == "text/plain") return SniffHit("txt", Confidence.HIGH)
        if (ext in supported) return SniffHit(ext, Confidence.LOW)
        if (normalizedMime?.startsWith("text/") == true) return SniffHit("txt", Confidence.LOW)
        return SniffHit("unsupported", Confidence.LOW)
    }

    fun isMonospaceByDefault(format: String): Boolean =
        format == "log" || format == "json" || format == "xml" || format == "csv" || format == "tsv"

    fun isReflow(format: String): Boolean =
        format == "txt" || format == "log" || format == "json" || format == "xml" ||
            format == "csv" || format == "tsv" || format == "md" || format == "fb2" || format == "epub"

    private fun extension(name: String?): String =
        name?.substringAfterLast('.', "")?.lowercase()?.substringBefore('?') ?: ""

    private fun startsWith(header: ByteArray, magic: ByteArray): Boolean {
        if (header.size < magic.size) return false
        return magic.indices.all { header[it] == magic[it] }
    }

    private fun isOleCompound(header: ByteArray): Boolean = startsWith(header, OLE_MAGIC)

    private fun latin(header: ByteArray): String =
        String(header, 0, minOf(header.size, 512), Charsets.ISO_8859_1)

    private val PDF_MAGIC = byteArrayOf(0x25, 0x50, 0x44, 0x46)
    private val ZIP_MAGIC = byteArrayOf(0x50, 0x4b, 0x03, 0x04)
    private val OLE_MAGIC = byteArrayOf(0xD0.toByte(), 0xCF.toByte(), 0x11, 0xE0.toByte())

    private val REFUSED_MIME = setOf(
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
}
