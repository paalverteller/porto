package com.example.viewer.ui

/** Where the "Clean" button of the settings is: waiting, running, or done with the number of bytes freed. */
sealed interface CleanState {
    data object Idle : CleanState

    data object Cleaning : CleanState

    data class Done(val freedBytes: Long) : CleanState
}
