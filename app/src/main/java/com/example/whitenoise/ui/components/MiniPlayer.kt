package com.example.whitenoise.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.whitenoise.R
import com.example.whitenoise.data.model.Song
import com.example.whitenoise.ui.theme.Blue
import com.example.whitenoise.ui.theme.BlueTrack
import com.example.whitenoise.ui.theme.Pink
import com.example.whitenoise.ui.theme.glowForeground

private val MiniShape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)

@Composable
fun MiniPlayer(
    song: Song,
    isPlaying: Boolean,
    progress: Float,
    onExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(MiniShape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF3A0B4E), Color(0xFF17081F))
                )
            )
            .glowForeground(cornerRadius = 14.dp, tint = Color(0x4CF000FF))
            .clickable(onClick = onExpand),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = song.imageUrl.ifBlank { null },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.song_color),
                error = painterResource(R.drawable.song_color),
                fallback = painterResource(R.drawable.song_color),
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(6.dp)),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            ) {
                TypewriterText(
                    text = song.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
                TypewriterText(
                    text = song.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                )
                LinearProgressIndicator(
                    progress = { progress },
                    color = Blue,
                    trackColor = BlueTrack,
                    drawStopIndicator = {},
                    gapSize = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                )
            }

            IconButton(onClick = onTogglePlayPause) {
                Icon(
                    painter = painterResource(
                        if (isPlaying) R.drawable.pause_icon else R.drawable.play_icon
                    ),
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Pink,
                    modifier = Modifier.size(34.dp),
                )
            }
        }
    }
}
