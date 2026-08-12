package com.example.whitenoise.data.model

import kotlinx.serialization.Serializable

/**
 * [uri] - unique id
 * [filePath] - needed for waveform extraction
 */
@Serializable
data class Song(
    val uri: String,
    val filePath: String?,
    val fullName: String,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val imageUrl: String = "",
    val waveform: List<Int>? = null,
    val color: Int = colorFromName(title),
)

fun colorFromName(name: String): Int {
    if (name.length <= 3) return 0xFFFF0000.toInt()
    val r = (name[3].code - 65) * 4
    val g = (name[2].code - 65) * 4
    val b = (name[1].code - 65) * 4
    return (0xFF shl 24) or ((r and 0xFF) shl 16) or ((g and 0xFF) shl 8) or (b and 0xFF)
}
