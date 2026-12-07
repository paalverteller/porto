package com.example.viewer.ui

import android.net.Uri

/** Result of "save the signed file": the address of the new copy, or a failure. */
sealed interface SignEvent {
    data class Saved(val uri: Uri) : SignEvent

    data object Failed : SignEvent
}
