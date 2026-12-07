package com.example.viewer.ui

import androidx.lifecycle.ViewModel
import com.example.viewer.core.model.Backdrop
import com.example.viewer.core.model.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val store: SettingsStore,
) : ViewModel() {
    val settings: StateFlow<AppSettings> = store.settings

    fun setThemeMode(mode: ThemeMode) = store.setThemeMode(mode)

    fun setBackdrop(backdrop: Backdrop) = store.setBackdrop(backdrop)
}
