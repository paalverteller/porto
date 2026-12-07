package com.example.viewer.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

private val DOT_SIZE = 20.dp
private val ICON_SIZE = 18.dp
private val ICON_STROKE = 2.dp
private val MENU_MIN_WIDTH = 220.dp

/**
 * Dropdown in the Porto style: a pill button that shows the current choice and opens a card-shaped menu.
 * The choice is made with one tap; there is no dialog.
 */
@Composable
fun <T> PortoSelect(
    choices: List<PortoChoice<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf(false) }
    val current = choices.firstOrNull { it.value == selected } ?: choices.first()
    val currentSwatch = current.swatch
    Box(modifier) {
        PortoOutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth()) {
            if (currentSwatch != null) {
                SwatchDot(currentSwatch)
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = current.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Chevron()
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            modifier = Modifier.widthIn(min = MENU_MIN_WIDTH),
            shape = PortoShapes.card,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(PortoBorder.hairline, MaterialTheme.colorScheme.outlineVariant),
        ) {
            choices.forEach { choice ->
                val swatch = choice.swatch
                DropdownMenuItem(
                    text = { Text(choice.label) },
                    leadingIcon = if (swatch != null) {
                        { SwatchDot(swatch) }
                    } else {
                        null
                    },
                    trailingIcon = if (choice.value == selected) {
                        { CheckMark() }
                    } else {
                        null
                    },
                    onClick = {
                        open = false
                        onSelect(choice.value)
                    },
                )
            }
        }
    }
}

@Composable
private fun SwatchDot(argb: Int) {
    Box(
        Modifier
            .size(DOT_SIZE)
            .clip(CircleShape)
            .background(Color(argb))
            .border(PortoBorder.hairline, MaterialTheme.colorScheme.outline, CircleShape),
    )
}

// Drawn with two strokes, so the design system needs no icon library and no resource.
@Composable
private fun Chevron() {
    val color = LocalContentColor.current
    Canvas(Modifier.size(ICON_SIZE)) {
        val stroke = ICON_STROKE.toPx()
        val w = size.width
        val h = size.height
        drawLine(color, Offset(w * 0.2f, h * 0.35f), Offset(w * 0.5f, h * 0.65f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.5f, h * 0.65f), Offset(w * 0.8f, h * 0.35f), stroke, StrokeCap.Round)
    }
}

@Composable
private fun CheckMark() {
    val color = LocalContentColor.current
    Canvas(Modifier.size(ICON_SIZE)) {
        val stroke = ICON_STROKE.toPx()
        val w = size.width
        val h = size.height
        drawLine(color, Offset(w * 0.2f, h * 0.55f), Offset(w * 0.42f, h * 0.75f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.42f, h * 0.75f), Offset(w * 0.8f, h * 0.3f), stroke, StrokeCap.Round)
    }
}
