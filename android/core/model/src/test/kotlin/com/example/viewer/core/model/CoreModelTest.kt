package com.example.viewer.core.model

import kotlinx.coroutines.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

class FingerprintsTest {
    @Test
    fun quick_includesSizeAndHeaderDigest() {
        val header = "01234567".toByteArray()
        val value = Fingerprints.quick(12L, header)
        assertTrue(value.startsWith("q1:12:"))
        assertEquals(FingerprintLevel.QUICK, Fingerprints.level(value))
        assertEquals(value, Fingerprints.quick(12L, header))
    }

    @Test
    fun full_and_volatile_neverCollide() {
        val full = Fingerprints.full("abc")
        assertEquals("f1:abc", full)
        assertEquals(FingerprintLevel.FULL, Fingerprints.level(full))
        val a = Fingerprints.volatile()
        val b = Fingerprints.volatile()
        assertNotEquals(a, b)
        assertEquals(FingerprintLevel.VOLATILE, Fingerprints.level(a))
    }
}

class EngineCallTest {
    @Test
    fun mapsSecurityAndIo() {
        val denied = engineCall<String> { throw SecurityException("no") }
        assertTrue((denied as EngineResult.Err).error is EngineError.PermissionRevoked)
        val missing = engineCall<String> { throw java.io.FileNotFoundException("x") }
        assertTrue((missing as EngineResult.Err).error is EngineError.NotFound)
        val io = engineCall<String> { throw java.io.IOException("x") }
        assertTrue((io as EngineResult.Err).error is EngineError.Io)
        val own = engineCall<String> { throw EngineException(EngineError.PasswordRequired) }
        assertEquals(EngineError.PasswordRequired, (own as EngineResult.Err).error)
    }

    @Test
    fun cancellationPropagates() {
        var thrown = false
        try {
            engineCall<Unit> { throw CancellationException("stop") }
        } catch (_: CancellationException) {
            thrown = true
        }
        assertTrue(thrown)
    }
}

class TextIndexTest {
    @Test
    fun splitsNewlinesAndHardLimit() {
        val text = "ab\nc\n" + "x".repeat(10)
        val lines = virtualLines(text, hardLimit = 4)
        assertEquals(listOf("ab", "c", "xxxx", "xxxx", "xx"), lines)
    }

    @Test
    fun singleHugeLineIsChunked() {
        val text = "q".repeat(9000)
        val lines = virtualLines(text, hardLimit = 4096)
        assertEquals(3, lines.size)
        assertEquals(4096, lines[0].length)
        assertEquals(4096, lines[1].length)
        assertEquals(808, lines[2].length)
    }

    @Test
    fun sparseIndexSeeksNearestStride() {
        val index = SparseLineIndex(stride = 4)
        repeat(10) { index.append(it * 100L) }
        assertEquals(8 to 800L, index.nearest(9))
        assertEquals(0 to 0L, index.nearest(1))
    }

    @Test
    fun searchIsCapped() {
        val lines = (1..20).map { "hit $it" }
        val hits = searchVirtualLines(lines.asSequence(), "hit", cap = 5)
        assertEquals(5, hits.size)
        assertEquals(0, hits.first().line)
    }
}

class FormatSnifferTest {
    @Test
    fun magicAndRefused() {
        assertEquals("pdf", FormatSniffer.sniff("%PDF-1.7".toByteArray(), "a.bin", null).format)
        assertEquals(
            "unsupported:docx",
            FormatSniffer.sniff(byteArrayOf(0x50, 0x4b, 0x03, 0x04), "note.docx", null).format,
        )
        val ole = byteArrayOf(0xD0.toByte(), 0xCF.toByte(), 0x11, 0xE0.toByte(), 0, 0)
        assertEquals("unsupported:xls", FormatSniffer.sniff(ole, "sheet.bin", null).format)
        assertEquals("fb2", FormatSniffer.sniff("<FictionBook>".toByteArray(), "book.bin", null).format)
        assertEquals("epub", FormatSniffer.sniff(byteArrayOf(0x50, 0x4b, 0x03, 0x04), "a.epub", null).format)
        assertTrue(FormatSniffer.isMonospaceByDefault("json"))
        assertFalse(FormatSniffer.isMonospaceByDefault("txt"))
    }
}

class PoliciesTest {
    @Test
    fun ttlPinAndGrantCap() {
        assertEquals(14L * 24L * 60L * 60L * 1000L, BridgePolicy.ttlExpiresAt(0L))
        assertTrue(BridgePolicy.autoPinForProgress(0.4f))
        assertFalse(BridgePolicy.autoPinForProgress(0.01f))
        assertTrue(BridgePolicy.clearAutoPin(0.99f))
        assertFalse(BridgePolicy.clearAutoPin(0.5f))
        assertEquals(0, BridgePolicy.releaseCountForGrantCap(100))
        assertTrue(BridgePolicy.releaseCountForGrantCap(126) > 0)
        assertTrue(BridgePolicy.sizesMatch(4L, 4L))
        assertFalse(BridgePolicy.sizesMatch(null, 4L))
    }
}

