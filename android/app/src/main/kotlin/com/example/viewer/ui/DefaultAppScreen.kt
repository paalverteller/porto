package com.example.viewer.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.viewer.R
import com.example.viewer.core.designsystem.PortoBorder
import com.example.viewer.core.designsystem.PortoButton
import com.example.viewer.core.designsystem.PortoOutlinedButton
import com.example.viewer.core.designsystem.PortoShapes
import com.example.viewer.core.designsystem.PortoTextButton

private sealed interface DefaultStep {
    data object Choose : DefaultStep

    data class Result(val kind: DefaultKind, val uri: Uri, val status: DefaultStatus) : DefaultStep
}

private fun startSafely(context: Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (expected: ActivityNotFoundException) {
        // No app can handle it: the screen simply stays where it is.
    }
}

/**
 * Guided "make Porto the default" page: pick a type, pick any file of that type, then either Porto is already the
 * default, Android's own "open with ... Always" window is started, or the app that currently holds the default is shown
 * with a shortcut to its settings. Nothing here changes a setting by itself.
 */
@Composable
fun DefaultAppScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var step by remember { mutableStateOf<DefaultStep>(DefaultStep.Choose) }
    var pending by remember { mutableStateOf(DefaultKind.Pdf) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) step = DefaultStep.Result(pending, uri, DefaultApps.status(context, pending, uri))
    }
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            DefaultHeader(onBack)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                when (val current = step) {
                    DefaultStep.Choose -> ChooseKind { kind ->
                        pending = kind
                        picker.launch(kind.pickerTypes)
                    }
                    is DefaultStep.Result -> ResultCard(
                        result = current,
                        onProceed = { startSafely(context, DefaultApps.viewIntent(current.uri, current.kind)) },
                        onSettings = { packageName -> startSafely(context, DefaultApps.settingsIntent(packageName)) },
                        onRecheck = { step = current.copy(status = DefaultApps.status(context, current.kind, current.uri)) },
                        onAnother = { step = DefaultStep.Choose },
                    )
                }
            }
        }
    }
}

@Composable
private fun DefaultHeader(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PortoTextButton(onClick = onBack) { Text(stringResource(R.string.default_back)) }
        Text(
            text = stringResource(R.string.default_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

@Composable
private fun ChooseKind(onPick: (DefaultKind) -> Unit) {
    Text(
        text = stringResource(R.string.default_choose_title),
        style = MaterialTheme.typography.headlineSmall,
    )
    Text(
        text = stringResource(R.string.default_intro),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    val line = MaterialTheme.colorScheme.outlineVariant
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = PortoShapes.card,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(PortoBorder.hairline, line),
    ) {
        Column(Modifier.fillMaxWidth()) {
            DefaultKind.entries.forEachIndexed { index, kind ->
                if (index > 0) HorizontalDivider(color = line)
                Text(
                    text = stringResource(kind.label),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPick(kind) }
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun ResultCard(
    result: DefaultStep.Result,
    onProceed: () -> Unit,
    onSettings: (String) -> Unit,
    onRecheck: () -> Unit,
    onAnother: () -> Unit,
) {
    val status = result.status
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = PortoShapes.card,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(PortoBorder.hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(result.kind.label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(text = stringResource(titleOf(status)), style = MaterialTheme.typography.headlineSmall)
            Text(
                text = bodyOf(status),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ResultActions(status, onProceed, onSettings, onRecheck)
        }
    }
    PortoTextButton(onClick = onAnother) { Text(stringResource(R.string.default_another)) }
}

@Composable
private fun ResultActions(
    status: DefaultStatus,
    onProceed: () -> Unit,
    onSettings: (String) -> Unit,
    onRecheck: () -> Unit,
) {
    val wide = Modifier.fillMaxWidth().heightIn(min = 48.dp)
    when (status) {
        DefaultStatus.Ours -> Unit
        DefaultStatus.NotSet -> {
            PortoButton(onClick = onProceed, modifier = wide) { Text(stringResource(R.string.default_continue)) }
            PortoOutlinedButton(onClick = onRecheck, modifier = wide) { Text(stringResource(R.string.default_recheck)) }
        }
        is DefaultStatus.Other -> {
            PortoButton(onClick = { onSettings(status.packageName) }, modifier = wide) {
                Text(stringResource(R.string.default_settings))
            }
            PortoOutlinedButton(onClick = onRecheck, modifier = wide) { Text(stringResource(R.string.default_recheck)) }
        }
    }
}

private fun titleOf(status: DefaultStatus): Int = when (status) {
    DefaultStatus.Ours -> R.string.default_result_ours_title
    DefaultStatus.NotSet -> R.string.default_result_notset_title
    is DefaultStatus.Other -> R.string.default_result_other_title
}

@Composable
private fun bodyOf(status: DefaultStatus): String = when (status) {
    DefaultStatus.Ours -> stringResource(R.string.default_status_ours)
    DefaultStatus.NotSet -> stringResource(R.string.default_status_notset)
    is DefaultStatus.Other -> stringResource(R.string.default_status_other, status.label)
}
