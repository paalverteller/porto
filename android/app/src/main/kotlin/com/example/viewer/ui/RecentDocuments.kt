package com.example.viewer.ui

internal class RecentDocuments(initial: List<String>) {
    var current: List<String> = initial.distinct()
        private set

    fun record(uri: String): List<String> {
        val updated = listOf(uri) + current.filterNot { it == uri }
        current = updated.take(MAX_ENTRIES)
        return updated.drop(MAX_ENTRIES)
    }

    fun remove(uri: String): Boolean {
        val existed = uri in current
        current = current.filterNot { it == uri }
        return existed
    }

    fun clear(): List<String> {
        val removed = current
        current = emptyList()
        return removed
    }

    private companion object {
        const val MAX_ENTRIES = 10
    }
}
