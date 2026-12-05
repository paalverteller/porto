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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viewer.core.designsystem.PortoTheme
import com.example.viewer.ui.DefaultAppDialog
import com.example.viewer.ui.PortoHome
import com.example.viewer.ui.ShareEvent
import com.example.viewer.ui.ViewerScreen
import com.example.viewer.ui.ViewerState
import com.example.viewer.ui.ViewerViewModel
import com.example.viewer.ui.startShare
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: ViewerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            readIncoming(intent)?.let(viewModel::open)
        }
        setContent {
            PortoTheme {
                PortoRoot(viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readIncoming(intent)?.let(viewModel::open)
    }

    private fun readIncoming(intent: Intent?): Uri? {
        if (intent == null) return null
        return when (intent.action) {
            Intent.ACTION_VIEW -> intent.data
            Intent.ACTION_SEND -> IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
            else -> null
        }
    }
}

@Composable
private fun PortoRoot(viewModel: ViewerViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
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
    var showDefault by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.open(uri)
    }
    BackHandler(enabled = state != ViewerState.Idle) { viewModel.close() }
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().padding(padding)) {
                if (state == ViewerState.Idle) {
                    PortoHome(
                        onOpen = { picker.launch(arrayOf("*/*")) },
                        history = history,
                        onOpenEntry = { entry -> viewModel.open(Uri.parse(entry.uri)) },
                        onClearHistory = viewModel::clearHistory,
                        onDefault = { showDefault = true },
                    )
                } else {
                    ViewerScreen(state = state, onBack = viewModel::close, onShare = viewModel::share)
                }
            }
            StatusBarScrim(Modifier.align(Alignment.TopStart))
        }
    }
    if (showDefault) DefaultAppDialog(onDismiss = { showDefault = false })
}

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
