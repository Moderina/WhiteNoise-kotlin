package com.example.whitenoise.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.whitenoise.R

val RetroFontFamily = FontFamily(Font(R.font.retro, FontWeight.Normal))

private fun retro(size: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = RetroFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
)

val WhiteNoiseTypography = Typography(
    displayLarge = retro(34),
    headlineMedium = retro(26),
    titleLarge = retro(20),
    titleMedium = retro(18),
    bodyLarge = retro(16),
    bodyMedium = retro(14),
    labelLarge = retro(14),
    labelSmall = retro(12),
)
