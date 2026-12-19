package com.example.viewer

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.IntentCompat
import android.graphics.Color
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.viewer.core.model.ThemeMode
import com.example.viewer.ui.SettingsScreen
import com.example.viewer.ui.SignEvent
import com.example.viewer.ui.SignUi
import com.example.viewer.ui.SettingsViewModel
import com.example.viewer.ui.SignatureScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viewer.core.designsystem.PortoTheme
import com.example.viewer.ui.DefaultAppScreen
import com.example.viewer.ui.PickFromPortoFolder
import com.example.viewer.ui.PortoHome
import com.example.viewer.ui.openPortoFolder
import com.example.viewer.ui.ShareEvent
import com.example.viewer.ui.ViewerScreen
import com.example.viewer.ui.ViewerState
import com.example.viewer.ui.ViewerViewModel
import com.example.viewer.ui.startShare
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: ViewerViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            readIncoming(intent)?.let { uri -> viewModel.open(uri, intent.flags) }
        }
        setContent {
            val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
            val dark = when (settings.themeMode) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }
            // The status and navigation bar icons follow the chosen theme, not only the phone's.
            DisposableEffect(dark) {
                val bars = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark }
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
                onDispose { }
            }
            PortoTheme(darkTheme = dark, backdrop = settings.backdrop) {
                PortoRoot(viewModel, settingsViewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readIncoming(intent)?.let { uri -> viewModel.open(uri, intent.flags) }
    }

private fun readIncoming(intent: Intent?): Uri? {
    if (intent == null) return null
    return try {
        when (intent.action) {
            Intent.ACTION_VIEW -> intent.data
            Intent.ACTION_SEND -> IntentCompat.getParcelableExtra(
                intent,
                Intent.EXTRA_STREAM,
                Uri::class.java,
            )
            Intent.ACTION_SEND_MULTIPLE -> IntentCompat.getParcelableArrayListExtra(
                intent,
                Intent.EXTRA_STREAM,
                Uri::class.java,
            )?.firstOrNull()
            else -> null
        }
    } catch (cancelled: kotlin.coroutines.cancellation.CancellationException) {
        throw cancelled
    } catch (expected: RuntimeException) {
        null
    }
}


}

@Composable
private fun PortoRoot(viewModel: ViewerViewModel, settingsViewModel: SettingsViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val cleanState by settingsViewModel.cleanState.collectAsStateWithLifecycle()
    val signature by settingsViewModel.signature.collectAsStateWithLifecycle()
    val signing by viewModel.signing.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(viewModel) {
        viewModel.shareEvents.collect { event ->
            val started = when (event) {
                is ShareEvent.Ready -> startShare(context, event)
                ShareEvent.Failed -> false
            }
            if (!started) Toast.makeText(context, R.string.share_failed, Toast.LENGTH_SHORT).show()
        }
    }
    LaunchedEffect(viewModel) {
        viewModel.signEvents.collect { event ->
            when (event) {
                is SignEvent.Saved -> {
                    Toast.makeText(context, R.string.sign_saved, Toast.LENGTH_LONG).show()
                    viewModel.open(event.uri)
                }
                SignEvent.Failed -> Toast.makeText(context, R.string.sign_failed, Toast.LENGTH_LONG).show()
            }
        }
    }
    var page by rememberSaveable { mutableStateOf(Page.Home) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
            viewModel.open(uri, flags)
        }
    }
    val folderPicker = rememberLauncherForActivityResult(PickFromPortoFolder()) { uri ->
        if (uri != null) viewModel.open(uri)
    }
    BackHandler(enabled = state != ViewerState.Idle) { viewModel.close() }
    BackHandler(enabled = page != Page.Home && state == ViewerState.Idle) {
        page = if (page == Page.Default || page == Page.Signature) Page.Settings else Page.Home
    }
    LaunchedEffect(state) { if (state != ViewerState.Idle) page = Page.Home }
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().padding(padding)) {
                if (state != ViewerState.Idle) {
                    ViewerScreen(
                        state = state,
                        onBack = viewModel::close,
                        onShare = viewModel::share,
                        sign = SignUi(
                            signature = signature,
                            saving = signing,
                            onSave = viewModel::signCurrent,
                            onCreate = {
                                viewModel.close()
                                page = Page.Signature
                            },
                        ),
                    )
                } else {
                    when (page) {
                        Page.Home -> PortoHome(
                            onOpen = { picker.launch(arrayOf("*/*")) },
                            history = history,
                            onOpenEntry = { entry -> viewModel.open(Uri.parse(entry.uri)) },
                            onClearHistory = viewModel::clearHistory,
                            onSettings = { page = Page.Settings },
                            onMyFiles = { if (!openPortoFolder(context)) folderPicker.launch(Unit) },
                        )
                        Page.Settings -> SettingsScreen(
                            settings = settings,
                            cleanState = cleanState,
                            signature = signature,
                            onThemeMode = settingsViewModel::setThemeMode,
                            onBackdrop = settingsViewModel::setBackdrop,
                            onDefault = { page = Page.Default },
                            onSignature = { page = Page.Signature },
                            onClean = settingsViewModel::clean,
                            onLeave = settingsViewModel::leaveSettings,
                            onBack = { page = Page.Home },
                        )
                        Page.Default -> DefaultAppScreen(onBack = { page = Page.Settings })
                        Page.Signature -> SignatureScreen(
                            hasSaved = signature != null,
                            onSave = settingsViewModel::saveSignature,
                            onDelete = settingsViewModel::deleteSignature,
                            onBack = { page = Page.Settings },
                        )
                    }
                }
            }
            StatusBarScrim(Modifier.align(Alignment.TopStart))
        }
    }
}

private enum class Page { Home, Settings, Default, Signature }

// An opaque strip over the status bar, drawn last: nothing from the screen can show behind the clock and icons.
@Composable
private fun StatusBarScrim(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars)
            .background(MaterialTheme.colorScheme.background),
    )
}
