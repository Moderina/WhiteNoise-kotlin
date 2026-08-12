package com.example.whitenoise.data.local

object TitleParser {

    data class Parsed(val title: String, val artist: String)

    fun parse(displayName: String): Parsed {
        var title = displayName.substringBeforeLast('.', displayName).trim()

        if (title.contains("[")) {
            title = title.substring(0, title.lastIndexOf("["))
        }

        var artist = title
        val dash = title.indexOf("-")
        if (dash >= 0) {
            artist = title.substring(0, dash)
            title = title.substring((dash + 2).coerceAtMost(title.length))
        }

        title = title.truncateAt("(Lyric").truncateAt("(Official")
        artist = artist.truncateAt("(Official")

        return Parsed(
            title = title.trim().ifEmpty { displayName },
            artist = artist.trim().ifEmpty { "Unknown" },
        )
    }

    private fun String.truncateAt(marker: String): String {
        val i = indexOf(marker)
        return if (i >= 0) substring(0, i) else this
    }
}
