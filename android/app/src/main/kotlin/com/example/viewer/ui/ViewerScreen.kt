package com.example.viewer.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.roundToInt
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Surface
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.example.viewer.core.designsystem.PortoIconButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.viewer.MainActivity
import com.example.viewer.R
import com.example.viewer.core.designsystem.PortoBorder
import com.example.viewer.core.designsystem.PortoButton
import com.example.viewer.core.designsystem.PortoShapes
import com.example.viewer.core.designsystem.PortoTextButton

@Composable
fun ViewerScreen(
    state: ViewerState,
    onBack: () -> Unit,
    onShare: (Uri, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val headerPx = with(LocalDensity.current) { HEADER_HEIGHT.toPx() }
    val collapse = remember(headerPx) { HeaderCollapse(headerPx) }
    LaunchedEffect(state) { collapse.reset() }
    Column(modifier.fillMaxSize().nestedScroll(collapse)) {
        CollapsingHeader(collapse, headerPx) {
            ViewerHeader(title = titleOf(state), onBack = onBack, onShare = shareAction(state, onShare))
        }
        when (state) {
            is ViewerState.Text -> TextBody(state)
            is ViewerState.External -> ExternalBody(state)
            is ViewerState.Pdf -> PdfBody(state)
            is ViewerState.PdfProtected -> MessageBody(stringResource(R.string.pdf_protected))
            is ViewerState.Doc ->
                if (state.doc.blocks.isEmpty()) MessageBody(stringResource(R.string.doc_empty)) else DocBody(state)
            ViewerState.Failed -> MessageBody(stringResource(R.string.err_generic))
            else -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    }
}

private val HEADER_HEIGHT = 56.dp

// The title is fully visible until the bar is this much shown, then fades to nothing at 0.
private const val FADE_END = 0.5f

// Watches the scroll of the content below (it never consumes it): scrolling down hides the bar, scrolling up shows it.
// shift runs from -heightPx (hidden) to 0 (fully shown).
@Stable
private class HeaderCollapse(private val heightPx: Float) : NestedScrollConnection {
    var shift by mutableFloatStateOf(0f)

    fun reset() {
        shift = 0f
    }

    // 1 while the bar is fully shown, 0 once it is half hidden: the title fades out before it reaches the top edge.
    fun titleAlpha(): Float = (((heightPx + shift) / heightPx - FADE_END) / (1f - FADE_END)).coerceIn(0f, 1f)

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        shift = (shift + available.y).coerceIn(-heightPx, 0f)
        return Offset.Zero
    }
}

// Lays the bar out at its full height and reports only the visible part, so the content moves up with it.
// shift is read in the layout phase: scrolling does not recompose.
@Composable
private fun CollapsingHeader(collapse: HeaderCollapse, heightPx: Float, content: @Composable () -> Unit) {
    val line = MaterialTheme.colorScheme.outlineVariant
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .layout { measurable, constraints ->
                val full = heightPx.roundToInt()
                val placeable = measurable.measure(constraints.copy(minHeight = full, maxHeight = full))
                val shown = (full + collapse.shift).roundToInt().coerceIn(0, full)
                layout(placeable.width, shown) { placeable.place(0, shown - full) }
            }
            .clipToBounds()
            .graphicsLayer { alpha = collapse.titleAlpha() }
            .drawBehind {
                val stroke = PortoBorder.hairline.toPx()
                drawLine(line, Offset(0f, size.height - stroke / 2f), Offset(size.width, size.height - stroke / 2f), stroke)
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        content()
    }
}

// The address of the opened file, for the share button. Null while loading, on errors and on the home screen.
private fun sourceOf(state: ViewerState): Uri? = when (state) {
    is ViewerState.Text -> state.uri
    is ViewerState.External -> state.uri
    is ViewerState.Pdf -> state.uri
    is ViewerState.PdfProtected -> state.uri
    is ViewerState.Doc -> state.uri
    else -> null
}

private fun shareAction(state: ViewerState, onShare: (Uri, String) -> Unit): (() -> Unit)? {
    val uri = sourceOf(state) ?: return null
    return { onShare(uri, titleOf(state)) }
}

private fun titleOf(state: ViewerState): String = when (state) {
    is ViewerState.Text -> state.name
    is ViewerState.External -> state.name
    is ViewerState.Pdf -> state.name
    is ViewerState.PdfProtected -> state.name
    is ViewerState.Doc -> state.name
    else -> ""
}

// The title is one line with an ellipsis, so a long file name can never push the back button off screen.
@Composable
private fun ViewerHeader(title: String, onBack: () -> Unit, onShare: (() -> Unit)?) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PortoTextButton(onClick = onBack) { Text(stringResource(R.string.viewer_back)) }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 8.dp),
        )
        // Part of the header: it hides and fades together with the title bar.
        if (onShare != null) {
            PortoIconButton(onClick = onShare) {
                Icon(painterResource(R.drawable.ic_share), contentDescription = stringResource(R.string.viewer_share))
            }
        }
    }
}

