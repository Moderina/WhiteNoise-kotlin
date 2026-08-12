package com.example.whitenoise.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.whitenoise.AppContainer
import com.example.whitenoise.data.MusicRepository
import com.example.whitenoise.data.model.Playlist
import com.example.whitenoise.data.model.Song
import com.example.whitenoise.data.model.YtSong
import com.example.whitenoise.data.remote.YouTubeApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryUiState(
    val query: String = "",
    val songs: List<Song> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val ytResults: List<YtSong> = emptyList(),
    val isScanning: Boolean = false,
    val isSearchingYoutube: Boolean = false,
    val expandedSongUri: String? = null,
    val youtubeAvailable: Boolean = false,
) {
    val isEmpty: Boolean get() = songs.isEmpty() && playlists.isEmpty() && ytResults.isEmpty()
}

class LibraryViewModel(
    private val repository: MusicRepository,
    private val youTubeApi: YouTubeApi,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val ytResults = MutableStateFlow<List<YtSong>>(emptyList())
    private val isScanning = MutableStateFlow(false)
    private val isSearchingYoutube = MutableStateFlow(false)
    private val expandedSongUri = MutableStateFlow<String?>(null)

    val uiState: StateFlow<LibraryUiState> = combine(
        repository.songs,
        repository.playlists,
        query,
        ytResults,
        combine(isScanning, isSearchingYoutube, expandedSongUri) { scanning, searching, expanded ->
            Triple(scanning, searching, expanded)
        },
    ) { songs, playlists, currentQuery, yt, (scanning, searching, expanded) ->
        val needle = currentQuery.trim().lowercase()

        LibraryUiState(
            query = currentQuery,
            songs = if (needle.isEmpty()) {
                songs
            } else {
                songs.filter {
                    it.title.lowercase().contains(needle) || it.artist.lowercase().contains(needle)
                }
            },
            playlists = if (needle.isEmpty()) {
                emptyList()
            } else {
                playlists.filter { it.name.lowercase().contains(needle) }
            },
            ytResults = yt,
            isScanning = scanning,
            isSearchingYoutube = searching,
            expandedSongUri = expanded,
            youtubeAvailable = youTubeApi.isConfigured,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    val allPlaylists: StateFlow<List<Playlist>> = repository.playlists

    val allSongs: StateFlow<List<Song>> = repository.songs

    fun refresh() {
        viewModelScope.launch {
            isScanning.value = true
            runCatching { repository.refresh() }
            isScanning.value = false
        }
    }

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
        if (newQuery.isBlank()) ytResults.value = emptyList()
    }

    fun searchYoutube() {
        val needle = query.value.trim()
        if (needle.isEmpty()) return
        viewModelScope.launch {
            isSearchingYoutube.value = true
            ytResults.value = youTubeApi.search(needle)
            isSearchingYoutube.value = false
        }
    }

    fun toggleRowActions(songUri: String) {
        expandedSongUri.value = if (expandedSongUri.value == songUri) null else songUri
    }

    fun collapseRowActions() {
        expandedSongUri.value = null
    }

    // --- song edits ------------------------------------------------------------------------

    fun rename(song: Song, title: String, artist: String) {
        viewModelScope.launch { repository.rename(song.uri, title, artist) }
    }

    fun setColor(song: Song, color: Int) {
        viewModelScope.launch { repository.setColor(song.uri, color) }
    }

    fun addToPlaylist(playlistId: String, song: Song) {
        viewModelScope.launch { repository.addToPlaylist(playlistId, song.uri) }
    }

    fun createPlaylistWith(name: String, song: Song) {
        viewModelScope.launch { repository.createPlaylist(name, song.uri) }
    }

    fun deletePlaylist(playlistId: String) {
        viewModelScope.launch { repository.deletePlaylist(playlistId) }
    }

    fun songsIn(playlist: Playlist): List<Song> = repository.songsIn(playlist)

    fun reorderPlaylist(playlistId: String, from: Int, to: Int) {
        viewModelScope.launch { repository.reorderPlaylist(playlistId, from, to) }
    }

    fun removeFromPlaylist(playlistId: String, song: Song) {
        viewModelScope.launch { repository.removeFromPlaylist(playlistId, song.uri) }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { LibraryViewModel(container.repository, container.youTubeApi) }
        }
    }
}
