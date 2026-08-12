package com.example.whitenoise.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.whitenoise.data.model.Playlist
import com.example.whitenoise.ui.components.PlaylistCard
import com.example.whitenoise.ui.theme.YoutubeRed
import com.example.whitenoise.ui.viewmodel.LibraryViewModel

@Composable
fun PlaylistsScreen(
    viewModel: LibraryViewModel,
    onPlaylistClick: (Playlist) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val playlists by viewModel.allPlaylists.collectAsStateWithLifecycle()
    var pendingDeletion by remember { mutableStateOf<Playlist?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        if (playlists.isEmpty()) {
            Text(
                text = "No playlists yet.\nLong-press a song to add one.",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = contentPadding,
                modifier = Modifier.fillMaxSize(),
            ) {
                items(playlists, key = { it.id }) { playlist ->
                    PlaylistCard(
                        playlist = playlist,
                        onClick = { onPlaylistClick(playlist) },
                        onLongClick = { pendingDeletion = playlist },
                    )
                }
            }
        }
    }

    pendingDeletion?.let { playlist ->
        AlertDialog(
            onDismissRequest = { pendingDeletion = null },
            title = { Text("Delete playlist") },
            text = { Text("Remove \"${playlist.name}\"? The songs themselves stay put.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deletePlaylist(playlist.id)
                    pendingDeletion = null
                }) {
                    Text("DELETE", color = YoutubeRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeletion = null }) { Text("CANCEL") }
            },
        )
    }
}
