package com.shortdrama.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "vegu_settings",
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val darkMode = booleanPreferencesKey("dark_mode")
        val miniPlayer = booleanPreferencesKey("mini_player")
    }

    val darkModeFlow: Flow<Boolean> = context.settingsDataStore.data.map { it[Keys.darkMode] ?: false }

    val miniPlayerFlow: Flow<Boolean> = context.settingsDataStore.data.map { it[Keys.miniPlayer] ?: false }

    suspend fun setDarkMode(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.darkMode] = enabled }
    }

    suspend fun setMiniPlayer(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.miniPlayer] = enabled }
    }
}
