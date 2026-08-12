package com.example.whitenoise.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.whitenoise.data.model.Playlist
import com.example.whitenoise.data.model.Song
import com.example.whitenoise.ui.components.SongRow
import com.example.whitenoise.ui.theme.YoutubeRed
import com.example.whitenoise.ui.viewmodel.LibraryViewModel

@Composable
fun PlaylistDetailScreen(
    playlist: Playlist,
    songs: List<Song>,
    viewModel: LibraryViewModel,
    onBack: () -> Unit,
    onPlaySong: (queue: List<Song>, index: Int) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    var pendingRemoval by remember { mutableStateOf<Song?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(playlist.color),
                )
            }
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.headlineMedium,
                color = Color(playlist.color),
                modifier = Modifier.padding(start = 8.dp),
            )
        }

        if (songs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "This playlist is empty",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(contentPadding = contentPadding) {
                itemsIndexed(songs, key = { _, song -> song.uri }) { index, song ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        SongRow(
                            song = song,
                            isPlaying = false,
                            actionsVisible = false,
                            onClick = { onPlaySong(songs, index) },
                            onLongClick = { pendingRemoval = song },
                            onRename = {},
                            onRecolour = {},
                            onAddToPlaylist = {},
                            modifier = Modifier.weight(1f),
                        )

                        Column {
                            IconButton(
                                onClick = { viewModel.reorderPlaylist(playlist.id, index, index - 1) },
                                enabled = index > 0,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowUp,
                                    contentDescription = "Move up",
                                )
                            }
                            IconButton(
                                onClick = { viewModel.reorderPlaylist(playlist.id, index, index + 1) },
                                enabled = index < songs.lastIndex,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Move down",
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingRemoval?.let { song ->
        AlertDialog(
            onDismissRequest = { pendingRemoval = null },
            title = { Text("Remove from playlist") },
            text = { Text("Take \"${song.title}\" out of ${playlist.name}?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeFromPlaylist(playlist.id, song)
                    pendingRemoval = null
                }) {
                    Text("REMOVE", color = YoutubeRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRemoval = null }) { Text("CANCEL") }
            },
        )
    }
}
