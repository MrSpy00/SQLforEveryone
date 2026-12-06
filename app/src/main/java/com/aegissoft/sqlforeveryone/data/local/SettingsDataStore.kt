package com.aegissoft.sqlforeveryone.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sqlforeveryone_preferences"
)

enum class ThemeMode(val label: String, val description: String) {
    DARK_IDE("Modern IDE (Koyu)", "Derin karbon yüzeyler ve sıcak amber vurgu"),
    LIGHT_STUDIO("Aydınlık Stüdyo", "Yüksek kontrastlı sıcak taş zemin ve derin kehribar"),
    SYSTEM("Sistem Teması", "Android cihaz temasıyla otomatik uyum")
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.DARK_IDE,
    val editorFontSizeSp: Int = 14,
    val syntaxHighlighting: Boolean = true,
    val showLineNumbers: Boolean = true,
    val reducedMotion: Boolean = false,
    val hapticFeedback: Boolean = true,
    val maxResultRows: Int = 200,
    val safeQueryGuard: Boolean = true
)

class SettingsDataStore(context: Context) {

    private val dataStore = context.applicationContext.settingsDataStore

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val EDITOR_FONT_SIZE = intPreferencesKey("editor_font_size")
        val SYNTAX_HIGHLIGHT = booleanPreferencesKey("syntax_highlight")
        val SHOW_LINE_NUMBERS = booleanPreferencesKey("show_line_numbers")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val MAX_RESULT_ROWS = intPreferencesKey("max_result_rows")
        val SAFE_QUERY_GUARD = booleanPreferencesKey("safe_query_guard")
    }

    val settingsFlow: Flow<UserSettings> = dataStore.data.map { prefs ->
        val mode = prefs[Keys.THEME_MODE]?.let { name ->
            runCatching { ThemeMode.valueOf(name) }.getOrNull()
        } ?: ThemeMode.DARK_IDE

        UserSettings(
            themeMode = mode,
            editorFontSizeSp = (prefs[Keys.EDITOR_FONT_SIZE] ?: 14).coerceIn(12, 20),
            syntaxHighlighting = prefs[Keys.SYNTAX_HIGHLIGHT] ?: true,
            showLineNumbers = prefs[Keys.SHOW_LINE_NUMBERS] ?: true,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            hapticFeedback = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
            maxResultRows = (prefs[Keys.MAX_RESULT_ROWS] ?: 200).coerceIn(50, 500),
            safeQueryGuard = prefs[Keys.SAFE_QUERY_GUARD] ?: true
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setEditorFontSize(sizeSp: Int) {
        dataStore.edit { it[Keys.EDITOR_FONT_SIZE] = sizeSp.coerceIn(12, 20) }
    }

    suspend fun setSyntaxHighlighting(enabled: Boolean) {
        dataStore.edit { it[Keys.SYNTAX_HIGHLIGHT] = enabled }
    }

    suspend fun setShowLineNumbers(enabled: Boolean) {
        dataStore.edit { it[Keys.SHOW_LINE_NUMBERS] = enabled }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        dataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setHapticFeedback(enabled: Boolean) {
        dataStore.edit { it[Keys.HAPTIC_FEEDBACK] = enabled }
    }

    suspend fun setMaxResultRows(rows: Int) {
        dataStore.edit { it[Keys.MAX_RESULT_ROWS] = rows.coerceIn(50, 500) }
    }

    suspend fun setSafeQueryGuard(enabled: Boolean) {
        dataStore.edit { it[Keys.SAFE_QUERY_GUARD] = enabled }
    }
}
