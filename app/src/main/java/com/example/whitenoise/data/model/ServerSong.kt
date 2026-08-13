package com.example.whitenoise.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ServerSong(
    val title: String,
    val videoId: String,
    val views: String,
    val channel: String,
)