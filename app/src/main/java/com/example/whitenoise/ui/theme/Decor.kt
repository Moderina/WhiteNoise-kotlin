package com.example.whitenoise.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val GradientStart = Color(0xFFFF00FF)
private val GradientEnd = Color(0xFF00FFFF)

private fun Color.multipliedBy(tint: Color?): Color = when (tint) {
    null -> this
    else -> Color(
        red = red * tint.red,
        green = green * tint.green,
        blue = blue * tint.blue,
        alpha = tint.alpha,
    )
}

private fun DrawScope.sweep(size: Size, tint: Color?): Brush = Brush.linearGradient(
    colors = listOf(GradientStart.multipliedBy(tint), GradientEnd.multipliedBy(tint)),
    start = Offset(0f, size.height),
    end = Offset(size.width, 0f),
)

fun Modifier.gradientBg(cornerRadius: Dp = 12.dp, tint: Color? = null): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .drawBehind { drawRect(sweep(size, tint)) }
    

fun Modifier.glowForeground(
    cornerRadius: Dp = 12.dp,
    tint: Color,
    strokeWidth: Dp = 2.dp,
): Modifier = drawWithContent {

    drawContent()

    val radius = CornerRadius(cornerRadius.toPx())
    val brush = sweep(size, tint)

    drawRoundRect(brush = brush, cornerRadius = radius)
    drawRoundRect(
        brush = brush,
        cornerRadius = radius,
        style = Stroke(width = strokeWidth.toPx()),
        alpha = 1f,
    )
}
