package com.example.viewer.engine.richtext

import com.example.viewer.core.io.FileSource
import com.example.viewer.core.model.Confidence
import com.example.viewer.core.model.DocumentBlock
import com.example.viewer.core.model.DocumentMetadata
import com.example.viewer.core.model.DocumentSession
import com.example.viewer.core.model.EpubBlocks
import com.example.viewer.core.model.EngineResult
import com.example.viewer.core.model.Fb2Blocks
import com.example.viewer.core.model.FormatSniffer
import com.example.viewer.core.model.MarkdownBlocks
import com.example.viewer.core.model.OutlineNode
import com.example.viewer.core.model.ReadingPosition
import com.example.viewer.core.model.RenderConfig
import com.example.viewer.core.model.SearchResult
import com.example.viewer.core.model.SessionCapability
import com.example.viewer.core.model.engineCall
import com.example.viewer.engine.api.DocumentEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import java.util.zip.ZipFile
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RichTextEngine @Inject constructor() : DocumentEngine {
    override val id: String = "richtext"

    override fun sniff(header: ByteArray, name: String?, mime: String?): Confidence {
        val hit = FormatSniffer.sniff(header, name, mime)
        return if (hit.format in RICH) hit.confidence else Confidence.NONE
    }

    override suspend fun open(source: FileSource, config: RenderConfig): EngineResult<DocumentSession> = engineCall {
        val header = source.peekHeader()
        val format = FormatSniffer.sniff(header, source.displayName, source.mimeType).format
        val blocks = when (format) {
            "md" -> MarkdownBlocks.parse(source.openBufferedStream().reader().use { it.readText() })
            "fb2" -> Fb2Blocks.parse(source.openBufferedStream().reader().use { it.readText() })
            "epub" -> {
                val pfd = source.requireSeekableDescriptor()
                val file = java.io.File.createTempFile("porto-epub", ".epub")
                android.os.ParcelFileDescriptor.AutoCloseInputStream(pfd).use { input ->
                    file.outputStream().use { input.copyTo(it) }
                }
                ZipFile(file).use { EpubBlocks.parse(it) }.also { file.delete() }
            }
            else -> throw com.example.viewer.core.model.EngineException(
                com.example.viewer.core.model.EngineError.CorruptedOrUnsupported(null),
            )
        }
        BlockSession(source.displayName, format, blocks)
    }

    private companion object {
        val RICH = setOf("md", "fb2", "epub")
    }
}

class BlockSession(
    title: String,
    format: String,
    val blocks: List<DocumentBlock>,
) : DocumentSession, SessionCapability.Searchable, SessionCapability.Outlinable {
    private val position = MutableStateFlow<ReadingPosition>(ReadingPosition.Block(blocks.firstOrNull()?.id ?: 0, 0))
    override val metadata = DocumentMetadata(title, format, null, null)
    override val capabilities: Set<SessionCapability> = setOf(this as SessionCapability.Searchable, this)
    override val initialPosition: ReadingPosition get() = position.value
    override fun observePosition(): Flow<ReadingPosition> = position
    override fun progressOf(position: ReadingPosition): Float {
        val id = (position as? ReadingPosition.Block)?.blockId ?: return 0f
        if (blocks.isEmpty()) return 0f
        val index = blocks.indexOfFirst { it.id == id }.coerceAtLeast(0)
        return index.toFloat() / blocks.size.toFloat()
    }

    override fun search(query: String): Flow<SearchResult> = flow {
        if (query.isBlank()) return@flow
        var ordinal = 0L
        blocks.forEach { block ->
            val text = when (block) {
                is DocumentBlock.Heading -> block.text.text
                is DocumentBlock.Paragraph -> block.text.text
                is DocumentBlock.Quote -> block.text.text
                is DocumentBlock.ListItem -> block.text.text
                is DocumentBlock.CodeBlock -> block.code
                else -> ""
            }
            if (text.contains(query, ignoreCase = true)) {
                ordinal++
                emit(SearchResult(ReadingPosition.Block(block.id), text.take(80), ordinal))
            }
        }
    }

    override suspend fun outline(): List<OutlineNode> = EpubBlocks.outline(blocks)

    fun moveTo(blockId: Int) {
        position.value = ReadingPosition.Block(blockId, 0)
    }

    override suspend fun release() = Unit
}
