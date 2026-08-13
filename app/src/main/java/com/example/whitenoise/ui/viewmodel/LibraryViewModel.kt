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
import com.example.whitenoise.data.model.ServerSong
import com.example.whitenoise.data.model.Song
import com.example.whitenoise.data.model.YtSong
import com.example.whitenoise.data.remote.StreamServerApi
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
    val serverResults: List<ServerSong> = emptyList(),
    val isScanning: Boolean = false,
    val isSearchingYoutube: Boolean = false,
    val isSearchingServer: Boolean = false,
    val expandedSongUri: String? = null,
    val youtubeAvailable: Boolean = false,
    val serverAvailable: Boolean = false,
) {
    val isEmpty: Boolean get() = songs.isEmpty() && playlists.isEmpty() && ytResults.isEmpty() && serverResults.isEmpty()
}

private data class SearchExtras(
    val ytResults: List<YtSong>,
    val serverResults: List<ServerSong>,
    val isSearchingYoutube: Boolean,
    val isSearchingServer: Boolean,
    val expandedSongUri: String?,
)

class LibraryViewModel(
    private val repository: MusicRepository,
    private val youTubeApi: YouTubeApi,
    private val streamServerApi: StreamServerApi,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val ytResults = MutableStateFlow<List<YtSong>>(emptyList())
    private val serverResults = MutableStateFlow<List<ServerSong>>(emptyList())
    private val isScanning = MutableStateFlow(false)
    private val isSearchingYoutube = MutableStateFlow(false)
    private val isSearchingServer = MutableStateFlow(false)
    private val expandedSongUri = MutableStateFlow<String?>(null)

    val uiState: StateFlow<LibraryUiState> = combine(
        repository.songs,
        repository.playlists,
        query,
        isScanning,
        combine(
            ytResults,
            serverResults,
            isSearchingYoutube,
            isSearchingServer,
            expandedSongUri,
            ::SearchExtras,
        ),
    ) { songs, playlists, currentQuery, scanning, extras ->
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
                emptyList() // playlists only surface in results while searching
            } else {
                playlists.filter { it.name.lowercase().contains(needle) }
            },
            ytResults = extras.ytResults,
            serverResults = extras.serverResults,
            isScanning = scanning,
            isSearchingYoutube = extras.isSearchingYoutube,
            isSearchingServer = extras.isSearchingServer,
            expandedSongUri = extras.expandedSongUri,
            youtubeAvailable = youTubeApi.isConfigured,
            serverAvailable = streamServerApi.isConfigured,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun refresh() {
        viewModelScope.launch {
            isScanning.value = true
            runCatching { repository.refresh() }
            isScanning.value = false
        }
    }

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
        if (newQuery.isBlank()) {
            ytResults.value = emptyList()
            serverResults.value = emptyList()
        }
    }

    fun searchYoutube() {
        val trimmed = query.value.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            isSearchingYoutube.value = true
            ytResults.value = youTubeApi.search(trimmed)
            isSearchingYoutube.value = false
        }
    }

    fun searchServer() {
        val trimmed = query.value.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            isSearchingServer.value = true
            serverResults.value = streamServerApi.search(trimmed)
            isSearchingServer.value = false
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
            initializer {
                LibraryViewModel(container.repository, container.youTubeApi, container.streamServerApi)
            }
        }
    }
}
