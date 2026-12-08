package com.example.viewer.ui

import android.text.format.DateUtils
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.viewer.R
import com.example.viewer.core.designsystem.PortoBorder
import com.example.viewer.core.designsystem.PortoButton
import com.example.viewer.core.designsystem.PortoOutlinedButton
import com.example.viewer.core.designsystem.PortoShapes
import com.example.viewer.core.designsystem.PortoTextButton

// The text and the list of recent files scroll above a button that stays at the bottom.
// The column keeps a readable width on wide screens.
@Composable
fun PortoHome(
    onOpen: () -> Unit,
    history: List<HistoryEntry>,
    onOpenEntry: (HistoryEntry) -> Unit,
    onClearHistory: () -> Unit,
    onSettings: () -> Unit,
    onMyFiles: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 640.dp)
                .fillMaxWidth(),
        ) {
            HomeIntro(history, onOpenEntry, onClearHistory, Modifier.weight(1f))
            PortoOutlinedButton(
                onClick = onSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .heightIn(min = 52.dp),
            ) {
                Text(stringResource(R.string.settings_title))
            }
            PortoOutlinedButton(
                onClick = onMyFiles,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 12.dp, end = 24.dp)
                    .heightIn(min = 52.dp),
            ) {
                Text(stringResource(R.string.home_my_files))
            }
            PortoButton(
                onClick = onOpen,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .heightIn(min = 52.dp),
            ) {
                Text(stringResource(R.string.home_open_file))
            }
        }
    }
}

@Composable
private fun HomeIntro(
    history: List<HistoryEntry>,
    onOpenEntry: (HistoryEntry) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.home_greeting),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary,
        )
        if (history.isEmpty()) {
            EmptyHome()
        } else {
            HistoryList(history, onOpenEntry, onClearHistory)
        }
    }
}

@Composable
private fun EmptyHome() {
    Text(
        text = stringResource(R.string.home_empty_title),
        style = MaterialTheme.typography.headlineSmall,
    )
    Text(
        text = stringResource(R.string.home_empty_formats),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun HistoryList(
    entries: List<HistoryEntry>,
    onOpenEntry: (HistoryEntry) -> Unit,
    onClear: () -> Unit,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.home_recent),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        PortoTextButton(onClick = onClear) { Text(stringResource(R.string.history_clear)) }
    }
    val line = MaterialTheme.colorScheme.outlineVariant
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = PortoShapes.card,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(PortoBorder.hairline, line),
    ) {
        Column(Modifier.fillMaxWidth()) {
            entries.forEachIndexed { index, entry ->
                if (index > 0) HorizontalDivider(color = line)
                HistoryRow(entry, onOpenEntry)
            }
        }
    }
}

@Composable
private fun HistoryRow(entry: HistoryEntry, onOpen: (HistoryEntry) -> Unit) {
    val whenOpened = remember(entry.openedAt) { relativeTime(entry.openedAt) }
    Column(
        Modifier
            .fillMaxWidth()
            .clickable { onOpen(entry) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = entry.name,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = whenOpened,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun relativeTime(at: Long): String =
    DateUtils.getRelativeTimeSpanString(at, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString()
