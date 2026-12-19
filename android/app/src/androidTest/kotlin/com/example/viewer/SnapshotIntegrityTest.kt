package com.example.viewer

import android.content.Context
import android.content.ContextWrapper
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.viewer.core.data.db.DocumentEntity
import com.example.viewer.core.data.db.PortoDatabase
import com.example.viewer.core.data.repo.DocumentRepository
import com.example.viewer.core.data.spool.Spool
import com.example.viewer.core.data.spool.SpoolDirs
import com.example.viewer.core.model.BridgePolicy
import com.example.viewer.core.model.DocStatus
import com.example.viewer.core.model.DocumentKind
import com.example.viewer.core.model.Fingerprints
import com.example.viewer.core.model.ReadingPosition
import com.example.viewer.core.model.SnapshotResult
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayInputStream
import java.io.File
import java.nio.file.Files
import java.util.UUID
import java.util.concurrent.Executors

@RunWith(AndroidJUnit4::class)
class SnapshotIntegrityTest {
    private lateinit var database: PortoDatabase
    private lateinit var repository: DocumentRepository
    private lateinit var dirs: SpoolDirs
    private lateinit var root: File
    private lateinit var spool: Spool
    private val dispatcher = Executors.newFixedThreadPool(4).asCoroutineDispatcher()
    private val payload = "synthetic-document".toByteArray()
    private val full = Fingerprints.full(Fingerprints.sha256(payload))

    @Before
    fun prepare() {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
        root = Files.createTempDirectory(base.cacheDir.toPath(), "porto-room-test-").toFile()
        val isolated = object : ContextWrapper(base) {
            override fun getFilesDir(): File = File(root, "files").apply { mkdirs() }
            override fun getCacheDir(): File = File(root, "cache").apply { mkdirs() }
        }
        dirs = SpoolDirs(isolated)
        database = Room.inMemoryDatabaseBuilder(base, PortoDatabase::class.java).build()
        spool = Spool(dispatcher)
        repository = DocumentRepository(database, dirs, dispatcher)
    }

    @After
    fun cleanup() {
        if (::database.isInitialized) database.close()
        dispatcher.close()
        if (::root.isInitialized) root.deleteRecursively()
    }

    private fun scenario(block: suspend () -> Unit) {
        runBlocking {
            withTimeout(15000L) { block() }
        }
    }

    private fun row(
        created: Long,
        fingerprint: String,
        key: String? = null,
        pinned: Boolean = false,
        kind: DocumentKind = DocumentKind.TRANSIENT,
        uri: String = "content://fixture/$created",
    ) = DocumentEntity(
        uri = uri,
        kind = kind,
        status = if (key == null && kind == DocumentKind.TRANSIENT) {
            DocStatus.ORIGINAL_ONLY
        } else {
            DocStatus.READY
        },
        spoolKey = key,
        displayName = "fixture.txt",
        mimeType = "text/plain",
        sizeBytes = payload.size.toLong(),
        sourceLastModified = null,
        fingerprint = fingerprint,
        createdAt = created,
        lastOpenedAt = created,
        positionJson = null,
        ttlExpiresAt = BridgePolicy.ttlExpiresAt(created),
        pinned = pinned,
    )

    private fun snapshot(bytes: ByteArray = payload): File =
        File(dirs.snapshots, UUID.randomUUID().toString()).apply { writeBytes(bytes) }

    @Test
    fun merge_existingWithoutSnapshot_keepsIncomingSnapshot() = scenario {
        val older = repository.insert(row(1, full))
        val incoming = repository.insert(row(2, Fingerprints.volatile()))
        val file = snapshot()
        repository.upgradeToFull(incoming, full, file.name, file.length())
        val result = requireNotNull(repository.get(older))
        assertEquals(DocStatus.READY, result.status)
        assertEquals(file.name, result.spoolKey)
        assertTrue(file.isFile)
        assertNull(repository.get(incoming))
    }

    @Test
    fun merge_existingWithSnapshot_removesOnlyRedundantSnapshot() = scenario {
        val first = snapshot()
        val second = snapshot()
        val older = repository.insert(row(1, full, first.name))
        val incoming = repository.insert(row(2, Fingerprints.volatile()))
        repository.upgradeToFull(incoming, full, second.name, second.length())
        assertEquals(first.name, repository.get(older)?.spoolKey)
        assertTrue(first.isFile)
        assertFalse(second.exists())
    }