class CharsetSnifferTest {
    @Test
    fun bomThenXmlThenDetector() {
        val bom = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte(), 'a'.code.toByte())
        assertEquals("UTF-8", CharsetSniffer.sniff(bom) { "windows-1251" })
        val xml = """<?xml version="1.0" encoding="windows-1251"?><a/>""".toByteArray(Charsets.US_ASCII)
        assertEquals("windows-1251", CharsetSniffer.sniff(xml) { "UTF-8" })
        assertEquals("KOI8-R", CharsetSniffer.sniff("privet".toByteArray()) { "KOI8-R" })
    }
}

class MarkdownBlocksTest {
    @Test
    fun headingsCodeAndTable() {
        val md = """
            # Title
            A **bold** word.
            ```
            code
            ```
            | a | b |
            | --- | --- |
            | 1 | 2 |
        """.trimIndent()
        val blocks = MarkdownBlocks.parse(md)
        assertTrue(blocks.first() is DocumentBlock.Heading)
        assertTrue(blocks.any { it is DocumentBlock.CodeBlock })
        assertTrue(blocks.any { it is DocumentBlock.Table })
        val paragraph = blocks.filterIsInstance<DocumentBlock.Paragraph>().first()
        assertTrue(paragraph.text.spans.any { it is RichText.Span.Bold })
    }
}

class Fb2BlocksTest {
    @Test
    fun readsSections() {
        val xml = """
            <FictionBook>
              <description><title-info><book-title>Мост</book-title></title-info></description>
              <body><section><title><p>Глава</p></title><p>Текст</p></section></body>
            </FictionBook>
        """.trimIndent()
        val blocks = Fb2Blocks.parse(xml)
        assertEquals("Мост", (blocks[0] as DocumentBlock.Heading).text.text)
        assertTrue(blocks.any { it is DocumentBlock.Paragraph && it.text.text == "Текст" })
    }

    @Test
    fun billionLaughsRejected() {
        val xml = """
            <!DOCTYPE lolz [<!ENTITY lol "lol"><!ENTITY lol2 "&lol;&lol;">]>
            <FictionBook><body><p>&lol2;</p></body></FictionBook>
        """.trimIndent()
        val result = engineCall { Fb2Blocks.parse(xml) }
        assertTrue((result as EngineResult.Err).error is EngineError.CorruptedOrUnsupported)
    }
}

class EpubBlocksTest {
    @Test
    fun opensXhtmlWithDoctype() {
        val file = File.createTempFile("porto-epub", ".epub")
        ZipOutputStream(file.outputStream()).use { zip ->
            fun put(name: String, text: String) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(text.toByteArray())
                zip.closeEntry()
            }
            put(
                "META-INF/container.xml",
                """<container><rootfiles><rootfile full-path="OEBPS/content.opf"/></rootfiles></container>""",
            )
            put(
                "OEBPS/content.opf",
                """
                <package>
                  <metadata><dc:title>Sample</dc:title></metadata>
                  <manifest><item id="c1" href="c1.xhtml" media-type="application/xhtml+xml"/></manifest>
                  <spine><itemref idref="c1"/></spine>
                </package>
                """.trimIndent(),
            )
            put(
                "OEBPS/c1.xhtml",
                """
                <!DOCTYPE html>
                <html><body><h1>Chapter</h1><p>Hello epub</p></body></html>
                """.trimIndent(),
            )
        }
        ZipFile(file).use { zip ->
            val blocks = EpubBlocks.parse(zip)
            assertTrue(blocks.any { it is DocumentBlock.Paragraph && it.text.text.contains("Hello") })
        }
        file.delete()
    }

    @Test
    fun zipBombRatioRejected() {
        val entry = ZipEntry("bomb.txt")
        entry.size = 10_000L
        entry.compressedSize = 10L
        val result = engineCall { EpubBlocks.checkEntry(entry) }
        assertTrue((result as EngineResult.Err).error is EngineError.ZipBombDetected)
    }
}

