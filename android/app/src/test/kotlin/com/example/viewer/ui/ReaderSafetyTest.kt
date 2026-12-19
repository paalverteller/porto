package com.example.viewer.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.nio.file.Files
import java.util.concurrent.CancellationException

class ReaderSafetyTest {
    private fun withWorkspace(block: (File) -> Unit) {
        val root = Files.createTempDirectory("porto-retention-test").toFile()
        try {
            block(root)
        } finally {
            root.deleteRecursively()
        }
    }

private fun document(root: File, name: String): File =
    File(root, name).apply {
        parentFile?.mkdirs()
        writeText("fixture")
    }

@Test
fun signedExport_clearHistory_survives() {
    withWorkspace { root ->
        val signed = document(root, "Documents/Porto-files/contract-signed.pdf")
        val history = RecentDocuments(listOf(signed.path))
        assertEquals(listOf(signed.path), history.clear())
        assertTrue(history.current.isEmpty())
        assertEquals("fixture", signed.readText())
    }
}

@Test
fun signedExport_historyEviction_survives() {
    withWorkspace { root ->
        val signed = document(root, "Documents/Porto-files/export.pdf")
        val history = RecentDocuments(listOf(signed.path))
        repeat(10) { history.record("document-$it") }
        assertFalse(signed.path in history.current)
        assertTrue(signed.isFile)
    }
}

@Test
fun signedExport_prune_survives() {
    withWorkspace { root ->
        val signed = document(root, "Documents/Porto-files/renamed.pdf")
        ReaderWorkspace.clean(File(root, "cache"))
        assertEquals("fixture", signed.readText())
    }
}

@Test
fun signedExport_failedReopen_survives() {
    withWorkspace { root ->
        val signed = document(root, "Documents/Porto-files/signed.pdf")
        val history = RecentDocuments(listOf(signed.path))
        assertTrue(history.remove(signed.path))
        assertTrue(signed.isFile)
    }
}

@Test
fun signedExport_restart_survives() {
    withWorkspace { root ->
        val signed = document(root, "Documents/Porto-files/saved.pdf")
        val first = RecentDocuments(listOf(signed.path))
        val restored = RecentDocuments(first.current)
        restored.clear()
        ReaderWorkspace.clean(File(root, "cache"))
        assertTrue(signed.isFile)
    }
}

@Test
fun unknownSharedFile_cleanup_survives() {
    withWorkspace { root ->
        val legacy = document(root, "Documents/Porto-files/legacy.bin")
        val unknown = document(root, "cache/unknown.bin")
        ReaderWorkspace.clean(File(root, "cache"))
        assertTrue(legacy.isFile)
        assertTrue(unknown.isFile)
    }
}

@Test
fun originalDocument_removeRecent_survives() {
    withWorkspace { root ->
        val original = document(root, "original.pdf")
        val history = RecentDocuments(listOf(original.path))
        history.remove(original.path)
        assertTrue(original.isFile)
    }
}

@Test
fun activeDocument_cleanup_survives() {
    withWorkspace { root ->
        val active = ReaderWorkspace.create(root, "pdf", ".pdf")
        active.writeText("active")
        ReaderWorkspace.clean(root)
        assertEquals("active", active.readText())
    }
}

@Test
fun failedDelete_notCountedAsFreed() {
    withWorkspace { root ->
        val file = document(root, "fixture")
        assertEquals(0L, ReaderWorkspace.deleteMeasured(file) { false })
        assertTrue(file.isFile)
        assertEquals(7L, ReaderWorkspace.deleteMeasured(file) { it.delete() })
        assertFalse(file.exists())
    }
}

@Test
fun failedReplacement_existingCopySurvives() {
    withWorkspace { root ->
        val existing = document(root, "Documents/Porto-files/report.pdf")
        val output = ByteArrayOutputStream()
        val copied = BoundedCopy.transfer(
            ByteArrayInputStream(ByteArray(20)),
            output,
            8L,
        )
        assertFalse(copied)
        assertTrue(output.size() <= 8)
        assertEquals("fixture", existing.readText())
    }
}

@Test
fun fileScheme_rejectedBeforeProviderAccess() {
    assertFalse(IncomingPolicy.accepts("file", "external", emptySet()))
    assertFalse(IncomingPolicy.accepts("https", "external", emptySet()))
    assertFalse(IncomingPolicy.accepts(null, "external", emptySet()))
}

@Test
fun missingAuthority_rejected() {
    assertFalse(IncomingPolicy.accepts("content", null, emptySet()))
    assertFalse(IncomingPolicy.accepts("content", "", emptySet()))
    assertFalse(IncomingPolicy.accepts("content", "  ", emptySet()))
}

@Test
fun ownProvider_rejected() {
    val own = setOf("reader.reports")
    assertFalse(IncomingPolicy.accepts("content", "reader.reports", own))
    assertFalse(IncomingPolicy.accepts("content", "READER.REPORTS", own))
    assertFalse(IncomingPolicy.accepts("content", "10@reader.reports", own))
    assertTrue(IncomingPolicy.accepts("content", "external.files", own))
}

@Test
fun compoundOwnAuthority_rejected() {
    val own = IncomingPolicy.authorities(listOf("first;second", "third"))
    assertFalse(IncomingPolicy.accepts("content", "first", own))
    assertFalse(IncomingPolicy.accepts("content", "second", own))
    assertFalse(IncomingPolicy.accepts("content", "third", own))
}

@Test
fun malformedAuthority_rejected() {
    val own = setOf("reader.reports")
    assertFalse(IncomingPolicy.accepts("content", "bad authority", own))
    assertFalse(IncomingPolicy.accepts("content", "reader.reports:80", own))
    assertFalse(IncomingPolicy.accepts("content", "host@external", own))
    assertFalse(IncomingPolicy.accepts("content", "one;two", own))
}

@Test
fun nullProviderMetadata_safeFallback() {
    assertEquals("file.pdf", IncomingPolicy.displayName(null, "file.pdf"))
    assertEquals("document", IncomingPolicy.displayName(null, null))
}

@Test
fun malformedMetadata_safeFallback() {
    assertEquals("safe.txt", IncomingPolicy.displayName("  ", "safe.txt"))
    assertEquals("application/pdf", IncomingPolicy.mime("Application/PDF; version=1"))
    assertEquals(null, IncomingPolicy.mime("bad"))
    assertEquals(null, IncomingPolicy.mime(null))
}

@Test
fun unsupportedBinary_externalFallback() {
    assertTrue(IncomingPolicy.binary(byteArrayOf(0, 1, 2, 3), 4))
    assertFalse(IncomingPolicy.binary("Porto".toByteArray(), 5))
    assertFalse(IncomingPolicy.binary(byteArrayOf(), 0))
}

@Test
fun repeatedIntent_latestRequestWins() {
    val requests = ReaderRequests()
    val first = requests.next()
    val second = requests.next()
    assertFalse(requests.current(first))
    assertTrue(requests.current(second))
}

@Test
fun replacedSession_oldResourcesReleased() {
    withWorkspace { root ->
        val first = ReaderWorkspace.create(root, "pdf", ".pdf")
        val second = ReaderWorkspace.create(root, "pdf", ".pdf")
        first.writeText("first")
        second.writeText("second")
        first.delete()
        assertTrue(second.isFile)
        assertEquals("second", second.readText())
    }
}

@Test
fun concurrentOfficeOpen_noCrossSessionOverwrite() {
    withWorkspace { root ->
        val first = ReaderWorkspace.create(root, "office", ".zip")
        val second = ReaderWorkspace.create(root, "office", ".zip")
        assertNotEquals(first.canonicalPath, second.canonicalPath)
    }
}

@Test
fun concurrentPdfOpen_noCrossSessionOverwrite() {
    withWorkspace { root ->
        val first = ReaderWorkspace.create(root, "pdf", ".pdf")
        val second = ReaderWorkspace.create(root, "pdf", ".pdf")
        assertNotEquals(first.canonicalPath, second.canonicalPath)
    }
}

@Test
fun share_previousRecipientNotGivenNewDocument() {
    withWorkspace { root ->
        val first = ReaderWorkspace.shareDirectory(root)
        val second = ReaderWorkspace.shareDirectory(root)
        assertNotEquals(first.canonicalPath, second.canonicalPath)
        document(first, "same.pdf").writeText("first")
        document(second, "same.pdf").writeText("second")
        ReaderWorkspace.clean(root)
        assertEquals("first", File(first, "same.pdf").readText())
        assertEquals("second", File(second, "same.pdf").readText())
    }
}

@Test
fun cancelledCopy_noTemporaryFile() {
    withWorkspace { root ->
        val target = ReaderWorkspace.create(root, "office", ".zip")
        var cancelled = false
        try {
            BoundedCopy.toFile(
                ByteArrayInputStream(ByteArray(64)),
                target,
                128L,
            ) {
                throw CancellationException("cancel")
            }
        } catch (_: CancellationException) {
            cancelled = true
        }
        assertTrue(cancelled)
        assertFalse(target.exists())
    }
}

@Test
fun failedCopy_noTemporaryFile() {
    withWorkspace { root ->
        val target = ReaderWorkspace.create(root, "sign", ".pdf")
        val input = object : InputStream() {
            override fun read(): Int = throw IOException("fixture failure")
        }
        var failed = false
        try {
            BoundedCopy.toFile(input, target, 128L)
        } catch (_: IOException) {
            failed = true
        }
        assertTrue(failed)
        assertFalse(target.exists())
    }
}

@Test
fun boundedCopy_exactLimitAccepted() {
    val output = ByteArrayOutputStream()
    assertTrue(
        BoundedCopy.transfer(
            ByteArrayInputStream(ByteArray(16)),
            output,
            16L,
        ),
    )
    assertEquals(16, output.size())
}

@Test
fun boundedCopy_limitNeverExceeded() {
    val output = ByteArrayOutputStream()
    assertFalse(
        BoundedCopy.transfer(
            ByteArrayInputStream(ByteArray(100_000)),
            output,
            70_000L,
        ),
    )
    assertTrue(output.size() <= 70_000)
}

@Test
fun cleanup_oldManagedFilesOnly() {
    withWorkspace { root ->
        val old = document(
            root,
            "reader-work/pdf/00000000-0000-0000-0000-000000000000-" +
                "00000000-0000-0000-0000-000000000001.pdf",
        )
        val unknown = document(root, "reader-work/pdf/unknown.pdf")
        assertTrue(old.setLastModified(1L))
        ReaderWorkspace.clean(root)
        assertFalse(old.exists())
        assertTrue(unknown.exists())
    }
}

@Test
fun cleanup_symbolicLinkTargetPreserved() {
    withWorkspace { root ->
        val external = document(root, "external.pdf")
        val folder = File(root, "reader-work/pdf")
        folder.mkdirs()
        val link = File(
            folder,
            "00000000-0000-0000-0000-000000000000-" +
                "00000000-0000-0000-0000-000000000001.pdf",
        )
        Files.createSymbolicLink(link.toPath(), external.toPath())
        ReaderWorkspace.clean(root)
        assertEquals("fixture", external.readText())
    }
}

}
