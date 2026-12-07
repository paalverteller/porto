package com.example.viewer.ui

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.viewer.R
import com.example.viewer.core.designsystem.PortoBorder
import com.example.viewer.core.designsystem.PortoChoice
import com.example.viewer.core.designsystem.PortoOutlinedButton
import com.example.viewer.core.designsystem.PortoSelect
import com.example.viewer.core.designsystem.PortoShapes
import com.example.viewer.core.designsystem.PortoTextButton
import com.example.viewer.core.model.Backdrop
import com.example.viewer.core.model.Palette
import com.example.viewer.core.model.ThemeMode

// Settings page: one card per topic, every control from the design system. The column keeps a readable width.
@Composable
fun SettingsScreen(
    settings: AppSettings,
    cleanState: CleanState,
    signature: Bitmap?,
    onThemeMode: (ThemeMode) -> Unit,
    onBackdrop: (Backdrop) -> Unit,
    onDefault: () -> Unit,
    onSignature: () -> Unit,
    onClean: () -> Unit,
    onLeave: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The result of the last cleaning is not kept when the page is left.
    DisposableEffect(Unit) { onDispose(onLeave) }
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            SettingsHeader(onBack)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                SettingsSection(stringResource(R.string.settings_appearance)) {
                    ThemeRow(settings.themeMode, onThemeMode)
                    BackdropRow(settings.backdrop, onBackdrop)
                }
                SettingsSection(stringResource(R.string.settings_default_title)) {
                    Text(
                        text = stringResource(R.string.settings_default_body),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    PortoOutlinedButton(onClick = onDefault, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text(stringResource(R.string.default_button))
                    }
                }
                SettingsSection(stringResource(R.string.settings_signature_title)) {
                    SignatureRow(signature, onSignature)
                }
                SettingsSection(stringResource(R.string.clean_title)) {
                    CleanSection(cleanState, onClean)
                }
            }
        }
    }
}

@Composable
private fun SettingsHeader(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PortoTextButton(onClick = onBack) { Text(stringResource(R.string.viewer_back)) }
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = PortoShapes.card,
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(PortoBorder.hairline, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content,
            )
        }
    }
}

@Composable
private fun ThemeRow(mode: ThemeMode, onChange: (ThemeMode) -> Unit) {
    val choices = ThemeMode.entries.map { PortoChoice(it, stringResource(it.nameRes())) }
    Text(stringResource(R.string.settings_theme), style = MaterialTheme.typography.bodyLarge)
    PortoSelect(choices = choices, selected = mode, onSelect = onChange)
}

@Composable
private fun BackdropRow(backdrop: Backdrop, onChange: (Backdrop) -> Unit) {
    val choices = Backdrop.entries.map { PortoChoice(it, stringResource(it.nameRes()), it.colors.background) }
    Text(stringResource(R.string.settings_scheme), style = MaterialTheme.typography.bodyLarge)
    PortoSelect(choices = choices, selected = backdrop, onSelect = onChange)
    Text(
        text = stringResource(R.string.settings_scheme_hint, stringResource(R.string.scheme_midnight_indigo)),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

//SIG-BEGIN
// The saved signature on a white card (the ink is dark, so it must not sit on the dark theme), and the button to draw it.
@Composable
private fun SignatureRow(signature: Bitmap?, onSignature: () -> Unit) {
    if (signature != null) {
        val picture = remember(signature) { signature.asImageBitmap() }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = PortoShapes.card,
            color = Color(Palette.Light.background),
            border = BorderStroke(PortoBorder.hairline, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Image(
                bitmap = picture,
                contentDescription = stringResource(R.string.signature_preview),
                modifier = Modifier.fillMaxWidth().height(96.dp).padding(12.dp),
            )
        }
    }
    Text(
        text = stringResource(if (signature != null) R.string.settings_signature_have else R.string.settings_signature_none),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    PortoOutlinedButton(onClick = onSignature, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text(stringResource(if (signature != null) R.string.signature_edit else R.string.signature_draw))
    }
}
//SIG-END

private fun ThemeMode.nameRes(): Int = when (this) {
    ThemeMode.System -> R.string.settings_theme_system
    ThemeMode.Light -> R.string.settings_theme_light
    ThemeMode.Dark -> R.string.settings_theme_dark
}

private fun Backdrop.nameRes(): Int = when (this) {
    Backdrop.WhiteSail -> R.string.scheme_white_sail
    Backdrop.QuietHarbor -> R.string.scheme_quiet_harbor
    Backdrop.DocksideSunset -> R.string.scheme_dockside_sunset
    Backdrop.PortoRooftops -> R.string.scheme_porto_rooftops
}
