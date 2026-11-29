package com.example.viewer.engine.code

import android.content.Context
import com.example.viewer.core.io.FileSource
import com.example.viewer.core.model.BridgePolicy
import com.example.viewer.core.model.CharsetSniffer
import com.example.viewer.core.model.Confidence
import com.example.viewer.core.model.DocumentMetadata
import com.example.viewer.core.model.DocumentSession
import com.example.viewer.core.model.EngineResult
import com.example.viewer.core.model.FormatSniffer
import com.example.viewer.core.model.ReadingPosition
import com.example.viewer.core.model.RenderConfig
import com.example.viewer.core.model.SearchResult
import com.example.viewer.core.model.SessionCapability
import com.example.viewer.core.model.SparseLineIndex
import com.example.viewer.core.model.engineCall
import com.example.viewer.engine.api.DocumentEngine
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import java.io.BufferedReader
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TextDocumentEngine @Inject constructor(
    @ApplicationContext private val context: Context,
) : DocumentEngine {
    override val id: String = "text"

    override fun sniff(header: ByteArray, name: String?, mime: String?): Confidence {
        val hit = FormatSniffer.sniff(header, name, mime)
        return if (hit.format in TEXT) hit.confidence else Confidence.NONE
    }

    override suspend fun open(source: FileSource, config: RenderConfig): EngineResult<DocumentSession> = engineCall {
        val header = source.peekHeader()
        val hit = FormatSniffer.sniff(header, source.displayName, source.mimeType)
        val format = if (hit.format in TEXT) hit.format else "txt"
        val dir = File(context.cacheDir, "spool/cache").apply { mkdirs() }
        val file = File(dir, "read-${System.nanoTime()}")
        source.openBufferedStream().use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        TextSession(
            file = file,
            format = format,
            title = source.displayName,
            sizeBytes = file.length(),
            monospace = FormatSniffer.isMonospaceByDefault(format),
        )
    }

    private companion object {
        val TEXT = setOf("txt", "log", "json", "xml", "csv", "tsv")
    }
}

/**
 * android.icu.text.CharsetDetector is not in the SDK, so the guess is JDK-only: a sample that decodes as strict
 * UTF-8 (allowing a cut-off multi-byte character at the end) is UTF-8, anything else is windows-1251.
 * BOM and the XML declaration are handled before this by CharsetSniffer.
 */
private fun guessCharset(bytes: ByteArray): String? {
    if (bytes.isEmpty()) return null
    val decoder = Charsets.UTF_8.newDecoder()
        .onMalformedInput(CodingErrorAction.REPORT)
        .onUnmappableCharacter(CodingErrorAction.REPORT)
    for (cut in 0..3) {
        val end = bytes.size - cut
        if (end <= 0) break
        try {
            decoder.reset()
            decoder.decode(ByteBuffer.wrap(bytes, 0, end))
            return "UTF-8"
        } catch (_: CharacterCodingException) {
            // try again with fewer trailing bytes
        }
    }
    return "windows-1251"
}

class TextSession(
    private val file: File,
    private val format: String,
    title: String,
    private val sizeBytes: Long,
    val monospace: Boolean,
) : DocumentSession, SessionCapability.Searchable {
    private val charset: Charset
    private val index = SparseLineIndex(64)
    private val position = MutableStateFlow<ReadingPosition>(ReadingPosition.Block(0, 0))
    @Volatile private var indexed = false

    override val metadata = DocumentMetadata(title, format, sizeBytes, null)
    override val capabilities: Set<SessionCapability> = setOf(this)
    override val initialPosition: ReadingPosition = ReadingPosition.Block(0, 0)

    init {
        val sample = file.inputStream().use { input ->
            val buf = ByteArray(8192)
            val n = input.read(buf)
            if (n <= 0) ByteArray(0) else buf.copyOf(n)
        }
        val name = CharsetSniffer.sniff(sample) { bytes ->
            guessCharset(bytes)
        }
        charset = try {
            Charset.forName(name)
        } catch (_: Exception) {
            Charsets.UTF_8
        }
    }

    fun window(startLine: Int, count: Int): List<String> {
        ensureIndex()
        val (anchorLine, anchorByte) = index.nearest(startLine)
        return openReader(anchorByte).use { reader ->
            val out = ArrayList<String>(count)
            var line = anchorLine
            while (out.size < count) {
                val raw = reader.readLine() ?: break
                for (chunk in hardChunks(raw)) {
                    if (line >= startLine) out.add(chunk)
                    line++
                    if (out.size >= count) break
                }
            }
            out
        }
    }

    override fun observePosition(): Flow<ReadingPosition> = position

    override fun progressOf(position: ReadingPosition): Float {
        val block = (position as? ReadingPosition.Block)?.blockId ?: return 0f
        val lines = index.lineCount
        if (!indexed || lines <= 1) return 0f
        return (block.toFloat() / lines.toFloat()).coerceIn(0f, 1f)
    }

    override fun search(query: String): Flow<SearchResult> {
        if (query.isBlank()) return emptyFlow()
        return flow {
            val needle = query.lowercase()
            var ordinal = 0L
            var lineNo = 0
            openReader(0L).use { reader ->
                while (ordinal < BridgePolicy.SEARCH_RESULT_CAP) {
                    val raw = reader.readLine() ?: break
                    for (chunk in hardChunks(raw)) {
                        val at = chunk.lowercase().indexOf(needle)
                        if (at >= 0) {
                            ordinal++
                            val start = (at - 24).coerceAtLeast(0)
                            val end = (at + needle.length + 24).coerceAtMost(chunk.length)
                            emit(SearchResult(ReadingPosition.Block(lineNo, at), chunk.substring(start, end), ordinal))
                        }
                        lineNo++
                        if (ordinal >= BridgePolicy.SEARCH_RESULT_CAP) break
                    }
                }
            }
        }
    }

    fun moveTo(line: Int) {
        position.value = ReadingPosition.Block(line.coerceAtLeast(0), 0)
    }

    override suspend fun release() {
        file.delete()
    }

    private fun ensureIndex() {
        if (indexed) return
        val counting = CountingInputStream(FileInputStream(file))
        counting.bufferedReader(charset).use { reader ->
            while (true) {
                val mark = counting.count
                val raw = reader.readLine() ?: break
                hardChunks(raw).forEach { index.append(mark) }
            }
        }
        indexed = true
    }

    private fun openReader(byteOffset: Long): BufferedReader {
        val input = FileInputStream(file)
        if (byteOffset > 0) input.skip(byteOffset)
        return input.bufferedReader(charset)
    }

    private fun hardChunks(line: String): List<String> =
        if (line.length <= BridgePolicy.HARD_LINE_CHARS) listOf(line) else line.chunked(BridgePolicy.HARD_LINE_CHARS)
}

private class CountingInputStream(private val delegate: InputStream) : InputStream() {
    var count: Long = 0
        private set

    override fun read(): Int {
        val value = delegate.read()
        if (value >= 0) count++
        return value
    }

    override fun read(b: ByteArray, off: Int, len: Int): Int {
        val n = delegate.read(b, off, len)
        if (n > 0) count += n
        return n
    }

    override fun close() = delegate.close()
}
