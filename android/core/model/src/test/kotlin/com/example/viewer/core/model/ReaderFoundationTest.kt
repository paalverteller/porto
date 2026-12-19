package com.example.viewer.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.util.concurrent.CancellationException

class ReaderFoundationTest {
    @Test
    fun pdf_misleadingFilename_magicWins() {
        val hit = FormatSniffer.sniff("%PDF-1.7".toByteArray(), "data.txt", "text/plain")
        assertEquals("pdf", hit.format)
        assertEquals(Confidence.EXACT, hit.confidence)
    }

    @Test
    fun pdf_misleadingOfficeExtension_magicWins() {
        val hit = FormatSniffer.sniff("%PDF-1.7".toByteArray(), "data.docx", null)
        assertEquals("pdf", hit.format)
    }

    @Test
    fun ordinaryZip_isNotConfirmedEpub() {
        val header = byteArrayOf(0x50, 0x4b, 0x03, 0x04)
        val hit = FormatSniffer.sniff(header, "archive.zip", "application/zip")
        assertTrue(hit.format.startsWith("unsupported"))
    }

    @Test
    fun epub_signatureAndExtension_isCandidate() {
        val header = byteArrayOf(0x50, 0x4b, 0x03, 0x04)
        val hit = FormatSniffer.sniff(header, "BOOK.EPUB", null)
        assertEquals("epub", hit.format)
        assertEquals(Confidence.HIGH, hit.confidence)
    }

    @Test
    fun spreadsheet_namedCsv_isNotText() {
        val header = byteArrayOf(0xd0.toByte(), 0xcf.toByte(), 0x11, 0xe0.toByte())
        val hit = FormatSniffer.sniff(header, "sheet.csv", "application/vnd.ms-excel")
        assertEquals("unsupported:xls", hit.format)
    }

    @Test
    fun binary_namedText_rejected() {
        val data = byteArrayOf(1, 0, 2, 3)
        val hit = FormatSniffer.sniff(data, "data.txt", "text/plain")
        assertTrue(hit.format.startsWith("unsupported"))
    }

    @Test
    fun png_namedPdf_rejected() {
        val header = byteArrayOf(0x89.toByte(), 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a)
        val hit = FormatSniffer.sniff(header, "photo.pdf", "application/pdf")
        assertTrue(hit.format.startsWith("unsupported"))
    }

    @Test
    fun markdown_longAlias_recognized() {
        val hit = FormatSniffer.sniff("# Title".toByteArray(), "README.MARKDOWN", null)
        assertEquals("md", hit.format)
    }

    @Test
    fun mime_caseAndParameters_normalized() {
        val hit = FormatSniffer.sniff("{}".toByteArray(), null, "Application/JSON; charset=UTF-8")
        assertEquals("json", hit.format)
    }

    @Test
    fun missingMime_extensionStillWorks() {
        assertEquals("csv", FormatSniffer.sniff("a,b".toByteArray(), "data.CSV", null).format)
    }

    @Test
    fun fb2_xmlDistinction_preserved() {
        val book = "<FictionBook><body/></FictionBook>".toByteArray()
        assertEquals("fb2", FormatSniffer.sniff(book, "book.xml", "application/xml").format)
        assertEquals("xml", FormatSniffer.sniff("<root/>".toByteArray(), "data.xml", null).format)
    }

    @Test
    fun utf16Bom_notMisclassifiedAsBinary() {
        val bytes = byteArrayOf(0xff.toByte(), 0xfe.toByte(), 65, 0)
        assertFalse(ReaderHeader.binary(bytes))
        assertEquals("txt", FormatSniffer.sniff(bytes, "a.txt", null).format)
    }

    @Test
    fun shortHeaderReads_completeBoundedHeader() {
        val bytes = ByteArray(20000) { (it % 127).toByte() }
        val input = object : ByteArrayInputStream(bytes) {
            override fun read(buffer: ByteArray, offset: Int, length: Int): Int =
                super.read(buffer, offset, minOf(3, length))
        }
        val header = ReaderHeader.read(input)
        assertEquals(BridgePolicy.HEADER_BYTES, header.size)
        assertTrue(bytes.copyOf(header.size).contentEquals(header))
        assertEquals(bytes.size - header.size, input.available())
    }

    @Test
    fun header_emptyStream_returnsEmpty() {
        assertTrue(ReaderHeader.read(ByteArrayInputStream(byteArrayOf())).isEmpty())
    }

    @Test(expected = IOException::class)
    fun header_zeroRead_failsWithoutSpinning() {
        val input = object : InputStream() {
            override fun read(): Int = 0
            override fun read(buffer: ByteArray, offset: Int, length: Int): Int = 0
        }
        ReaderHeader.read(input)
    }

