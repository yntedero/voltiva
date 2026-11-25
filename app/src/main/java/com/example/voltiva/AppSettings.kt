package com.example.voltiva

import android.content.Context
import androidx.core.content.edit

/** The choices made on the settings screen. */
data class AppSettings(
    val connectorFilter: String = "ALL",
    val onlyOpen24h: Boolean = false,
)

private const val PREFS_NAME = "voltiva_settings"
private const val KEY_CONNECTOR_FILTER = "connector_filter"
private const val KEY_ONLY_OPEN_24H = "only_open_24h"

/** Reads the saved settings, or the defaults when nothing was saved yet. */
fun loadSettings(context: Context): AppSettings {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return AppSettings(
        connectorFilter = prefs.getString(KEY_CONNECTOR_FILTER, "ALL") ?: "ALL",
        onlyOpen24h = prefs.getBoolean(KEY_ONLY_OPEN_24H, false),
    )
}

/** Saves the settings so they are still there after the app is restarted. */
fun saveSettings(context: Context, settings: AppSettings) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
        putString(KEY_CONNECTOR_FILTER, settings.connectorFilter)
        putBoolean(KEY_ONLY_OPEN_24H, settings.onlyOpen24h)
    }
}
