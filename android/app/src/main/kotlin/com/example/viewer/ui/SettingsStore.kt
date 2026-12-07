package com.example.viewer.ui

import android.content.Context
import com.example.viewer.core.model.Backdrop
import com.example.viewer.core.model.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** What the reader can change in the settings. */
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.System,
    val backdrop: Backdrop = Backdrop.WhiteSail,
)

/**
 * The settings, kept in the app-private SharedPreferences (no network, no database). The value is read once when the
 * store is created, so the first frame already has the chosen theme. Writes are asynchronous (apply).
 */
@Singleton
class SettingsStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val mutable = MutableStateFlow(read())
    val settings: StateFlow<AppSettings> = mutable.asStateFlow()

    fun setThemeMode(mode: ThemeMode) = update(mutable.value.copy(themeMode = mode))

    fun setBackdrop(backdrop: Backdrop) = update(mutable.value.copy(backdrop = backdrop))

    private fun update(next: AppSettings) {
        mutable.value = next
        prefs.edit()
            .putString(KEY_THEME, next.themeMode.id)
            .putString(KEY_BACKDROP, next.backdrop.id)
            .apply()
    }

    private fun read() = AppSettings(
        themeMode = ThemeMode.fromId(prefs.getString(KEY_THEME, null)),
        backdrop = Backdrop.fromId(prefs.getString(KEY_BACKDROP, null)),
    )

    private companion object {
        const val PREFS = "porto_settings"
        const val KEY_THEME = "theme"
        const val KEY_BACKDROP = "backdrop"
    }
}
