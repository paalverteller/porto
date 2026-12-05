package com.example.viewer.ui

import android.net.Uri

// Result of the share button: a private copy of the file that other apps may read, or a failure.
sealed interface ShareEvent {
    data class Ready(val uri: Uri, val mime: String, val name: String) : ShareEvent
    data object Failed : ShareEvent
}
