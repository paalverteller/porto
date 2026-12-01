package com.example.viewer.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.viewer.R

private sealed interface DefaultStep {
    data object Choose : DefaultStep

    data class Result(val kind: DefaultKind, val uri: Uri, val status: DefaultStatus) : DefaultStep
}

private fun startSafely(context: Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (expected: ActivityNotFoundException) {
        // No app can handle it: the dialog simply stays where it is.
    }
}

/**
 * Guided "make Porto the default" flow: pick a type, pick any file of that type, then either Porto is already the
 * default, Android's own "open with ... Always" window is started, or the app that currently holds the default is shown
 * with a shortcut to its settings. Nothing here changes a setting by itself.
 */
@Composable
fun DefaultAppDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var step by remember { mutableStateOf<DefaultStep>(DefaultStep.Choose) }
    var pending by remember { mutableStateOf(DefaultKind.Pdf) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) step = DefaultStep.Result(pending, uri, DefaultApps.status(context, pending, uri))
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.default_title)) },
        text = {
            DefaultContent(
                step = step,
                onPick = { kind ->
                    pending = kind
                    picker.launch(kind.pickerTypes)
                },
                onBack = { step = DefaultStep.Choose },
                onProceed = { result ->
                    startSafely(context, DefaultApps.viewIntent(result.uri, result.kind))
                    onDismiss()
                },
                onSettings = { packageName -> startSafely(context, DefaultApps.settingsIntent(packageName)) },
                onRecheck = { result ->
                    step = result.copy(status = DefaultApps.status(context, result.kind, result.uri))
                },
            )
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.default_close)) } },
    )
}

@Composable
private fun DefaultContent(
    step: DefaultStep,
    onPick: (DefaultKind) -> Unit,
    onBack: () -> Unit,
    onProceed: (DefaultStep.Result) -> Unit,
    onSettings: (String) -> Unit,
    onRecheck: (DefaultStep.Result) -> Unit,
) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        when (step) {
            DefaultStep.Choose -> ChooseKind(onPick)
            is DefaultStep.Result -> ResultStep(step, onBack, onProceed, onSettings, onRecheck)
        }
    }
}

@Composable
private fun ChooseKind(onPick: (DefaultKind) -> Unit) {
    Text(stringResource(R.string.default_intro), style = MaterialTheme.typography.bodyMedium)
    DefaultKind.entries.forEach { kind ->
        OutlinedButton(onClick = { onPick(kind) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(kind.label))
        }
    }
}

@Composable
private fun ResultStep(
    result: DefaultStep.Result,
    onBack: () -> Unit,
    onProceed: (DefaultStep.Result) -> Unit,
    onSettings: (String) -> Unit,
    onRecheck: (DefaultStep.Result) -> Unit,
) {
    when (val status = result.status) {
        DefaultStatus.Ours -> Text(stringResource(R.string.default_status_ours), style = MaterialTheme.typography.bodyMedium)
        DefaultStatus.NotSet -> {
            Text(stringResource(R.string.default_status_notset), style = MaterialTheme.typography.bodyMedium)
            Button(onClick = { onProceed(result) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.default_continue))
            }
        }
        is DefaultStatus.Other -> {
            Text(
                text = stringResource(R.string.default_status_other, status.label),
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(onClick = { onSettings(status.packageName) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.default_settings))
            }
            OutlinedButton(onClick = { onRecheck(result) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.default_recheck))
            }
        }
    }
    TextButton(onClick = onBack) { Text(stringResource(R.string.default_back)) }
}
