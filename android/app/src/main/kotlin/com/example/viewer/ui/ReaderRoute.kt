package com.example.viewer.ui

import com.example.viewer.core.model.FormatSniffer
import com.example.viewer.core.model.ReaderHeader
import java.util.Locale

internal enum class ReaderRoute {
    TEXT,
    PDF,
    ARCHIVE,
    EXTERNAL,
    ;

    companion object {
        private val archiveExtensions = setOf("docx", "odt", "epub")
        private val supportedText = setOf("txt", "log", "json", "xml", "csv", "tsv", "md")
        private val sourceExtensions = setOf(
            "html", "htm", "xhtml", "yaml", "yml", "toml",
            "ini", "cfg", "conf", "srt", "vtt",
        )
        private val excludedMimes = setOf(
            "text/vcard", "text/x-vcard", "text/calendar", "text/rtf",
            "application/rtf",
        )

        fun resolve(header: ByteArray, name: String, mime: String?): ReaderRoute {
            val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
            val type = IncomingPolicy.mime(mime)
            if (ReaderHeader.isPdf(header)) return PDF
            if (ReaderHeader.isCompound(header)) return EXTERNAL
            if (type in excludedMimes) return EXTERNAL
            if (ReaderHeader.isArchive(header)) {
                return if (ext in archiveExtensions || type in OFFICE_MIMES) ARCHIVE else EXTERNAL
            }
            if (ReaderHeader.binary(header)) return EXTERNAL
            val hit = FormatSniffer.sniff(header, name, type)
            if (hit.format in supportedText) return TEXT
            if (ext in sourceExtensions && type != "application/vnd.ms-excel") return TEXT
            return EXTERNAL
        }
    }
}
