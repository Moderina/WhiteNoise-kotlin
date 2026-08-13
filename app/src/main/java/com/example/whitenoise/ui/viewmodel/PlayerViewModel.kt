package com.example.whitenoise.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.whitenoise.AppContainer
import com.example.whitenoise.data.MusicRepository
import com.example.whitenoise.data.model.ServerSong
import com.example.whitenoise.data.model.Song
import com.example.whitenoise.data.model.YtSong
import com.example.whitenoise.data.remote.StreamServerApi
import com.example.whitenoise.playback.PlaybackState
import com.example.whitenoise.playback.PlayerConnection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ArtworkStatus { IDLE, SEARCHING, NOT_FOUND }

data class PlayerUiState(
    val playback: PlaybackState = PlaybackState(),
    val currentSong: Song? = null,
    val waveform: List<Int>? = null,
    val artworkUrl: String? = null,
    val artworkStatus: ArtworkStatus = ArtworkStatus.IDLE,
    val youtubeVideoId: String? = null,
)

private data class PlayerExtras(
    val waveform: List<Int>?,
    val previewArtwork: String?,
    val artworkStatus: ArtworkStatus,
    val youtubeVideoId: String?,
)

class PlayerViewModel(
    private val repository: MusicRepository,
    private val connection: PlayerConnection,
    private val streamServerApi: StreamServerApi,
) : ViewModel() {

    private val waveform = MutableStateFlow<List<Int>?>(null)
    private val previewArtwork = MutableStateFlow<String?>(null)
    private val artworkStatus = MutableStateFlow(ArtworkStatus.IDLE)
    private val youtubeVideoId = MutableStateFlow<String?>(null)
    private var artworkIndex = 0
    private val serverTrack = MutableStateFlow<Song?>(null)

    private val currentSong: StateFlow<Song?> =
        combine(repository.songs, connection.state, serverTrack) { songs, playback, server ->
            val uri = playback.currentSongUri ?: return@combine null
            server?.takeIf { it.uri == uri } ?: songs.firstOrNull { it.uri == uri }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val uiState: StateFlow<PlayerUiState> = combine(
        connection.state,
        currentSong,
        combine(waveform, previewArtwork, artworkStatus, youtubeVideoId, ::PlayerExtras),
    ) { playback, song, extras ->
        PlayerUiState(
            playback = playback,
            currentSong = song,
            waveform = extras.waveform,
            artworkUrl = extras.previewArtwork ?: song?.imageUrl?.takeIf { it.isNotBlank() },
            artworkStatus = extras.artworkStatus,
            youtubeVideoId = extras.youtubeVideoId,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlayerUiState())

    init {
        viewModelScope.launch {
            currentSong.map { it?.uri }.distinctUntilChanged().collect { uri ->
                artworkIndex = 0
                previewArtwork.value = null
                artworkStatus.value = ArtworkStatus.IDLE

                val song = currentSong.value
                if (uri == null || song == null) {
                    waveform.value = null
                    return@collect
                }

                waveform.value = song.waveform
                if (song.waveform == null) {
                    waveform.value = repository.waveformFor(song)
                }

                if (song.imageUrl.isBlank()) {
                    artworkStatus.value = ArtworkStatus.SEARCHING
                    val found = repository.findArtwork(song, 0)
                    previewArtwork.value = found
                    artworkStatus.value = if (found != null) ArtworkStatus.IDLE else ArtworkStatus.NOT_FOUND
                }
            }
        }
    }

    // --- ui interaction --------------------------------------------------------------------

    fun playQueue(songs: List<Song>, index: Int) {
        youtubeVideoId.value = null
        serverTrack.value = null
        connection.playQueue(songs, index)
    }

    fun togglePlayPause() = connection.togglePlayPause()

    fun next() = connection.next()

    fun previous() = connection.previous()

    fun cycleRepeatMode() = connection.cycleRepeatMode()

    fun toggleShuffle() = connection.toggleShuffle()

    fun seekToFraction(fraction: Float) {
        val duration = connection.state.value.durationMs
        if (duration > 0L) connection.seekTo((duration * fraction).toLong())
    }


    fun cycleArtwork() {
        val song = currentSong.value ?: return
        viewModelScope.launch {
            artworkIndex++
            artworkStatus.value = ArtworkStatus.SEARCHING
            val found = repository.findArtwork(song, artworkIndex)
            if (found != null) {
                previewArtwork.value = found
                artworkStatus.value = ArtworkStatus.IDLE
            } else {
                artworkStatus.value = if (previewArtwork.value != null) {
                    ArtworkStatus.IDLE
                } else {
                    ArtworkStatus.NOT_FOUND
                }
            }
        }
    }

    fun saveArtwork() {
        val song = currentSong.value ?: return
        val url = previewArtwork.value ?: return
        viewModelScope.launch { repository.setImageUrl(song.uri, url) }
    }

    fun playYoutube(song: YtSong) {
        connection.pause()
        serverTrack.value = null
        youtubeVideoId.value = song.videoId
    }

    fun closeYoutube() {
        youtubeVideoId.value = null
    }

    fun playFromServer(song: ServerSong) {
        val resolved = Song(
            uri = streamServerApi.streamUrl(song.videoId),
            filePath = null,
            fullName = song.title,
            title = song.title,
            artist = song.channel,
            durationMs = 0L,
        )
        youtubeVideoId.value = null
        serverTrack.value = resolved
        connection.playQueue(listOf(resolved), 0)
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                PlayerViewModel(container.repository, container.playerConnection, container.streamServerApi)
            }
        }
    }
}
