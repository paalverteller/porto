package com.example.viewer.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

class ArchiveSafetyTest {
    private fun fixture(bytes: ByteArray, action: (ZipFile) -> Unit) {
        val file = File.createTempFile("porto-archive-", ".zip")
        try {
            ZipOutputStream(file.outputStream()).use { output ->
                output.putNextEntry(ZipEntry("fixture.txt"))
                output.write(bytes)
                output.closeEntry()
            }
            ZipFile(file).use { zip -> action(zip) }
        } finally {
            file.delete()
        }
    }

    @Test
    fun archive_smallEntry_preservesContent() {
        val bytes = "synthetic archive document".toByteArray()
        fixture(bytes) { zip ->
            ArchiveSafety.inspect(zip)
            val entry = requireNotNull(zip.getEntry("fixture.txt"))
            val actual = requireNotNull(ArchiveSafety.read(zip, entry, bytes.size))
            assertTrue(bytes.contentEquals(actual))
        }
    }

    @Test
    fun archive_partAboveLocalLimit_notAllocated() {
        fixture("123456789".toByteArray()) { zip ->
            val entry = requireNotNull(zip.getEntry("fixture.txt"))
            assertNull(ArchiveSafety.read(zip, entry, 8))
        }
    }

    @Test
    fun archive_emptyEntry_readsEmpty() {
        fixture(byteArrayOf()) { zip ->
            ArchiveSafety.inspect(zip)
            val entry = requireNotNull(zip.getEntry("fixture.txt"))
            assertEquals(0, requireNotNull(ArchiveSafety.read(zip, entry, 0)).size)
        }
    }

    @Test
    fun archive_expansionRatio_rejected() {
        var rejected = false
        fixture(ByteArray(1024 * 1024)) { zip ->
            try {
                ArchiveSafety.inspect(zip)
            } catch (expected: IOException) {
                rejected = true
            }
        }
        assertTrue(rejected)
    }
}
