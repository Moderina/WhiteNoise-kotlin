package com.example.whitenoise.data.local

import kotlinx.serialization.Serializable

@Serializable
data class SongOverride(
    val title: String? = null,
    val artist: String? = null,
    val imageUrl: String? = null,
    val color: Int? = null,
    val waveform: List<Int>? = null,
)
