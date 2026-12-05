package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ndao_session_prefs")

class SessionPreferences(private val context: Context) {

    private object Keys {
        val LOGGED_IN_USER_ID = longPreferencesKey("logged_in_user_id")
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val SELECTED_THEME_ID = intPreferencesKey("selected_theme_id")
        val IS_DATA_SAVER = booleanPreferencesKey("is_data_saver")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val DELETE_WINDOW_MINUTES = intPreferencesKey("delete_window_minutes")
    }

    val loggedInUserId: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[Keys.LOGGED_IN_USER_ID]?.takeIf { it > 0L }
    }

    val isDarkTheme: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.IS_DARK_THEME] ?: false
    }

    val selectedThemeId: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.SELECTED_THEME_ID] ?: 0
    }

    val isDataSaver: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.IS_DATA_SAVER] ?: false
    }

    val languageCode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.LANGUAGE_CODE] ?: "fr"
    }

    val deleteWindowMinutes: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.DELETE_WINDOW_MINUTES] ?: 60
    }

    suspend fun setLoggedInUserId(userId: Long?) {
        context.dataStore.edit { prefs ->
            if (userId == null) {
                prefs.remove(Keys.LOGGED_IN_USER_ID)
            } else {
                prefs[Keys.LOGGED_IN_USER_ID] = userId
            }
        }
    }

    suspend fun setDarkTheme(dark: Boolean) {
        context.dataStore.edit { it[Keys.IS_DARK_THEME] = dark }
    }

    suspend fun setSelectedThemeId(themeId: Int) {
        context.dataStore.edit { it[Keys.SELECTED_THEME_ID] = themeId.coerceIn(0, 11) }
    }

    suspend fun setDataSaver(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IS_DATA_SAVER] = enabled }
    }

    suspend fun setLanguageCode(code: String) {
        context.dataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }

    suspend fun setDeleteWindowMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.DELETE_WINDOW_MINUTES] = minutes.coerceIn(5, 1440) }
    }
}
