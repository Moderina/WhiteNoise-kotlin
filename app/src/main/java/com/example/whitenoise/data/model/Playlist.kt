package com.example.whitenoise.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Playlist(
    val id: String,
    val name: String,
    val color: Int,
    val songUris: List<String> = emptyList(),
)
