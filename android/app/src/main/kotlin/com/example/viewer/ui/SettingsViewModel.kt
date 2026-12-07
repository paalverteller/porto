package com.example.viewer.ui

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viewer.core.io.IoDispatcher
import com.example.viewer.core.model.Backdrop
import com.example.viewer.core.model.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val store: SettingsStore,
    private val cleaner: StorageCleaner,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ViewModel() {
    val settings: StateFlow<AppSettings> = store.settings

    private val cleanMutable = MutableStateFlow<CleanState>(CleanState.Idle)
    val cleanState: StateFlow<CleanState> = cleanMutable.asStateFlow()


    fun setThemeMode(mode: ThemeMode) = store.setThemeMode(mode)

    fun setBackdrop(backdrop: Backdrop) = store.setBackdrop(backdrop)

    // Runs the cleaning on the IO dispatcher. It is shown for at least MIN_SHOWN_MS so the animation is seen.
    fun clean() {
        if (cleanMutable.value == CleanState.Cleaning) return
        cleanMutable.value = CleanState.Cleaning
        viewModelScope.launch {
            val started = SystemClock.elapsedRealtime()
            val freed = withContext(io) { runCatching { cleaner.clean() }.getOrDefault(0L) }
            val rest = MIN_SHOWN_MS - (SystemClock.elapsedRealtime() - started)
            if (rest > 0) delay(rest)
            cleanMutable.value = CleanState.Done(freed)
        }
    }

    // Called when the settings page is left: a finished result is not shown again next time.
    fun leaveSettings() {
        if (cleanMutable.value is CleanState.Done) cleanMutable.value = CleanState.Idle
    }


    private companion object {
        const val MIN_SHOWN_MS = 1200L
    }
}
