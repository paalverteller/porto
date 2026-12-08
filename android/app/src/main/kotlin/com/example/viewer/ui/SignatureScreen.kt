package com.example.viewer.ui

import android.graphics.PointF
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.viewer.R
import com.example.viewer.core.designsystem.PortoBorder
import com.example.viewer.core.designsystem.PortoButton
import com.example.viewer.core.designsystem.PortoOutlinedButton
import com.example.viewer.core.designsystem.PortoShapes
import com.example.viewer.core.designsystem.PortoTextButton
import com.example.viewer.core.model.Palette

private const val INK_WIDTH_PX = 6f

// Page where the reader draws the signature with a finger. The drawing area is always white with dark ink, in both
// themes, because that is how the signature will look on a PDF page.
@Composable
fun SignatureScreen(
    hasSaved: Boolean,
    onSave: (List<List<PointF>>) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var strokes by remember { mutableStateOf(listOf<List<Offset>>()) }
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            SignatureHeader(onBack)
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.signature_hint),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Pad(strokes, { strokes = it }, Modifier.weight(1f))
                SignatureActions(strokes.isNotEmpty(), hasSaved, { strokes = emptyList() }, {
                    onSave(strokes.map { stroke -> stroke.map { PointF(it.x, it.y) } })
                    onBack()
                }, {
                    onDelete()
                    onBack()
                })
            }
        }
    }
}

@Composable
private fun SignatureHeader(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PortoTextButton(onClick = onBack) { Text(stringResource(R.string.viewer_back)) }
        Text(
            text = stringResource(R.string.signature_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

@Composable
private fun Pad(strokes: List<List<Offset>>, onChange: (List<List<Offset>>) -> Unit, modifier: Modifier = Modifier) {
    val ink = Color(Palette.signatureInk)
    val hint = Color(Palette.Light.outline)
    val latest by rememberUpdatedState(strokes)
    Surface(
        modifier = modifier.fillMaxWidth().heightIn(min = 200.dp),
        shape = PortoShapes.card,
        color = Color(Palette.Light.background),
        border = BorderStroke(PortoBorder.hairline, MaterialTheme.colorScheme.outline),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (strokes.isEmpty()) {
                Text(
                    text = stringResource(R.string.signature_placeholder),
                    style = MaterialTheme.typography.headlineSmall,
                    color = hint,
                )
            }
            Canvas(
                Modifier.fillMaxSize().pointerInput(Unit) {
                    // The stroke being drawn is kept here, not read back from `latest`: the first drag event
                    // arrives before the screen has been redrawn with the new stroke, so `latest` was still empty
                    // and `latest.last()` threw "List is empty" (crash report, patch 34).
                    var live = emptyList<List<Offset>>()
                    detectDragGestures(
                        onDragStart = { start ->
                            live = latest + listOf(listOf(start))
                            onChange(live)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            live = extendLastStroke(live, change.position)
                            onChange(live)
                        },
                    )
                },
            ) {
                strokes.forEach { stroke ->
                    val path = Path()
                    stroke.forEachIndexed { index, point -> if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y) }
                    drawPath(path, ink, style = Stroke(INK_WIDTH_PX, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
    }
}

// Adds [point] to the stroke in progress; starts one when there is none, so a stray event can never crash the pad.
private fun extendLastStroke(strokes: List<List<Offset>>, point: Offset): List<List<Offset>> =
    if (strokes.isEmpty()) listOf(listOf(point)) else strokes.dropLast(1) + listOf(strokes.last() + point)

@Composable
private fun SignatureActions(
    canSave: Boolean,
    hasSaved: Boolean,
    onClear: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        PortoOutlinedButton(
            onClick = onClear,
            enabled = canSave,
            modifier = Modifier.weight(1f).heightIn(min = 52.dp),
        ) { Text(stringResource(R.string.signature_clear)) }
        PortoButton(
            onClick = onSave,
            enabled = canSave,
            modifier = Modifier.weight(1f).heightIn(min = 52.dp),
        ) { Text(stringResource(R.string.signature_save)) }
    }
    if (hasSaved) {
        PortoTextButton(onClick = onDelete) { Text(stringResource(R.string.signature_delete)) }
    }
}
