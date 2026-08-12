package com.example.whitenoise.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.whitenoise.R
import com.example.whitenoise.data.model.Song
import com.example.whitenoise.ui.theme.CircleMagenta
import com.example.whitenoise.ui.theme.Orange
import com.example.whitenoise.ui.theme.Pink
import com.example.whitenoise.ui.theme.PinkDim
import com.example.whitenoise.ui.theme.gradientBg
import com.example.whitenoise.ui.theme.glowForeground

private val RowCorner = 12.dp
private val RowTint = Color(0x5DFD00E8)
private val RowGlow = Color(0x44B100FD)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SongRow(
    song: Song,
    isPlaying: Boolean,
    actionsVisible: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRename: () -> Unit,
    onRecolour: () -> Unit,
    onAddToPlaylist: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(76.dp)
            .padding(horizontal = 6.dp, vertical = 6.dp)
            .gradientBg(cornerRadius = RowCorner, tint = RowTint)
            .glowForeground(cornerRadius = RowCorner, tint = RowGlow)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.circle),
                    contentDescription = null,
                    tint = CircleMagenta,
                    modifier = Modifier.fillMaxSize(),
                )
                Icon(
                    painter = painterResource(R.drawable.music_filled),
                    contentDescription = null,
                    tint = Color(song.color),
                    modifier = Modifier.size(28.dp),
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Pink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isPlaying) Orange else PinkDim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            AnimatedVisibility(
                visible = actionsVisible,
                enter = fadeIn() + expandHorizontally(),
                exit = fadeOut() + shrinkHorizontally(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onRecolour, modifier = Modifier.size(36.dp)) {
                        Icon(
                            painter = painterResource(R.drawable.color_change),
                            contentDescription = "Change colour",
                            tint = Orange,
                        )
                    }
                    IconButton(onClick = onRename, modifier = Modifier.size(36.dp)) {
                        Icon(
                            painter = painterResource(R.drawable.name_change),
                            contentDescription = "Rename",
                            tint = Orange,
                        )
                    }
                    IconButton(onClick = onAddToPlaylist, modifier = Modifier.size(36.dp)) {
                        Icon(
                            painter = painterResource(R.drawable.playlist_add),
                            contentDescription = "Add to playlist",
                            tint = Orange,
                        )
                    }
                }
            }
        }
    }
}
