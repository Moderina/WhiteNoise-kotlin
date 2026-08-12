package com.example.whitenoise.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun WaveformSeekbar(
    amplitudes: List<Int>?,
    progress: Float,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
    playedColor: Color = Color(0xFFA3EF00),
    unplayedColor: Color = Color(0xFF8165E8),
    barWidth: Dp = 3.dp,
    barGap: Dp = 2.dp,
    height: Dp = 90.dp,
) {
    var dragProgress by remember { mutableStateOf<Float?>(null) }

    val shown = dragProgress ?: progress

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (size.width > 0) onSeek((offset.x / size.width).coerceIn(0f, 1f))
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        if (size.width > 0) dragProgress = (offset.x / size.width).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        dragProgress?.let(onSeek)
                        dragProgress = null
                    },
                    onDragCancel = { dragProgress = null },
                ) { change, _ ->
                    if (size.width > 0) {
                        dragProgress = (change.position.x / size.width).coerceIn(0f, 1f)
                    }
                }
            },
    ) {
        val barWidthPx = barWidth.toPx()
        val stepPx = barWidthPx + barGap.toPx()
        val barCount = max(1, (size.width / stepPx).toInt())
        val playedBars = (barCount * shown).roundToInt()

        val samples = amplitudes?.takeIf { it.isNotEmpty() }
        val maxAmplitude = samples?.maxOrNull()?.takeIf { it > 0 } ?: 1

        for (i in 0 until barCount) {
            val amplitude = if (samples == null) {
                0.04f
            } else {
                val index = (i.toFloat() / barCount * samples.size).toInt().coerceIn(samples.indices)
                (samples[index].toFloat() / maxAmplitude).coerceIn(0.02f, 1f)
            }

            val barHeight = size.height * amplitude
            val x = i * stepPx
            val top = (size.height - barHeight) / 2f

            drawRect(
                color = if (i <= playedBars) playedColor else unplayedColor,
                topLeft = Offset(x, top),
                size = Size(barWidthPx, barHeight),
            )
        }
    }
}
