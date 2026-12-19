package com.example.viewer.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.File
import java.nio.file.Files
import java.util.concurrent.CancellationException

class ReaderResourceTest {
    @Test
    fun pdf_regularPage_respectsPixelBudget() {
        val size = PdfRenderBudget.size(2400, 595, 842)
        assertTrue(size.first > 0)
        assertTrue(size.second > 0)
        assertTrue(size.first.toLong() * size.second <= PdfRenderBudget.MAX_PIXELS)
    }

    @Test
    fun pdf_extremePortrait_respectsBothDimensions() {
        val size = PdfRenderBudget.size(2400, 1, 100000)
        assertTrue(size.first >= 1)
        assertTrue(size.second <= PdfRenderBudget.MAX_SIDE)
        assertTrue(size.first.toLong() * size.second <= PdfRenderBudget.MAX_PIXELS)
    }

    @Test
    fun pdf_extremeLandscape_respectsPixelBudget() {
        val size = PdfRenderBudget.size(Int.MAX_VALUE, 100000, 1)
        assertTrue(size.first <= PdfRenderBudget.MAX_SIDE)
        assertTrue(size.second >= 1)
        assertTrue(size.first.toLong() * size.second <= PdfRenderBudget.MAX_PIXELS)
    }

    @Test
    fun pdf_normalPage_preservesAspectRatio() {
        val size = PdfRenderBudget.size(1000, 500, 750)
        assertEquals(1000, size.first)
        assertEquals(1500, size.second)
    }

    @Test
    fun pdf_invalidDimensions_safeFallback() {
        val size = PdfRenderBudget.size(0, 0, -1)
        assertTrue(size.first >= 1)
        assertTrue(size.second >= 1)
    }

    @Test
    fun office_existingCompatibility_preserved() {
        val zip = byteArrayOf(0x50, 0x4b, 0x03, 0x04)
        assertEquals(ReaderRoute.ARCHIVE, ReaderRoute.resolve(zip, "file.docx", null))
        assertEquals(ReaderRoute.ARCHIVE, ReaderRoute.resolve(zip, "file.odt", null))
        assertEquals(ReaderRoute.ARCHIVE, ReaderRoute.resolve(zip, "file.epub", null))
    }

    @Test
    fun office_unknownZip_externalFallback() {
        val zip = byteArrayOf(0x50, 0x4b, 0x03, 0x04)
        assertEquals(ReaderRoute.EXTERNAL, ReaderRoute.resolve(zip, "file.zip", null))
    }

    @Test
    fun pdf_disguisedAsText_routesToPdf() {
        assertEquals(
            ReaderRoute.PDF,
            ReaderRoute.resolve("%PDF-1.7".toByteArray(), "file.txt", "text/plain"),
        )
    }

    @Test
    fun markdown_sourceRoute_preserved() {
        assertEquals(
            ReaderRoute.TEXT,
            ReaderRoute.resolve("# Hello".toByteArray(), "file.markdown", null),
        )
    }

    @Test
    fun html_sourceRoute_preserved() {
        assertEquals(
            ReaderRoute.TEXT,
            ReaderRoute.resolve("<html>".toByteArray(), "file.html", "text/html"),
        )
    }

    @Test
    fun fb2_noUnverifiedRichRendererAdvertised() {
        assertEquals(
            ReaderRoute.EXTERNAL,
            ReaderRoute.resolve("<FictionBook>".toByteArray(), "book.fb2", null),
        )
    }

    @Test
    fun spreadsheet_binaryCsv_externalFallback() {
        val header = byteArrayOf(0xd0.toByte(), 0xcf.toByte(), 0x11, 0xe0.toByte())
        assertEquals(
            ReaderRoute.EXTERNAL,
            ReaderRoute.resolve(header, "file.csv", "application/vnd.ms-excel"),
        )
    }

    @Test
    fun calendar_and_contact_rejected() {
        val bytes = "BEGIN:VCARD".toByteArray()
        assertEquals(ReaderRoute.EXTERNAL, ReaderRoute.resolve(bytes, "file.txt", "text/vcard"))
        assertEquals(ReaderRoute.EXTERNAL, ReaderRoute.resolve(bytes, "file.txt", "text/calendar"))
    }

    @Test
    fun cancelledShare_incompleteFileRemoved() {
        val root = Files.createTempDirectory("porto-share-cancel").toFile()
        try {
            val dir = ReaderWorkspace.shareDirectory(root)
            val file = File(dir, "fixture.txt")
            var cancelled = false
            try {
                BoundedCopy.toFile(ByteArrayInputStream(ByteArray(128)), file, 512L) {
                    throw CancellationException("cancel")
                }
            } catch (expected: CancellationException) {
                cancelled = true
            }
            assertTrue(cancelled)
            assertFalse(file.exists())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun share_oversizedInputLeavesNoFile() {
        val root = Files.createTempDirectory("porto-share-limit").toFile()
        try {
            val file = File(ReaderWorkspace.shareDirectory(root), "fixture.bin")
            val copied = BoundedCopy.toFile(ByteArrayInputStream(ByteArray(1025)), file, 1024L)
            assertFalse(copied)
            assertFalse(file.exists())
        } finally {
            root.deleteRecursively()
        }
    }
}
