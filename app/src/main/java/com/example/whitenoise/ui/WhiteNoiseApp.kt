package com.example.whitenoise.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.whitenoise.AppContainer
import com.example.whitenoise.R
import com.example.whitenoise.data.model.Playlist
import com.example.whitenoise.ui.components.MiniPlayer
import com.example.whitenoise.ui.screens.LibraryScreen
import com.example.whitenoise.ui.screens.PlayerScreen
import com.example.whitenoise.ui.screens.PlaylistDetailScreen
import com.example.whitenoise.ui.screens.PlaylistsScreen
import com.example.whitenoise.ui.screens.YtPlayerScreen
import com.example.whitenoise.ui.theme.Blue
import com.example.whitenoise.ui.theme.Background
import com.example.whitenoise.ui.theme.OffWhite
import com.example.whitenoise.ui.theme.Pink
import com.example.whitenoise.ui.theme.WallpaperTint
import com.example.whitenoise.ui.theme.gradientBg
import com.example.whitenoise.ui.viewmodel.LibraryViewModel
import com.example.whitenoise.ui.viewmodel.PlayerViewModel

private enum class Tab { Library, Playlists }

@Composable
fun WhiteNoiseApp(
    container: AppContainer,
    hasAudioPermission: Boolean,
    onRequestPermission: () -> Unit,
) {
    val libraryViewModel: LibraryViewModel =
        viewModel(factory = LibraryViewModel.factory(container))
    val playerViewModel: PlayerViewModel =
        viewModel(factory = PlayerViewModel.factory(container))

    val libraryState by libraryViewModel.uiState.collectAsStateWithLifecycle()
    val playerState by playerViewModel.uiState.collectAsStateWithLifecycle()
    val allSongs by libraryViewModel.allSongs.collectAsStateWithLifecycle()
    val allPlaylists by libraryViewModel.allPlaylists.collectAsStateWithLifecycle()

    var tab by remember { mutableStateOf(Tab.Library) }
    var openPlaylistId by remember { mutableStateOf<String?>(null) }
    var playerExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(hasAudioPermission) {
        if (hasAudioPermission) libraryViewModel.refresh()
    }

    val openPlaylist: Playlist? = openPlaylistId?.let { id -> allPlaylists.firstOrNull { it.id == id } }

    Box(modifier = Modifier.fillMaxSize().background(Background)) {

        Image(
            painter = painterResource(R.drawable.background_line),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = ColorFilter.tint(WallpaperTint, BlendMode.Multiply),
            modifier = Modifier.fillMaxSize(),
        )

        Column(modifier = Modifier.fillMaxSize()) {
            AppBar(
                title = when {
                    openPlaylist != null -> openPlaylist.name
                    tab == Tab.Library -> "Song List"
                    else -> "Playlists"
                },
                query = libraryState.query,
                onQueryChange = libraryViewModel::onQueryChange,
                onMenuClick = {
                    openPlaylistId = null
                    tab = if (tab == Tab.Library) Tab.Playlists else Tab.Library
                },
            )

            val listPadding = PaddingValues(bottom = 120.dp)

            when {
                !hasAudioPermission -> PermissionPrompt(onRequestPermission)

                openPlaylist != null -> {
                    val songsByUri = allSongs.associateBy { it.uri }
                    val playlistSongs = openPlaylist.songUris.mapNotNull { songsByUri[it] }

                    PlaylistDetailScreen(
                        playlist = openPlaylist,
                        songs = playlistSongs,
                        viewModel = libraryViewModel,
                        onBack = { openPlaylistId = null },
                        onPlaySong = { queue, index ->
                            playerViewModel.playQueue(queue, index)
                            playerExpanded = true
                        },
                        contentPadding = listPadding,
                    )
                }

                tab == Tab.Library -> LibraryScreen(
                    state = libraryState,
                    viewModel = libraryViewModel,
                    onPlaySong = { queue, index ->
                        playerViewModel.playQueue(queue, index)
                        playerExpanded = true
                    },
                    onPlaylistClick = { openPlaylistId = it.id },
                    onPlayYoutube = playerViewModel::playYoutube,
                    onPlayFromServer = { serverSong ->
                        playerViewModel.playFromServer(serverSong)
                        playerExpanded = true
                    },
                    contentPadding = listPadding,
                )

                else -> PlaylistsScreen(
                    viewModel = libraryViewModel,
                    onPlaylistClick = { openPlaylistId = it.id },
                    contentPadding = listPadding,
                )
            }
        }

        val currentSong = playerState.currentSong
        val showMiniPlayer = currentSong != null &&
            !playerExpanded &&
            playerState.youtubeVideoId == null

        AnimatedVisibility(
            visible = showMiniPlayer,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            if (currentSong != null) {
                MiniPlayer(
                    song = currentSong,
                    isPlaying = playerState.playback.isPlaying,
                    progress = playerState.playback.progress,
                    onExpand = { playerExpanded = true },
                    onTogglePlayPause = playerViewModel::togglePlayPause,
                )
            }
        }

        AnimatedVisibility(
            visible = playerExpanded && currentSong != null && playerState.youtubeVideoId == null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            PlayerScreen(
                state = playerState,
                viewModel = playerViewModel,
                onCollapse = { playerExpanded = false },
            )
        }

        AnimatedVisibility(
            visible = playerState.youtubeVideoId != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            playerState.youtubeVideoId?.let { videoId ->
                YtPlayerScreen(
                    videoId = videoId,
                    onClose = playerViewModel::closeYoutube,
                )
            }
        }
    }

    BackHandler(enabled = playerState.youtubeVideoId != null) {
        playerViewModel.closeYoutube()
    }
    BackHandler(enabled = playerExpanded && playerState.youtubeVideoId == null) {
        playerExpanded = false
    }
    BackHandler(enabled = !playerExpanded && openPlaylistId != null) {
        openPlaylistId = null
    }
}

@Composable
private fun AppBar(
    title: String,
    query: String,
    onQueryChange: (String) -> Unit,
    onMenuClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onMenuClick, modifier = Modifier.size(48.dp)) {
                Icon(
                    painter = painterResource(R.drawable.menu),
                    contentDescription = "Switch between songs and playlists",
                    tint = Pink,
                    modifier = Modifier.size(34.dp),
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.displayLarge,
                color = Blue,
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
            )
        }

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .gradientBg(cornerRadius = 12.dp),
            singleLine = true,
            placeholder = {
                Text(
                    text = "Search songs...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.75f),
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = Color.White,
                )
            },
            textStyle = MaterialTheme.typography.bodyLarge,
            shape = RoundedCornerShape(6.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = Color.White,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
            ),
        )
    }
}

@Composable
private fun PermissionPrompt(onRequestPermission: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(24.dp),
        ) {
            Text(
                text = "White Noise needs access to your audio files to build the library.",
                style = MaterialTheme.typography.titleMedium,
                color = OffWhite,
                textAlign = TextAlign.Center,
            )
            Button(onClick = onRequestPermission) {
                Text("Grant access")
            }
        }
    }
}
