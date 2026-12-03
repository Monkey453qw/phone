package com.monkey453qw.phone.core

import android.content.Context
import androidx.core.content.edit
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/**
 * Tiny persisted settings store. Compose observes the backing snapshot state, so
 * writes repaint immediately and land in SharedPreferences before the next frame.
 */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private var themeState by mutableStateOf(
        ThemeMode.entries.firstOrNull { it.name == prefs.getString(KEY_THEME, null) } ?: ThemeMode.SYSTEM,
    )
    private var tonesState by mutableStateOf(prefs.getBoolean(KEY_TONES, true))
    private var hapticsState by mutableStateOf(prefs.getBoolean(KEY_HAPTICS, true))

    var themeMode: ThemeMode
        get() = themeState
        set(value) {
            if (value == themeState) return
            themeState = value
            prefs.edit { putString(KEY_THEME, value.name) }
        }

    var tonesEnabled: Boolean
        get() = tonesState
        set(value) {
            if (value == tonesState) return
            tonesState = value
            prefs.edit { putBoolean(KEY_TONES, value) }
        }

    var hapticsEnabled: Boolean
        get() = hapticsState
        set(value) {
            if (value == hapticsState) return
            hapticsState = value
            prefs.edit { putBoolean(KEY_HAPTICS, value) }
        }

    private companion object {
        const val PREFS = "phone_settings"
        const val KEY_THEME = "theme_mode"
        const val KEY_TONES = "dialpad_tones"
        const val KEY_HAPTICS = "haptics"
    }
}
