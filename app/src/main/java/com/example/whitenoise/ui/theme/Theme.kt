package com.example.whitenoise.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val WhiteNoiseColorScheme = darkColorScheme(
    primary = Primary,
    onPrimary = OffWhite,
    secondary = Pink,
    onSecondary = Background,
    tertiary = Pink,
    background = Background,
    onBackground = OffWhite,
    surface = BackgroundDeep,
    onSurface = OffWhite,
    surfaceVariant = BackgroundLight,
    onSurfaceVariant = FakeWhite,
    error = YoutubeRed,
)

@Composable
fun WhiteNoiseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WhiteNoiseColorScheme,
        typography = WhiteNoiseTypography,
        content = content,
    )
}
