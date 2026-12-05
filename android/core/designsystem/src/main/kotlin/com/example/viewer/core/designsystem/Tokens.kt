package com.example.viewer.core.designsystem

import android.provider.Settings
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

// Design tokens. Radii follow the Material 3 shape scale (4, 8, 12, 16, 20, 28 dp, full):
// pills signal the primary controls, a 16 dp smooth corner marks a grouped container,
// 0 dp is for dense grids and for rows that sit edge to edge inside a container.
object PortoShapes {
    val pill: Shape = RoundedCornerShape(percent = 50)
    val card: Shape = SmoothCornerShape(16.dp)
}

// Crisp 1 dp lines instead of shadows.
object PortoBorder {
    val hairline: Dp = 1.dp
}

private const val FAST_MS = 120 // controls answer within 100-200 ms, never above 300 ms
private const val PRESS_SCALE = 0.97f
private const val HOVER_SCALE = 1.02f
private val FOCUS_RING_WIDTH = 2.dp

// Corner that eases into the straight edge (a "squircle" approximation, not a true superellipse).
// The curve starts EXTENT times the radius away from the corner and uses one cubic per corner.
private const val CORNER_EXTENT = 1.6f
private const val CORNER_TANGENT = 0.83f

internal class SmoothCornerShape(private val radius: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width
        val h = size.height
        val start = minOf(with(density) { radius.toPx() } * CORNER_EXTENT, minOf(w, h) / 2f)
        val c = start * (1f - CORNER_TANGENT)
        val path = Path().apply {
            moveTo(start, 0f)
            lineTo(w - start, 0f)
            cubicTo(w - c, 0f, w, c, w, start)
            lineTo(w, h - start)
            cubicTo(w, h - c, w - c, h, w - start, h)
            lineTo(start, h)
            cubicTo(c, h, 0f, h - c, 0f, h - start)
            lineTo(0f, start)
            cubicTo(0f, c, c, 0f, start, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}

// Press and hover feedback. It is built from transform only (no layout change), never hides an action behind
// hover (every control works with a tap), shows a ring while the control has keyboard focus, and stays still
// when the user turned system animations off (the counterpart of prefers-reduced-motion).
private class Feedback(
    val source: MutableInteractionSource,
    val scale: State<Float>,
    val focused: Boolean,
    val ring: Color,
)

@Composable
private fun rememberFeedback(): Feedback {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    val resolver = LocalContext.current.contentResolver
    val reduced = remember(resolver) {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    val target = when {
        reduced -> 1f
        pressed -> PRESS_SCALE
        hovered -> HOVER_SCALE
        else -> 1f
    }
    val scale = animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = FAST_MS, easing = LinearOutSlowInEasing),
        label = "porto-feedback",
    )
    return Feedback(source, scale, focused, MaterialTheme.colorScheme.primary)
}

private fun Modifier.tactile(feedback: Feedback): Modifier =
    graphicsLayer {
        scaleX = feedback.scale.value
        scaleY = feedback.scale.value
    }.then(
        if (feedback.focused) Modifier.border(FOCUS_RING_WIDTH, feedback.ring, PortoShapes.pill) else Modifier,
    )

@Composable
fun PortoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val feedback = rememberFeedback()
    Button(
        onClick = onClick,
        modifier = modifier.tactile(feedback),
        enabled = enabled,
        shape = PortoShapes.pill,
        elevation = null,
        interactionSource = feedback.source,
        content = content,
    )
}

@Composable
fun PortoOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val feedback = rememberFeedback()
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.tactile(feedback),
        enabled = enabled,
        shape = PortoShapes.pill,
        interactionSource = feedback.source,
        content = content,
    )
}

@Composable
fun PortoTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val feedback = rememberFeedback()
    TextButton(
        onClick = onClick,
        modifier = modifier.tactile(feedback),
        enabled = enabled,
        shape = PortoShapes.pill,
        interactionSource = feedback.source,
        content = content,
    )
}

// Round icon button with the same press, hover and focus feedback as the pill buttons.
@Composable
fun PortoIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val feedback = rememberFeedback()
    IconButton(
        onClick = onClick,
        modifier = modifier.tactile(feedback),
        interactionSource = feedback.source,
        content = content,
    )
}