class SchemeContrastTest {
    @Test
    fun everyBackdropKeepsTextReadable() {
        Backdrop.entries.forEach { backdrop ->
            val c = backdrop.colors
            val pairs = listOf(
                c.onSurface to c.background,
                c.onSurface to c.surfaceContainer,
                c.onSurface to c.surfaceContainerHigh,
                c.onSurface to c.surfaceContainerHighest,
                c.onSurfaceVariant to c.background,
                c.onSurfaceVariant to c.surfaceContainer,
                c.onSurfaceVariant to c.surfaceContainerHigh,
                c.onPrimary to c.primary,
                c.onPrimaryContainer to c.primaryContainer,
                c.primary to c.background,
                c.primary to c.surfaceContainer,
            )
            pairs.forEach { (fg, bg) ->
                val ratio = contrastRatio(fg, bg)
                assertTrue("${backdrop.id}: contrast $ratio for ${fg.toUInt().toString(16)} on ${bg.toUInt().toString(16)}", ratio >= 4.5)
            }
            assertTrue("${backdrop.id}: outline", contrastRatio(c.outline, c.background) >= 3.0)
        }
    }

    @Test
    fun darkThemeKeepsTextReadable() {
        val pairs = listOf(
            Palette.Dark.onSurface to Palette.Dark.surfaceContainerHigh,
            Palette.Dark.onSurface to Palette.Dark.surfaceContainerHighest,
            Palette.Dark.onSurfaceVariant to Palette.Dark.background,
            Palette.Dark.onSurfaceVariant to Palette.Dark.surfaceContainer,
            Palette.Dark.onSurfaceVariant to Palette.Dark.surfaceContainerHigh,
            Palette.Dark.primary to Palette.Dark.background,
            Palette.Dark.primary to Palette.Dark.surfaceContainer,
        )
        pairs.forEach { (fg, bg) ->
            val ratio = contrastRatio(fg, bg)
            assertTrue("dark: contrast $ratio for ${fg.toUInt().toString(16)} on ${bg.toUInt().toString(16)}", ratio >= 4.5)
        }
        assertTrue(Palette.Dark.background == 0xFF0B0D17.toInt())
    }

    @Test
    fun idsRoundTripAndUnknownIdsFallBack() {
        assertEquals(Backdrop.entries.size, Backdrop.entries.map { it.id }.toSet().size)
        Backdrop.entries.forEach { assertEquals(it, Backdrop.fromId(it.id)) }
        ThemeMode.entries.forEach { assertEquals(it, ThemeMode.fromId(it.id)) }
        assertEquals(Backdrop.WhiteSail, Backdrop.fromId(null))
        assertEquals(Backdrop.WhiteSail, Backdrop.fromId("nope"))
        assertEquals(ThemeMode.System, ThemeMode.fromId(null))
        assertTrue(Backdrop.WhiteSail.colors.background == 0xFFFFFFFF.toInt())
    }
}

class ContrastAndReportTest {
    @Test
    fun textPairsClearAa() {
        val light = listOf(
            Palette.Light.onSurface to Palette.Light.background,
            Palette.Light.onSurface to Palette.Light.surfaceContainer,
            Palette.Light.onPrimary to Palette.Light.primary,
            Palette.Light.onPrimaryContainer to Palette.Light.primaryContainer,
            Palette.Light.onError to Palette.Light.errorContainer,
            Palette.Light.onSurface to Palette.Light.searchHighlight,
        )
        val dark = listOf(
            Palette.Dark.onSurface to Palette.Dark.background,
            Palette.Dark.onSurface to Palette.Dark.surfaceContainer,
            Palette.Dark.onPrimary to Palette.Dark.primary,
            Palette.Dark.onPrimaryContainer to Palette.Dark.primaryContainer,
            Palette.Dark.onError to Palette.Dark.errorContainer,
        )
        (light + dark).forEach { (fg, bg) ->
            val ratio = contrastRatio(fg, bg)
            assertTrue("contrast $ratio for ${fg.toUInt().toString(16)} on ${bg.toUInt().toString(16)}", ratio >= 4.5)
        }
        assertTrue(contrastRatio(Palette.Light.primary, Palette.Light.background) >= 3.0)
        assertTrue(contrastRatio(Palette.Dark.outline, Palette.Dark.background) >= 3.0)
    }

    @Test
    fun reportHasNoPathsOrNames() {
        val bucket = MetricsBucket()
        bucket.add("open_ok", "pdf", "2026-11-21", 2)
        val report = BetaReport(
            reportId = "r1",
            generatedDay = "2026-11-21",
            installDay = "2026-11-01",
            daysSinceInstall = 20,
            app = ReportApp("0.9.0-beta", "1"),
            device = ReportDevice(36, "Google", "ru"),
            counters = bucket.snapshot(),
            survey = ReportSurvey(listOf("Telegram"), "yes", "docx"),
        )
        val payload = ReportJson.encode(report)
        assertFalse(ReportJson.containsSensitivePath(payload))
        assertFalse(payload.contains("novel.fb2"))
        assertTrue(payload.contains("\"schema\": 1") || payload.contains("\"schema\":1"))
        assertEquals(2L, bucket.snapshot()["open_ok"]?.get("pdf@2026-11-21"))
    }
}
