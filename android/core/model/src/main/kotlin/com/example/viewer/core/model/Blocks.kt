package com.example.viewer.core.model

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

data class RichText(
    val text: String,
    val spans: ImmutableList<Span> = persistentListOf(),
) {
    sealed interface Span {
        val start: Int
        val end: Int

        data class Bold(override val start: Int, override val end: Int) : Span
        data class Italic(override val start: Int, override val end: Int) : Span
        data class Monospace(override val start: Int, override val end: Int) : Span
        data class Link(override val start: Int, override val end: Int, val url: String) : Span
        data class Highlight(override val start: Int, override val end: Int) : Span
    }
}

sealed interface DocumentBlock {
    val id: Int

    data class Heading(
        override val id: Int,
        val level: Int,
        val text: RichText,
        val anchor: String?,
    ) : DocumentBlock

    data class Paragraph(override val id: Int, val text: RichText) : DocumentBlock

    data class CodeBlock(override val id: Int, val language: String?, val code: String) : DocumentBlock

    data class Quote(override val id: Int, val text: RichText) : DocumentBlock

    data class ListItem(
        override val id: Int,
        val depth: Int,
        val bullet: String,
        val text: RichText,
    ) : DocumentBlock

    data class Image(
        override val id: Int,
        val sourceUri: String,
        val altText: String?,
        val aspectRatio: Float?,
    ) : DocumentBlock

    data class Table(
        override val id: Int,
        val previewRows: ImmutableList<ImmutableList<RichText>>,
        val totalRows: Long?,
        val modelRef: TabularRef?,
    ) : DocumentBlock

    data class ThematicBreak(override val id: Int) : DocumentBlock
}

data class TabularRef(val sourceId: String, val rowCount: Long?, val columnCount: Int)