    @Test
    fun merge_preservesOlderPositionAndPin() = scenario {
        val older = repository.insert(row(1, full, pinned = true))
        repository.savePosition(older, ReadingPosition.Block(57), 0.4f)
        val incoming = repository.insert(row(2, Fingerprints.volatile()))
        val file = snapshot()
        repository.upgradeToFull(incoming, full, file.name, file.length())
        val kept = requireNotNull(repository.get(older))
        assertTrue(kept.pinned)
        assertEquals(ReadingPosition.Block(57), repository.decodePosition(kept.positionJson))
    }

    @Test
    fun merge_missingFile_neverPublishesInvalidReadyRow() = scenario {
        val id = repository.insert(row(1, Fingerprints.volatile()))
        val key = UUID.randomUUID().toString()
        repository.upgradeToFull(id, full, key, payload.size.toLong())
        val result = requireNotNull(repository.get(id))
        assertFalse(result.status == DocStatus.READY)
        assertNull(result.spoolKey)
    }

    @Test
    fun merge_olderIncomingRowRetainsIdentity() = scenario {
        val older = repository.insert(row(1, Fingerprints.volatile(), pinned = true))
        val newerFile = snapshot()
        val newer = repository.insert(row(2, full, newerFile.name))
        val file = snapshot()
        repository.upgradeToFull(older, full, file.name, file.length())
        val result = requireNotNull(repository.get(older))
        assertTrue(result.pinned)
        assertNull(repository.get(newer))
        assertTrue(File(dirs.snapshots, requireNotNull(result.spoolKey)).isFile)
    }

    @Test
    fun merge_parallelOpen_singleRetainedDocument() = scenario {
        val first = repository.insert(row(1, Fingerprints.volatile()))
        val second = repository.insert(row(2, Fingerprints.volatile()))
        val one = snapshot()
        val two = snapshot()
        coroutineScope {
            listOf(
                async(dispatcher) { repository.upgradeToFull(first, full, one.name, one.length()) },
                async(dispatcher) { repository.upgradeToFull(second, full, two.name, two.length()) },
            ).awaitAll()
        }
        val rows = database.documents().byFingerprint(full)
        assertEquals(1, rows.size)
        assertEquals(first, rows.single().documentId)
        assertTrue(File(dirs.snapshots, requireNotNull(rows.single().spoolKey)).isFile)
    }

    @Test
    fun merge_interruptedOperation_restartReconciles() = scenario {
        val missing = UUID.randomUUID().toString()
        val id = database.documents().upsert(row(1, full, missing))
        val restarted = DocumentRepository(database, dirs, dispatcher)
        restarted.reconcileMissingSnapshots()
        val result = requireNotNull(restarted.get(id))
        assertEquals(DocStatus.ORIGINAL_ONLY, result.status)
        assertNull(result.spoolKey)
    }

    @Test
    fun sharedSnapshot_removingOneRowPreservesOther() = scenario {
        val file = snapshot()
        val first = repository.insert(row(1, full, file.name))
        val second = repository.insert(row(2, full, file.name))
        repository.removeFromHistory(first)
        assertTrue(file.isFile)
        assertEquals(file.name, repository.get(second)?.spoolKey)
    }

    @Test
    fun sameHeaderDifferentContent_noPermanentFalseMerge() = scenario {
        val quick = Fingerprints.quick(10000L, ByteArray(8192))
        val first = repository.reuseOrInsert(row(1, quick))
        val second = repository.reuseOrInsert(row(2, quick))
        assertNotEquals(first, second)
        val one = snapshot()
        val otherBytes = "different-document".toByteArray()
        val two = snapshot(otherBytes)
        repository.upgradeToFull(first, full, one.name, one.length())
        repository.upgradeToFull(
            second,
            Fingerprints.full(Fingerprints.sha256(otherBytes)),
            two.name,
            two.length(),
        )
        assertEquals(2, database.documents().all().size)
    }

