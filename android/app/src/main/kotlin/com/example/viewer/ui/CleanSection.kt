package com.example.viewer.ui

import android.text.format.Formatter
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.viewer.R
import com.example.viewer.core.designsystem.PortoOutlinedButton
import com.example.viewer.core.designsystem.PortoShapes

private const val BARS = 5
private const val WAVE_MS = 520
private const val WAVE_STEP_MS = 110
private const val COUNT_UP_MS = 800
private const val BAR_MIN_ALPHA = 0.2f

// The body of the "Storage" card: a short text and the Clean button. While it runs, a row of bars pulses in a wave;
// when it is done, the number of freed bytes counts up from zero. System animation settings are respected by Compose.
@Composable
fun CleanSection(state: CleanState, onClean: () -> Unit) {
    Text(
        text = stringResource(R.string.clean_body),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    AnimatedContent(targetState = state, label = "clean") { current ->
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (current) {
                CleanState.Idle -> CleanButton(R.string.clean_button, onClean)
                CleanState.Cleaning -> Sweeping()
                is CleanState.Done -> {
                    FreedResult(current.freedBytes)
                    CleanButton(R.string.clean_again, onClean)
                }
            }
        }
    }
}

@Composable
private fun CleanButton(label: Int, onClick: () -> Unit) {
    PortoOutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text(stringResource(label))
    }
}

@Composable
private fun Sweeping() {
    val transition = rememberInfiniteTransition(label = "sweep")
    val color = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(BARS) { index ->
            val level by transition.animateFloat(
                initialValue = BAR_MIN_ALPHA,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(WAVE_MS),
                    repeatMode = RepeatMode.Reverse,
                    initialStartOffset = StartOffset(index * WAVE_STEP_MS),
                ),
                label = "bar",
            )
            Box(
                Modifier
                    .weight(1f)
                    .height(10.dp)
                    .alpha(level)
                    .clip(PortoShapes.pill)
                    .background(color),
            )
        }
    }
    Text(
        text = stringResource(R.string.clean_running),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun FreedResult(freedBytes: Long) {
    val context = LocalContext.current
    val shown = remember { Animatable(0f) }
    LaunchedEffect(freedBytes) { shown.animateTo(freedBytes.toFloat(), tween(COUNT_UP_MS)) }
    if (freedBytes <= 0L) {
        Text(stringResource(R.string.clean_nothing), style = MaterialTheme.typography.headlineSmall)
        return
    }
    Text(stringResource(R.string.clean_done), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(
        text = Formatter.formatShortFileSize(context, shown.value.toLong()),
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.primary,
    )
}
