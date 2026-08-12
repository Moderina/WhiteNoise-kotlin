package com.example.whitenoise.data.remote

import com.example.whitenoise.BuildConfig
import com.example.whitenoise.data.model.YtSong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Searches YouTube for tracks that aren't in the local library. */
class YouTubeApi {

    val isConfigured: Boolean get() = BuildConfig.YOUTUBE_API_KEY.isNotBlank()

    suspend fun search(query: String): List<YtSong> {
        if (!isConfigured || query.isBlank()) return emptyList()

        return withContext(Dispatchers.IO) {
            val request = urlOf(
                base = "https://www.googleapis.com/youtube/v3/search",
                params = mapOf(
                    "part" to "snippet",
                    "type" to "video",
                    "maxResults" to "25",
                    "q" to query,
                    "key" to BuildConfig.YOUTUBE_API_KEY,
                ),
            )

            runCatching {
                Http.client.newCall(request).await().use { response ->
                    if (!response.isSuccessful) return@use emptyList()
                    val body = response.body?.string() ?: return@use emptyList()
                    val items = JSONObject(body).optJSONArray("items") ?: return@use emptyList()

                    buildList {
                        for (i in 0 until items.length()) {
                            val item = items.optJSONObject(i) ?: continue
                            val videoId = item.optJSONObject("id")?.optString("videoId").orEmpty()
                            if (videoId.isBlank()) continue
                            val snippet = item.optJSONObject("snippet") ?: continue

                            add(
                                YtSong(
                                    videoId = videoId,
                                    title = snippet.optString("title"),
                                    artist = snippet.optString("channelTitle"),
                                    thumbnailUrl = snippet.optJSONObject("thumbnails")
                                        ?.optJSONObject("medium")
                                        ?.optString("url")
                                        .orEmpty(),
                                )
                            )
                        }
                    }
                }
            }.getOrDefault(emptyList())
        }
    }
}
