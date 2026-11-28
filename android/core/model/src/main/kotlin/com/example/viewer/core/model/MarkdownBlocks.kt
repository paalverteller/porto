package com.example.viewer.core.model

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toPersistentList
import org.commonmark.ext.gfm.tables.TableBlock
import org.commonmark.ext.gfm.tables.TableCell
import org.commonmark.ext.gfm.tables.TableRow
import org.commonmark.ext.gfm.tables.TablesExtension
import org.commonmark.node.AbstractVisitor
import org.commonmark.node.BlockQuote
import org.commonmark.node.BulletList
import org.commonmark.node.Code
import org.commonmark.node.CustomBlock
import org.commonmark.node.Emphasis
import org.commonmark.node.FencedCodeBlock
import org.commonmark.node.HardLineBreak
import org.commonmark.node.Heading
import org.commonmark.node.IndentedCodeBlock
import org.commonmark.node.Link
import org.commonmark.node.ListItem
import org.commonmark.node.Node
import org.commonmark.node.OrderedList
import org.commonmark.node.Paragraph
import org.commonmark.node.SoftLineBreak
import org.commonmark.node.StrongEmphasis
import org.commonmark.node.Text
import org.commonmark.node.ThematicBreak
import org.commonmark.parser.Parser

object MarkdownBlocks {
    private val parser: Parser = Parser.builder()
        .extensions(listOf(TablesExtension.create()))
        .build()

    fun parse(markdown: String): List<DocumentBlock> {
        val blocks = ArrayList<DocumentBlock>()
        var nextId = 1
        fun id(): Int = nextId++
        parser.parse(markdown).accept(object : AbstractVisitor() {
            override fun visit(heading: Heading) {
                blocks.add(
                    DocumentBlock.Heading(
                        id = id(),
                        level = heading.level,
                        text = inlineRich(heading),
                        anchor = null,
                    ),
                )
            }

            override fun visit(paragraph: Paragraph) {
                if (paragraph.parent is ListItem) return
                blocks.add(DocumentBlock.Paragraph(id(), inlineRich(paragraph)))
            }

            override fun visit(blockQuote: BlockQuote) {
                blocks.add(DocumentBlock.Quote(id(), inlineRich(blockQuote)))
            }

            override fun visit(fencedCodeBlock: FencedCodeBlock) {
                blocks.add(
                    DocumentBlock.CodeBlock(
                        id(),
                        fencedCodeBlock.info,
                        fencedCodeBlock.literal.trimEnd('\n'),
                    ),
                )
            }

            override fun visit(indentedCodeBlock: IndentedCodeBlock) {
                blocks.add(DocumentBlock.CodeBlock(id(), null, indentedCodeBlock.literal.trimEnd('\n')))
            }

            override fun visit(thematicBreak: ThematicBreak) {
                blocks.add(DocumentBlock.ThematicBreak(id()))
            }

            override fun visit(bulletList: BulletList) {
                collectList(bulletList, blocks, ::id, bullet = true)
            }

            override fun visit(orderedList: OrderedList) {
                collectList(orderedList, blocks, ::id, bullet = false)
            }

            override fun visit(customBlock: CustomBlock) {
                if (customBlock is TableBlock) {
                    val rows = ArrayList<ImmutableList<RichText>>()
                    collectRows(customBlock, rows)
                    blocks.add(
                        DocumentBlock.Table(
                            id = id(),
                            previewRows = rows.toPersistentList(),
                            totalRows = rows.size.toLong(),
                            modelRef = null,
                        ),
                    )
                } else {
                    visitChildren(customBlock)
                }
            }
        })
        return blocks
    }

    private fun collectList(list: Node, blocks: MutableList<DocumentBlock>, id: () -> Int, bullet: Boolean) {
        var item = list.firstChild
        var number = 1
        while (item != null) {
            if (item is ListItem) {
                val marker = if (bullet) "•" else "$number."
                blocks.add(
                    DocumentBlock.ListItem(
                        id(),
                        depth = depthOf(item),
                        bullet = marker,
                        text = inlineRich(item),
                    ),
                )
                number++
            }
            item = item.next
        }
    }

    private fun depthOf(item: ListItem): Int {
        var depth = 0
        var node: Node? = item.parent
        while (node != null) {
            if (node is BulletList || node is OrderedList) depth++
            node = node.parent
        }
        return (depth - 1).coerceAtLeast(0)
    }

    private fun collectRows(node: Node, rows: MutableList<ImmutableList<RichText>>) {
        var child = node.firstChild
        while (child != null) {
            if (child is TableRow) rows.add(rowRich(child)) else collectRows(child, rows)
            child = child.next
        }
    }

    private fun rowRich(row: TableRow): ImmutableList<RichText> {
        val cells = ArrayList<RichText>()
        var cell = row.firstChild
        while (cell != null) {
            if (cell is TableCell) cells.add(inlineRich(cell))
            cell = cell.next
        }
        return cells.toPersistentList()
    }

    fun inlineRich(node: Node): RichText {
        val text = StringBuilder()
        val spans = ArrayList<RichText.Span>()
        fun walk(current: Node) {
            var child = current.firstChild
            while (child != null) {
                when (child) {
                    is Text -> text.append(child.literal)
                    is Code -> {
                        val start = text.length
                        text.append(child.literal)
                        spans.add(RichText.Span.Monospace(start, text.length))
                    }
                    is SoftLineBreak, is HardLineBreak -> text.append('\n')
                    is Emphasis -> {
                        val start = text.length
                        walk(child)
                        spans.add(RichText.Span.Italic(start, text.length))
                    }
                    is StrongEmphasis -> {
                        val start = text.length
                        walk(child)
                        spans.add(RichText.Span.Bold(start, text.length))
                    }
                    is Link -> {
                        val start = text.length
                        walk(child)
                        spans.add(RichText.Span.Link(start, text.length, child.destination ?: ""))
                    }
                    else -> walk(child)
                }
                child = child.next
            }
        }
        walk(node)
        return RichText(text.toString().trim(), spans.toPersistentList())
    }
}
