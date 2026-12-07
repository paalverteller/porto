package com.example.viewer.ui

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.viewer.R
import com.example.viewer.core.designsystem.PortoBorder
import com.example.viewer.core.designsystem.PortoButton
import com.example.viewer.core.designsystem.PortoIconButton
import com.example.viewer.core.designsystem.PortoShapes
import com.example.viewer.core.designsystem.PortoTextButton
import kotlin.math.abs
import kotlin.math.roundToInt

/** The steps of signing a PDF: nothing, no signature yet, moving it into place, asking whether to save. */
sealed interface SignStep {
    data object None : SignStep

    data object NoSignature : SignStep

    data object Placing : SignStep

    data class Confirm(val placement: SignaturePlacement) : SignStep
}

/** What the viewer needs from the outside to sign: the picture, the saving state and the two actions. */
class SignUi(
    val signature: Bitmap?,
    val saving: Boolean,
    val onSave: (SignaturePlacement) -> Unit,
    val onCreate: () -> Unit,
)

private const val START_WIDTH = 0.4f
private const val MIN_WIDTH = 0.1f
private const val MAX_WIDTH = 0.9f
private const val GHOST_ALPHA = 0.6f

// Drawn over the page list of the PDF viewer. The page list keeps scrolling under it; only the signature and the cards
// take touches.
@Composable
fun PdfSignLayer(
    step: SignStep,
    onStep: (SignStep) -> Unit,
    sign: SignUi,
    listState: LazyListState,
    viewportW: Float,
    viewportH: Float,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize()) {
        val signature = sign.signature
        when (step) {
            SignStep.None -> Unit
            SignStep.NoSignature -> NoSignatureCard(sign.onCreate, { onStep(SignStep.None) }, Modifier.align(Alignment.BottomCenter))
            SignStep.Placing -> if (signature != null) {
                PlaceOverlay(signature, listState, viewportW, viewportH, onStep)
            }
            is SignStep.Confirm -> ConfirmCard(
                onYes = {
                    sign.onSave(step.placement)
                    onStep(SignStep.None)
                },
                onNo = { onStep(SignStep.None) },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
        if (sign.saving) SavingCover(Modifier.align(Alignment.Center))
    }
}

@Composable
private fun PlaceOverlay(
    signature: Bitmap,
    listState: LazyListState,
    viewportW: Float,
    viewportH: Float,
    onStep: (SignStep) -> Unit,
) {
    val picture = remember(signature) { signature.asImageBitmap() }
    val aspect = signature.height.toFloat() / signature.width
    var widthPx by remember { mutableFloatStateOf(viewportW * START_WIDTH) }
    var center by remember { mutableStateOf(Offset(viewportW / 2f, viewportH / 2f)) }
    val heightPx = widthPx * aspect
    val density = LocalDensity.current
    Box(Modifier.fillMaxSize()) {
        Image(
            bitmap = picture,
            contentDescription = stringResource(R.string.sign_ghost),
            alpha = GHOST_ALPHA,
            modifier = Modifier
                .offset { IntOffset((center.x - widthPx / 2f).roundToInt(), (center.y - heightPx / 2f).roundToInt()) }
                .size(with(density) { widthPx.toDp() }, with(density) { heightPx.toDp() })
                .border(BorderStroke(PortoBorder.hairline, MaterialTheme.colorScheme.primary), PortoShapes.card)
                .pointerInput(viewportW, viewportH) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        center = Offset((center.x + pan.x).coerceIn(0f, viewportW), (center.y + pan.y).coerceIn(0f, viewportH))
                        widthPx = (widthPx * zoom).coerceIn(viewportW * MIN_WIDTH, viewportW * MAX_WIDTH)
                    }
                },
        )
        PlaceBar(
            onCancel = { onStep(SignStep.None) },
            onDone = {
                val placement = placementOf(listState.layoutInfo.visibleItemsInfo, center, widthPx, heightPx, viewportW)
                if (placement != null) onStep(SignStep.Confirm(placement))
            },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun PlaceBar(onCancel: () -> Unit, onDone: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.padding(16.dp),
        shape = PortoShapes.pill,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(PortoBorder.hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PortoIconButton(onClick = onCancel) {
                Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.sign_cancel))
            }
            Text(
                text = stringResource(R.string.sign_place_hint),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f, fill = false),
            )
            PortoIconButton(onClick = onDone) {
                Icon(painterResource(R.drawable.ic_check), contentDescription = stringResource(R.string.sign_confirm))
            }
        }
    }
}

// The page under the middle of the signature (or the nearest one) and the box in fractions of that page.
private fun placementOf(
    items: List<LazyListItemInfo>,
    center: Offset,
    width: Float,
    height: Float,
    viewportW: Float,
): SignaturePlacement? {
    val page = items.minByOrNull { distanceTo(it, center.y) } ?: return null
    val pageH = page.size.toFloat()
    val w = (width / viewportW).coerceAtMost(1f)
    val h = (height / pageH).coerceAtMost(1f)
    val left = ((center.x - width / 2f) / viewportW).coerceIn(0f, 1f - w)
    val top = ((center.y - height / 2f - page.offset) / pageH).coerceIn(0f, 1f - h)
    return SignaturePlacement(page.index, left, top, w, h)
}

private fun distanceTo(item: LazyListItemInfo, y: Float): Float {
    val top = item.offset.toFloat()
    val bottom = top + item.size
    return if (y in top..bottom) 0f else minOf(abs(y - top), abs(y - bottom))
}

@Composable
private fun SignCard(modifier: Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier.padding(16.dp).fillMaxWidth(),
        shape = PortoShapes.card,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(PortoBorder.hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { content() }
    }
}

@Composable
private fun ConfirmCard(onYes: () -> Unit, onNo: () -> Unit, modifier: Modifier = Modifier) {
    SignCard(modifier) {
        Text(stringResource(R.string.sign_save_title), style = MaterialTheme.typography.headlineSmall)
        Text(
            text = stringResource(R.string.sign_save_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            PortoTextButton(onClick = onNo, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                Text(stringResource(R.string.sign_no))
            }
            PortoButton(onClick = onYes, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                Text(stringResource(R.string.sign_yes))
            }
        }
    }
}

@Composable
private fun NoSignatureCard(onCreate: () -> Unit, onClose: () -> Unit, modifier: Modifier = Modifier) {
    SignCard(modifier) {
        Text(stringResource(R.string.sign_none_title), style = MaterialTheme.typography.headlineSmall)
        Text(
            text = stringResource(R.string.sign_none_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            PortoTextButton(onClick = onClose, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                Text(stringResource(R.string.sign_close))
            }
            PortoButton(onClick = onCreate, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                Text(stringResource(R.string.sign_create))
            }
        }
    }
}

@Composable
private fun SavingCover(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = PortoShapes.card,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(PortoBorder.hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularProgressIndicator()
            Text(stringResource(R.string.sign_saving), style = MaterialTheme.typography.bodyLarge)
        }
    }
}