// Long lines wrap inside the screen width; there is no horizontal overflow.
// The whole list is selectable (long press, drag the handles, Copy). Lines are grouped into blocks so one
// selection can cover many lines; it can only span blocks that are on screen at that moment.
@Composable
private fun TextBody(state: ViewerState.Text) {
    val family = if (state.monospace) FontFamily.Monospace else FontFamily.Default
    val blocks = remember(state.lines) { textBlocks(state.lines) }
    SelectionContainer(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        ) {
            if (state.truncated) {
                item {
                    Text(
                        text = stringResource(R.string.viewer_truncated),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
            }
            items(blocks) { block ->
                Text(
                    text = block.ifEmpty { " " },
                    style = MaterialTheme.typography.bodyLarge,
                    fontFamily = family,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private const val TEXT_BLOCK_LINES = 40
private const val TEXT_BLOCK_CHARS = 8000

// Joins lines into blocks of at most TEXT_BLOCK_LINES lines and about TEXT_BLOCK_CHARS characters.
private fun textBlocks(lines: List<String>): List<String> {
    val blocks = ArrayList<String>()
    val current = StringBuilder()
    var count = 0
    for (line in lines) {
        if (count > 0 && (count >= TEXT_BLOCK_LINES || current.length + line.length > TEXT_BLOCK_CHARS)) {
            blocks.add(current.toString())
            current.setLength(0)
            count = 0
        }
        if (count > 0) current.append('\n')
        current.append(line)
        count++
    }
    if (count > 0) blocks.add(current.toString())
    return blocks
}

@Composable
private fun DocBody(state: ViewerState.Doc) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        SelectionContainer(Modifier.widthIn(max = 720.dp).fillMaxHeight()) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.doc.blocks) { block -> DocBlockView(block) }
                if (state.doc.truncated) {
                    item { Text(stringResource(R.string.doc_truncated), style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }
    }
}

@Composable
private fun DocBlockView(block: DocBlock) {
    when (block) {
        is DocBlock.Para -> DocParagraph(block)
        is DocBlock.Table -> DocTable(block)
    }
}

@Composable
private fun DocParagraph(para: DocBlock.Para) {
    val text = remember(para) {
        buildAnnotatedString {
            if (para.listItem) append("\u2022 ")
            para.runs.forEach { run -> appendRun(run, para.heading > 0) }
        }
    }
    Text(text, style = headingStyle(para.heading))
}

// Headings are bold as a whole; in body text only the runs marked bold or italic are.
private fun AnnotatedString.Builder.appendRun(run: DocRun, heading: Boolean) {
    val style = SpanStyle(
        fontWeight = if (run.bold || heading) FontWeight.Bold else null,
        fontStyle = if (run.italic) FontStyle.Italic else null,
    )
    withStyle(style) { append(run.text) }
}

@Composable
private fun headingStyle(level: Int): TextStyle = when (level) {
    0 -> MaterialTheme.typography.bodyLarge
    1 -> MaterialTheme.typography.headlineMedium
    2 -> MaterialTheme.typography.headlineSmall
    3 -> MaterialTheme.typography.titleLarge
    else -> MaterialTheme.typography.titleMedium
}

@Composable
private fun DocTable(table: DocBlock.Table) {
    val line = MaterialTheme.colorScheme.outlineVariant
    Column(Modifier.fillMaxWidth()) {
        table.rows.forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { cell ->
                    Text(
                        text = cell,
                        modifier = Modifier.weight(1f).border(1.dp, line).padding(6.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

private val PDF_ZOOMS = listOf(1f, 1.5f, 2f)
private const val MAX_PDF_WIDTH_PX = 2400

@Composable
private fun PdfBody(state: ViewerState.Pdf) {
    var zoomStep by remember { mutableIntStateOf(0) }
    val listState = rememberLazyListState()
    val current by remember { derivedStateOf { listState.firstVisibleItemIndex + 1 } }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val pageWidth = maxWidth * PDF_ZOOMS[zoomStep]
        val widthPx = with(LocalDensity.current) { pageWidth.roundToPx() }.coerceAtMost(MAX_PDF_WIDTH_PX)
        PdfPageList(state.pages, listState, pageWidth, widthPx)
        PdfControls(
            current = current,
            total = state.pages.pageCount,
            canZoomIn = zoomStep < PDF_ZOOMS.lastIndex,
            canZoomOut = zoomStep > 0,
            onZoomIn = { zoomStep += 1 },
            onZoomOut = { zoomStep -= 1 },
            modifier = Modifier.align(Alignment.BottomEnd),
        )
    }
}

@Composable
private fun PdfPageList(pages: PdfPages, listState: LazyListState, pageWidth: Dp, widthPx: Int) {
    Box(Modifier.fillMaxSize().horizontalScroll(rememberScrollState())) {
        LazyColumn(
            state = listState,
            modifier = Modifier.width(pageWidth).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(pages.pageCount) { index -> PdfPage(pages, index, widthPx) }
        }
    }
}

@Composable
private fun PdfPage(pages: PdfPages, index: Int, widthPx: Int) {
    val bitmap by produceState<Bitmap?>(initialValue = null, pages, index, widthPx) {
        value = pages.render(index, widthPx)
    }
    val ratio = bitmap?.let { it.width.toFloat() / it.height } ?: pages.firstPageRatio
    Box(Modifier.fillMaxWidth().aspectRatio(ratio)) {
        bitmap?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = stringResource(R.string.pdf_page, index + 1),
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun PdfControls(
    current: Int,
    total: Int,
    canZoomIn: Boolean,
    canZoomOut: Boolean,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.padding(12.dp),
        shape = PortoShapes.pill,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        border = BorderStroke(PortoBorder.hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(stringResource(R.string.pdf_page_of, current, total), style = MaterialTheme.typography.labelLarge)
            PortoTextButton(onClick = onZoomOut, enabled = canZoomOut) { Text(stringResource(R.string.pdf_zoom_out)) }
            PortoTextButton(onClick = onZoomIn, enabled = canZoomIn) { Text(stringResource(R.string.pdf_zoom_in)) }
        }
    }
}

@Composable
private fun ExternalBody(state: ViewerState.External) {
    val context = LocalContext.current
    var failed by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = stringResource(R.string.err_unsupported), style = MaterialTheme.typography.headlineSmall)
        PortoButton(onClick = { failed = !openExternally(context, state) }) {
            Text(stringResource(R.string.open_in_other))
        }
        if (failed) {
            Text(text = stringResource(R.string.err_generic), color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun MessageBody(text: String) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    ) {
        Text(text = text, style = MaterialTheme.typography.headlineSmall)
    }
}

// Hands the file to another app, excluding Porto itself from the chooser.
private fun openExternally(context: Context, state: ViewerState.External): Boolean {
    val view = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(state.uri, state.mime ?: "*/*")
        clipData = ClipData.newRawUri("", state.uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(view, null).apply {
        putExtra(Intent.EXTRA_EXCLUDE_COMPONENTS, arrayOf(ComponentName(context, MainActivity::class.java)))
    }
    return try {
        context.startActivity(chooser)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}
