package com.example.whitenoise.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.example.whitenoise.R
import com.example.whitenoise.ui.components.ScrollingBackground
import com.example.whitenoise.ui.components.WaveformSeekbar
import com.example.whitenoise.ui.theme.Blue
import com.example.whitenoise.ui.theme.OffWhite
import com.example.whitenoise.ui.theme.Pink
import com.example.whitenoise.ui.theme.PinkTrack
import com.example.whitenoise.ui.viewmodel.ArtworkStatus
import com.example.whitenoise.ui.viewmodel.PlayerUiState
import com.example.whitenoise.ui.viewmodel.PlayerViewModel
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlayerScreen(
    state: PlayerUiState,
    viewModel: PlayerViewModel,
    onCollapse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val song = state.currentSong ?: return
    val songColor = Color(song.color)

    Box(modifier = modifier.fillMaxSize()) {

        ScrollingBackground(tint = songColor)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onCollapse) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Close player",
                        tint = Blue,
                        modifier = Modifier.size(36.dp),
                    )
                }
            }

            Text(
                text = song.title,
                style = MaterialTheme.typography.headlineMedium,
                color = Blue,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = song.artist,
                style = MaterialTheme.typography.titleMedium,
                color = Pink,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.weight(1f))

            Box(
                modifier = Modifier
                    .size(300.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .combinedClickable(
                        onClick = viewModel::cycleArtwork,
                        onLongClick = viewModel::saveArtwork,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    state.artworkStatus == ArtworkStatus.SEARCHING -> {
                        CircularProgressIndicator(color = Pink)
                    }

                    state.artworkUrl != null -> {
                        AsyncImage(
                            model = state.artworkUrl,
                            contentDescription = "Album art",
                            contentScale = ContentScale.Crop,
                            placeholder = painterResource(R.drawable.song_color),
                            error = painterResource(R.drawable.song_color),
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    else -> {
                        Icon(
                            imageVector = Icons.Default.ImageNotSupported,
                            contentDescription = "No cover art found",
                            tint = OffWhite.copy(alpha = 0.4f),
                            modifier = Modifier.size(72.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = viewModel::cycleRepeatMode) {
                    Icon(
                        imageVector = if (state.playback.repeatMode == Player.REPEAT_MODE_ONE) {
                            Icons.Default.RepeatOne
                        } else {
                            Icons.Default.Repeat
                        },
                        contentDescription = "Repeat mode",
                        tint = if (state.playback.repeatMode == Player.REPEAT_MODE_OFF) {
                            OffWhite.copy(alpha = 0.4f)
                        } else {
                            Pink
                        },
                    )
                }
                IconButton(onClick = viewModel::toggleShuffle) {
                    Icon(
                        imageVector = Icons.Default.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (state.playback.shuffleEnabled) Pink else OffWhite.copy(alpha = 0.4f),
                    )
                }
            }

            WaveformSeekbar(
                amplitudes = state.waveform,
                progress = state.playback.progress,
                onSeek = viewModel::seekToFraction,
                playedColor = Pink,
                unplayedColor = PinkTrack,
                height = 90.dp,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = formatDuration(state.playback.positionMs),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Blue,
                )
                Text(
                    text = formatDuration(
                        state.playback.durationMs.takeIf { it > 0L } ?: song.durationMs
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Blue,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = viewModel::previous, modifier = Modifier.size(64.dp)) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous",
                        tint = OffWhite,
                        modifier = Modifier.size(44.dp),
                    )
                }

                IconButton(onClick = viewModel::togglePlayPause, modifier = Modifier.size(84.dp)) {
                    Icon(
                        painter = painterResource(
                            if (state.playback.isPlaying) R.drawable.pause_icon else R.drawable.play_icon
                        ),
                        contentDescription = if (state.playback.isPlaying) "Pause" else "Play",
                        tint = Pink,
                        modifier = Modifier.size(64.dp),
                    )
                }

                IconButton(onClick = viewModel::next, modifier = Modifier.size(64.dp)) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next",
                        tint = OffWhite,
                        modifier = Modifier.size(44.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

internal fun formatDuration(millis: Long): String {
    val safe = millis.coerceAtLeast(0L)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(safe)
    val seconds = TimeUnit.MILLISECONDS.toSeconds(safe) % 60
    return "%02d:%02d".format(minutes, seconds)
}
