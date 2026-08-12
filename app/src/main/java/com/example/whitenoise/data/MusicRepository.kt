package com.example.whitenoise.data

import com.example.whitenoise.data.local.LibraryStore
import com.example.whitenoise.data.local.MediaStoreScanner
import com.example.whitenoise.data.local.WaveformExtractor
import com.example.whitenoise.data.model.Playlist
import com.example.whitenoise.data.model.Song
import com.example.whitenoise.data.model.colorFromName
import com.example.whitenoise.data.remote.MusicBrainzApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.UUID

class MusicRepository(
    private val scanner: MediaStoreScanner,
    private val store: LibraryStore,
    private val waveformExtractor: WaveformExtractor,
    private val musicBrainzApi: MusicBrainzApi,
    private val scope: CoroutineScope,
) {

    private val scanned = MutableStateFlow<List<Song>>(emptyList())

    val songs: StateFlow<List<Song>> =
        combine(scanned, store.overrides) { tracks, overrides ->
            tracks.map { song ->
                val override = overrides[song.uri] ?: return@map song
                song.copy(
                    title = override.title ?: song.title,
                    artist = override.artist ?: song.artist,
                    imageUrl = override.imageUrl ?: song.imageUrl,
                    color = override.color ?: song.color,
                    waveform = override.waveform ?: song.waveform,
                )
            }
        }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    val playlists: StateFlow<List<Playlist>> =
        store.playlists.stateIn(scope, SharingStarted.Eagerly, emptyList())

    suspend fun refresh() {
        scanned.value = scanner.scan()
    }

    fun songsIn(playlist: Playlist): List<Song> {
        val byUri = songs.value.associateBy { it.uri }
        return playlist.songUris.mapNotNull { byUri[it] }
    }

    // --- song edits -------------------------------------------------------------------

    suspend fun rename(uri: String, title: String, artist: String) {
        store.editOverride(uri) { it.copy(title = title, artist = artist) }
    }

    suspend fun setColor(uri: String, color: Int) {
        store.editOverride(uri) { it.copy(color = color) }
    }

    suspend fun setImageUrl(uri: String, imageUrl: String) {
        store.editOverride(uri) { it.copy(imageUrl = imageUrl) }
    }

    suspend fun waveformFor(song: Song): List<Int>? {
        song.waveform?.let { return it }
        val extracted = waveformExtractor.extract(song.filePath) ?: return null
        store.editOverride(song.uri) { it.copy(waveform = extracted) }
        return extracted
    }

    suspend fun findArtwork(song: Song, index: Int): String? =
        musicBrainzApi.findCoverArt(song.title, song.artist, index)

    // --- playlists --------------------------------------------------------------------

    suspend fun addToPlaylist(playlistId: String, songUri: String) {
        val current = playlists.value
        store.savePlaylists(
            current.map { playlist ->
                if (playlist.id == playlistId && songUri !in playlist.songUris) {
                    playlist.copy(songUris = playlist.songUris + songUri)
                } else {
                    playlist
                }
            }
        )
    }

    suspend fun createPlaylist(name: String, songUri: String? = null): Playlist {
        val playlist = Playlist(
            id = UUID.randomUUID().toString(),
            name = name,
            color = colorFromName(name),
            songUris = listOfNotNull(songUri),
        )
        store.savePlaylists(playlists.value + playlist)
        return playlist
    }

    suspend fun removeFromPlaylist(playlistId: String, songUri: String) {
        store.savePlaylists(
            playlists.value.map { playlist ->
                if (playlist.id == playlistId) {
                    playlist.copy(songUris = playlist.songUris - songUri)
                } else {
                    playlist
                }
            }
        )
    }

    suspend fun deletePlaylist(playlistId: String) {
        store.savePlaylists(playlists.value.filterNot { it.id == playlistId })
    }

    suspend fun reorderPlaylist(playlistId: String, from: Int, to: Int) {
        store.savePlaylists(
            playlists.value.map { playlist ->
                if (playlist.id != playlistId) return@map playlist
                val uris = playlist.songUris.toMutableList()
                if (from !in uris.indices || to !in uris.indices) return@map playlist
                uris.add(to, uris.removeAt(from))
                playlist.copy(songUris = uris)
            }
        )
    }
}