    @Test
    fun oneShotStream_headerAndCopy_preserveEveryByte() {
        val bytes = ByteArray(25000) { (it % 251).toByte() }
        val input = ByteArrayInputStream(bytes).buffered(BridgePolicy.HEADER_BYTES)
        input.mark(BridgePolicy.HEADER_BYTES)
        val header = ReaderHeader.read(input)
        input.reset()
        val output = ByteArrayOutputStream()
        val hash = StreamCopy.copyLimited(input, output, bytes.size.toLong())
        assertTrue(header.contentEquals(bytes.copyOf(header.size)))
        assertTrue(bytes.contentEquals(output.toByteArray()))
        assertEquals(Fingerprints.sha256(bytes), hash)
    }

    @Test
    fun lyingSize_limitEnforcedDuringCopy() {
        val input = ByteArrayInputStream(ByteArray(100000))
        val output = ByteArrayOutputStream()
        var rejected = false
        try {
            StreamCopy.copyLimited(input, output, 100L)
        } catch (expected: SnapshotLimitException) {
            rejected = true
        }
        assertTrue(rejected)
        assertTrue(output.size() <= 100)
        assertEquals(99899, input.available())
    }

    @Test
    fun streamCopy_exactLimitAccepted() {
        val bytes = ByteArray(65536) { 37 }
        val output = ByteArrayOutputStream()
        val hash = StreamCopy.copyLimited(ByteArrayInputStream(bytes), output, 65536L)
        assertEquals(Fingerprints.sha256(bytes), hash)
        assertTrue(bytes.contentEquals(output.toByteArray()))
    }

    @Test(expected = IOException::class)
    fun streamCopy_zeroRead_neverSpins() {
        val input = object : InputStream() {
            override fun read(): Int = 0
            override fun read(buffer: ByteArray, offset: Int, length: Int): Int = 0
        }
        StreamCopy.copyLimited(input, ByteArrayOutputStream(), 8L)
    }

    @Test(expected = CancellationException::class)
    fun streamCopy_cancellationPropagates() {
        StreamCopy.copyLimited(
            ByteArrayInputStream(ByteArray(32)),
            ByteArrayOutputStream(),
            64L,
            checkpoint = { throw CancellationException("cancelled") },
        )
    }

    @Test
    fun sameHeaderDifferentContent_fullIdentityDiffers() {
        val first = ByteArray(10000) { 7 }
        val second = first.copyOf()
        second[9999] = 9
        val firstQuick = Fingerprints.quick(10000L, first.copyOf(8192))
        val secondQuick = Fingerprints.quick(10000L, second.copyOf(8192))
        assertEquals(firstQuick, secondQuick)
        assertNotEquals(Fingerprints.sha256(first), Fingerprints.sha256(second))
    }

    @Test
    fun unknownMetadata_noAccidentalCacheIdentity() {
        assertNotEquals(Fingerprints.volatile(), Fingerprints.volatile())
        assertFalse(BridgePolicy.sizesMatch(null, null))
    }

    @Test
    fun storageReserve_checksRemainingCapacity() {
        assertTrue(StorageBudget.canWrite(1000L, 100L, 900L))
        assertFalse(StorageBudget.canWrite(1000L, 100L, 901L))
        assertFalse(StorageBudget.canWrite(0L, 0L, 1L))
        assertFalse(StorageBudget.canWrite(100L, 101L, 0L))
        assertFalse(StorageBudget.canWrite(100L, 0L, -1L))
    }

    @Test
    fun storageReserve_largeVolume_isCapped() {
        assertEquals(256L * 1024 * 1024, BridgePolicy.reserveBytes(10L * 1024 * 1024 * 1024))
        assertEquals(100L, BridgePolicy.reserveBytes(1000L))
    }

    @Test
    fun virtualLine_exactBoundaryBeforeNewline_noPhantomLine() {
        assertEquals(listOf("abcd", "x"), virtualLines("abcd\nx", 4))
        assertEquals(listOf("abcd", ""), virtualLines("abcd\n", 4))
    }

    @Test
    fun virtualLine_crlfBoundary_preserved() {
        assertEquals(listOf("abcd", "ef"), virtualLines("abcd\r\nef", 4))
        assertEquals(listOf("abc", "ef"), virtualLines("abc\r\nef", 4))
    }

    @Test
    fun virtualLine_emptyAndTrailingLines_preserved() {
        assertEquals(listOf(""), virtualLines(""))
        assertEquals(listOf("", ""), virtualLines("\n"))
        assertEquals(listOf("a", "", "b", ""), virtualLines("a\n\nb\n"))
    }

    @Test
    fun virtualLine_surrogatePair_notSplit() {
        val smile = "\uD83D\uDE00"
        val result = virtualLines("abc" + smile + "x", 4)
        assertEquals(listOf("abc", smile + "x"), result)
    }

    @Test
    fun charset_windows1251_detected() {
        val expected = "\u041f\u0440\u0438\u0432\u0435\u0442"
        val bytes = expected.toByteArray(charset("windows-1251"))
        assertEquals(expected, String(bytes, ReaderHeader.charset(bytes)))
    }

    @Test
    fun charset_utf8Boundary_notMistakenForLegacyEncoding() {
        val prefix = "a".repeat(8191)
        val sample = (prefix + "\u041f").toByteArray().copyOf(8192)
        assertEquals(Charsets.UTF_8, ReaderHeader.charset(sample))
    }
}
