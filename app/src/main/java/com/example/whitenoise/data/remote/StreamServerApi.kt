package com.example.whitenoise.data.remote

import com.example.whitenoise.data.model.ServerSong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

class StreamServerApi {

    val isConfigured: Boolean get() = true

    suspend fun search(query: String): List<ServerSong> {
        if (query.isBlank()) return emptyList()

        return withContext(Dispatchers.IO) {
            val request = urlOf(base = "$BASE_URL/search", params = mapOf("query" to query))

            runCatching {
                Http.client.newCall(request).await().use { response ->
                    if (!response.isSuccessful) return@use emptyList()
                    val body = response.body?.string() ?: return@use emptyList()
                    val items = JSONArray(body)

                    buildList {
                        for (i in 0 until items.length()) {
                            val item = items.optJSONObject(i) ?: continue
                            add(
                                ServerSong(
                                    title = item.optString("title"),
                                    videoId = item.optString("videoId"),
                                    views = item.optString("views"),
                                    channel = item.optString("channel"),
                                )
                            )
                        }
                    }
                }
            }.getOrDefault(emptyList())
        }
    }

    fun streamUrl(videoId: String): String = "$BASE_URL/stream/$videoId"

    private companion object {
        const val BASE_URL = "http://192.168.100.24:5463"
    }
}