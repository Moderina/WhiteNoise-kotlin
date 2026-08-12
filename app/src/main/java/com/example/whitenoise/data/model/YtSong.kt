package com.example.whitenoise.data.model

import kotlinx.serialization.Serializable

@Serializable
data class YtSong(
    val videoId: String,
    val title: String,
    val artist: String,
    val thumbnailUrl: String,
)
