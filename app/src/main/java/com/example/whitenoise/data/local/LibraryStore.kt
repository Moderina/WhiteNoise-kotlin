package com.example.whitenoise.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.whitenoise.data.model.Playlist
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "whitenoise")

class LibraryStore(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val overridesKey = stringPreferencesKey("song_overrides")
    private val playlistsKey = stringPreferencesKey("playlists")

    val overrides: Flow<Map<String, SongOverride>> = context.dataStore.data.map { prefs ->
        prefs[overridesKey]?.let { raw ->
            runCatching { json.decodeFromString<Map<String, SongOverride>>(raw) }.getOrNull()
        } ?: emptyMap()
    }

    val playlists: Flow<List<Playlist>> = context.dataStore.data.map { prefs ->
        prefs[playlistsKey]?.let { raw ->
            runCatching { json.decodeFromString<List<Playlist>>(raw) }.getOrNull()
        } ?: emptyList()
    }

    suspend fun editOverride(uri: String, transform: (SongOverride) -> SongOverride) {
        context.dataStore.edit { prefs ->
            val current = prefs[overridesKey]
                ?.let { runCatching { json.decodeFromString<Map<String, SongOverride>>(it) }.getOrNull() }
                ?: emptyMap()
            val updated = current + (uri to transform(current[uri] ?: SongOverride()))
            prefs[overridesKey] = json.encodeToString(updated)
        }
    }

    suspend fun savePlaylists(playlists: List<Playlist>) {
        context.dataStore.edit { prefs ->
            prefs[playlistsKey] = json.encodeToString(playlists)
        }
    }
}
