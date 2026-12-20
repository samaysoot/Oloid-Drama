package com.shortdrama.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val RECENT_SEPARATOR = "\n"

private val Context.recentSearchesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "vegu_recent_searches",
)

/**
 * Stores the last queries the user searched for, most recent first.
 */
class RecentSearchRepository(private val context: Context) {

    private object Keys {
        val recentSearches = stringPreferencesKey("recent_searches")
    }

    val recentSearches: Flow<List<String>> = context.recentSearchesDataStore.data.map { prefs ->
        prefs[Keys.recentSearches]
            .orEmpty()
            .split(RECENT_SEPARATOR)
            .filter { it.isNotBlank() }
    }

    suspend fun add(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        context.recentSearchesDataStore.edit { prefs ->
            val existing = prefs[Keys.recentSearches]
                .orEmpty()
                .split(RECENT_SEPARATOR)
                .filter { it.isNotBlank() && !it.equals(trimmed, ignoreCase = true) }
            val updated = (listOf(trimmed) + existing).take(MAX_RECENT)
            prefs[Keys.recentSearches] = updated.joinToString(RECENT_SEPARATOR)
        }
    }

    suspend fun clear() {
        context.recentSearchesDataStore.edit { prefs ->
            prefs.remove(Keys.recentSearches)
        }
    }

    companion object {
        const val MAX_RECENT = 8
    }
}
