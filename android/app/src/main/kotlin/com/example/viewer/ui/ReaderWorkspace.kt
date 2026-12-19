package com.example.viewer.ui

import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.util.UUID

internal object ReaderWorkspace {
    private const val WORK = "reader-work"
    private const val SHARED = "shared"
    private const val WORK_RETENTION_MS = 60L * 60 * 1000
    private const val SHARE_RETENTION_MS = 7L * 24 * 60 * 60 * 1000
    private const val ID = "[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}"

    private val process = UUID.randomUUID().toString()
    private val kinds = setOf("pdf", "office", "sign")
    private val workName = Regex("$ID-$ID\\.(pdf|zip)")
    private val shareName = Regex("porto-$ID-$ID")

    fun create(cache: File, kind: String, suffix: String): File {
        require(kind in kinds)
        require(suffix == ".pdf" || suffix == ".zip")
        val work = directory(cache, WORK)
        val parent = directory(work, kind)
        val file = File(parent, "$process-${UUID.randomUUID()}$suffix")
        if (!file.createNewFile()) {
            throw IOException("Cannot reserve reader file")
        }
        return file
    }

    fun shareDirectory(cache: File): File {
        val parent = directory(cache, SHARED)
        val result = File(parent, "porto-$process-${UUID.randomUUID()}")
        if (!result.mkdir()) {
            throw IOException("Cannot reserve share directory")
        }
        return result
    }

    fun clean(cache: File): Long {
        if (!safeDirectory(cache)) return 0L
        val now = System.currentTimeMillis()
        val work = File(cache, WORK)
        val workBytes = if (safeDirectory(work)) {
            kinds.sumOf { cleanWork(File(work, it), now) }
        } else {
            0L
        }
        return workBytes + cleanShares(File(cache, SHARED), now)
    }

    fun deleteMeasured(
        file: File,
        remove: (File) -> Boolean = { it.delete() },
    ): Long {
        if (Files.isSymbolicLink(file.toPath()) || !file.isFile) return 0L
        val size = file.length()
        return if (remove(file)) size else 0L
    }

    private fun directory(parent: File, child: String): File {
        if (!safeDirectory(parent)) {
            throw IOException("Unsafe reader parent")
        }
        val folder = File(parent, child)
        if (!folder.exists()) folder.mkdir()
        if (!safeDirectory(folder)) {
            throw IOException("Unsafe reader workspace")
        }
        return folder
    }

    private fun safeDirectory(file: File): Boolean =
        !Files.isSymbolicLink(file.toPath()) && file.isDirectory

    private fun expired(file: File, now: Long, retention: Long): Boolean {
        val modified = file.lastModified()
        return modified > 0L && modified < now - retention
    }

    private fun cleanWork(parent: File, now: Long): Long {
        if (!safeDirectory(parent)) return 0L
        return parent.listFiles().orEmpty()
            .filter { workName.matches(it.name) }
            .filterNot { it.name.startsWith("$process-") }
            .filter { expired(it, now, WORK_RETENTION_MS) }
            .sumOf { deleteMeasured(it) }
    }

    private fun cleanShares(parent: File, now: Long): Long {
        if (!safeDirectory(parent)) return 0L
        return parent.listFiles().orEmpty()
            .filter { shareName.matches(it.name) }
            .filterNot { it.name.startsWith("porto-$process-") }
            .filter { safeDirectory(it) }
            .filter { expired(it, now, SHARE_RETENTION_MS) }
            .sumOf { cleanShare(it) }
    }

    private fun cleanShare(directory: File): Long {
        val removed = directory.listFiles().orEmpty()
            .sumOf { deleteMeasured(it) }
        directory.delete()
        return removed
    }
}
