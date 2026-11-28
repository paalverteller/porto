package com.example.viewer.core.model

import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

@Serializable
sealed interface ReadingPosition {
    @Serializable
    data class Block(val blockId: Int, val charOffset: Int = 0) : ReadingPosition

    @Serializable
    data class Page(val index: Int, val offsetYFraction: Float = 0f) : ReadingPosition

    @Serializable
    data class Cell(val row: Long, val col: Int) : ReadingPosition
}

data class SearchResult(val position: ReadingPosition, val preview: String, val ordinal: Long)

data class OutlineNode(
    val title: String,
    val position: ReadingPosition,
    val children: List<OutlineNode> = emptyList(),
)

sealed interface SessionCapability {
    interface Searchable : SessionCapability {
        fun search(query: String): Flow<SearchResult>
    }

    interface Outlinable : SessionCapability {
        suspend fun outline(): List<OutlineNode>
    }

    interface Pageable : SessionCapability {
        val pageCount: Int
        suspend fun jumpToPage(index: Int)
    }
}

interface DocumentSession {
    val metadata: DocumentMetadata
    val capabilities: Set<SessionCapability>
    val initialPosition: ReadingPosition
    fun observePosition(): Flow<ReadingPosition>
    fun progressOf(position: ReadingPosition): Float
    suspend fun release()
}

inline fun <reified T : SessionCapability> DocumentSession.capability(): T? =
    capabilities.filterIsInstance<T>().firstOrNull()
