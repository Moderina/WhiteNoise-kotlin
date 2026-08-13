package com.example.whitenoise.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.whitenoise.data.model.Playlist
import com.example.whitenoise.data.model.ServerSong
import com.example.whitenoise.data.model.Song
import com.example.whitenoise.data.model.YtSong
import com.example.whitenoise.ui.components.AddToPlaylistDialog
import com.example.whitenoise.ui.components.ColorPickerDialog
import com.example.whitenoise.ui.components.PlaylistCard
import com.example.whitenoise.ui.components.RenameSongDialog
import com.example.whitenoise.ui.components.ServerSongRow
import com.example.whitenoise.ui.components.SongRow
import com.example.whitenoise.ui.components.YtSongRow
import com.example.whitenoise.ui.theme.Blue
import com.example.whitenoise.ui.theme.Pink
import com.example.whitenoise.ui.theme.YoutubeRed
import com.example.whitenoise.ui.viewmodel.LibraryUiState
import com.example.whitenoise.ui.viewmodel.LibraryViewModel

@Composable
fun LibraryScreen(
    state: LibraryUiState,
    viewModel: LibraryViewModel,
    onPlaySong: (queue: List<Song>, index: Int) -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
    onPlayYoutube: (YtSong) -> Unit,
    onPlayFromServer: (ServerSong) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    var renaming by remember { mutableStateOf<Song?>(null) }
    var recolouring by remember { mutableStateOf<Song?>(null) }
    var addingToPlaylist by remember { mutableStateOf<Song?>(null) }

    val allPlaylists by viewModel.allPlaylists.collectAsStateWithLifecycle()

    Box(modifier = modifier.fillMaxSize()) {
        when {
            state.isScanning && state.songs.isEmpty() -> {
                CircularProgressIndicator(
                    color = Pink,
                    modifier = Modifier.align(Alignment.Center),
                )
            }

            state.isEmpty -> {
                EmptyLibrary(
                    query = state.query,
                    youtubeAvailable = state.youtubeAvailable,
                    serverAvailable = state.serverAvailable,
                    isSearchingYoutube = state.isSearchingYoutube,
                    isSearchingServer = state.isSearchingServer,
                    onSearchYoutube = viewModel::searchYoutube,
                    onSearchServer = viewModel::searchServer,
                    modifier = Modifier.align(Alignment.Center),
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = contentPadding,
                ) {
                    itemsIndexed(state.songs, key = { _, song -> song.uri }) { index, song ->
                        SongRow(
                            song = song,
                            isPlaying = false,
                            actionsVisible = state.expandedSongUri == song.uri,
                            onClick = {
                                viewModel.collapseRowActions()
                                onPlaySong(state.songs, index)
                            },
                            onLongClick = { viewModel.toggleRowActions(song.uri) },
                            onRename = { renaming = song },
                            onRecolour = { recolouring = song },
                            onAddToPlaylist = { addingToPlaylist = song },
                        )
                    }

                    items(state.playlists, key = { "pl-${it.id}" }) { playlist ->
                        PlaylistCard(
                            playlist = playlist,
                            onClick = { onPlaylistClick(playlist) },
                            onLongClick = {},
                            modifier = Modifier.fillMaxWidth(0.5f),
                        )
                    }

                    items(state.ytResults, key = { "yt-${it.videoId}" }) { ytSong ->
                        YtSongRow(song = ytSong, onClick = { onPlayYoutube(ytSong) })
                    }

                    items(state.serverResults, key = { "srv-${it.videoId}" }) { serverSong ->
                        ServerSongRow(song = serverSong, onClick = { onPlayFromServer(serverSong) })
                    }
                }
            }
        }
    }

    renaming?.let { song ->
        RenameSongDialog(
            song = song,
            onDismiss = { renaming = null },
            onConfirm = { title, artist ->
                viewModel.rename(song, title, artist)
                renaming = null
            },
        )
    }

    recolouring?.let { song ->
        ColorPickerDialog(
            initialColor = song.color,
            onDismiss = { recolouring = null },
            onConfirm = { color ->
                viewModel.setColor(song, color)
                recolouring = null
            },
        )
    }

    addingToPlaylist?.let { song ->
        AddToPlaylistDialog(
            playlists = allPlaylists,
            onDismiss = { addingToPlaylist = null },
            onAddToExisting = { playlistId ->
                viewModel.addToPlaylist(playlistId, song)
                addingToPlaylist = null
            },
            onCreateNew = { name ->
                viewModel.createPlaylistWith(name, song)
                addingToPlaylist = null
            },
        )
    }
}

@Composable
private fun EmptyLibrary(
    query: String,
    youtubeAvailable: Boolean,
    serverAvailable: Boolean,
    isSearchingYoutube: Boolean,
    isSearchingServer: Boolean,
    onSearchYoutube: () -> Unit,
    onSearchServer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = if (query.isBlank()) "No music found" else "Nothing matches \"$query\"",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        if (query.isNotBlank()) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                when {
                    isSearchingYoutube -> CircularProgressIndicator(
                        color = YoutubeRed,
                        modifier = Modifier.size(32.dp),
                    )

                    youtubeAvailable -> Button(
                        onClick = onSearchYoutube,
                        colors = ButtonDefaults.buttonColors(containerColor = YoutubeRed),
                    ) {
                        Text("Search YouTube")
                    }
                }

                when {
                    isSearchingServer -> CircularProgressIndicator(
                        color = Blue,
                        modifier = Modifier.size(32.dp),
                    )

                    serverAvailable -> Button(
                        onClick = onSearchServer,
                        colors = ButtonDefaults.buttonColors(containerColor = Blue),
                    ) {
                        Text("Search Server")
                    }
                }
            }

            if (!youtubeAvailable) {
                Text(
                    text = "Add YOUTUBE_API_KEY to local.properties to search YouTube",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