    @Test
    fun libraryChangedContent_positionReset() = scenario {
        val uri = "content://fixture/library"
        val first = repository.reuseOrInsert(row(1, "q1:1:a", kind = DocumentKind.LIBRARY, uri = uri))
        repository.savePosition(first, ReadingPosition.Block(10), 0.5f)
        val second = repository.reuseOrInsert(row(2, "q1:1:b", kind = DocumentKind.LIBRARY, uri = uri))
        assertEquals(first, second)
        val result = requireNotNull(repository.get(first))
        assertNull(result.positionJson)
        assertEquals(0f, result.progress, 0f)
        assertFalse(result.autoPinned)
    }

    @Test
    fun positionUpdate_doesNotOverwriteSnapshotState() = scenario {
        val id = repository.insert(row(1, Fingerprints.volatile()))
        val file = snapshot()
        coroutineScope {
            val saving = async(dispatcher) {
                repeat(20) {
                    repository.savePosition(id, ReadingPosition.Block(it), 0.5f)
                }
            }
            val attaching = async(dispatcher) {
                repository.upgradeToFull(id, full, file.name, file.length())
            }
            saving.await()
            attaching.await()
        }
        val result = requireNotNull(repository.get(id))
        assertEquals(file.name, result.spoolKey)
        assertEquals(ReadingPosition.Block(19), repository.decodePosition(result.positionJson))
        assertTrue(file.isFile)
    }

    @Test
    fun snapshotUpdate_doesNotOverwriteReadingPosition() = scenario {
        val id = repository.insert(row(1, Fingerprints.volatile()))
        repository.savePosition(id, ReadingPosition.Page(8), 0.25f)
        val file = snapshot()
        repository.upgradeToFull(id, full, file.name, file.length())
        val result = requireNotNull(repository.get(id))
        assertEquals(ReadingPosition.Page(8), repository.decodePosition(result.positionJson))
        assertEquals(0.25f, result.progress, 0f)
    }

    @Test
    fun ttl_extendsOnEveryOpen() = scenario {
        val id = repository.insert(row(1, full))
        val opened = requireNotNull(repository.touchOnOpen(id, 100000L))
        assertEquals(BridgePolicy.ttlExpiresAt(100000L), opened.ttlExpiresAt)
    }

    @Test
    fun ttl_expiredUnpinned_becomesOriginalOnly() = scenario {
        val file = snapshot()
        val id = repository.insert(row(1, full, file.name))
        repository.expireDue(BridgePolicy.ttlExpiresAt(1) + 1)
        assertEquals(DocStatus.ORIGINAL_ONLY, repository.get(id)?.status)
        assertNull(repository.get(id)?.spoolKey)
        assertFalse(file.exists())
    }

    @Test
    fun userPin_neverAutoCleared() = scenario {
        val id = repository.insert(row(1, full, pinned = true))
        repository.savePosition(id, ReadingPosition.Block(1), 0.99f)
        assertTrue(requireNotNull(repository.get(id)).pinned)
    }

    @Test
    fun snapshot_invalidKeyCannotDeleteOutsideDirectory() = scenario {
        val independent = File(root, "keep.txt").apply { writeText("keep") }
        val id = database.documents().upsert(row(1, full, "../../../keep.txt"))
        repository.removeFromHistory(id)
        assertEquals("keep", independent.readText())
    }

    @Test
    fun snapshot_lyingSize_midCopyLimitEnforced() = scenario {
        val result = spool.spoolSnapshot(dirs.snapshots, ByteArrayInputStream(ByteArray(1000)), 128L)
        assertEquals(SnapshotResult.TooLargeForSnapshot, result)
        assertTrue(dirs.snapshots.listFiles().orEmpty().isEmpty())
    }

    @Test
    fun snapshot_success_digestAndSizeMatch() = scenario {
        val result = spool.spoolSnapshot(dirs.snapshots, ByteArrayInputStream(payload))
        val copied = result as SnapshotResult.Copied
        assertEquals(Fingerprints.sha256(payload), copied.handle.sha256Hex)
        assertEquals(payload.size.toLong(), copied.handle.sizeBytes)
        assertTrue(copied.handle.file.readBytes().contentEquals(payload))
    }
}
