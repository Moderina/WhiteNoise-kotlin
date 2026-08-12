package com.example.whitenoise.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request
import org.json.JSONObject

/**
 * cover art through MusicBrainz + the Cover Art Archive
 */
class MusicBrainzApi {

    val isConfigured: Boolean get() = true

    private var cachedQueryKey: String? = null
    private var cachedReleaseIds: List<String> = emptyList()

    private val rateLimiter = Mutex()
    private var lastSearchAtMs = 0L

    suspend fun findCoverArt(title: String, artist: String, index: Int = 0): String? =
        withContext(Dispatchers.IO) {
            val key = "$title|$artist"
            val releaseIds = if (key == cachedQueryKey) {
                cachedReleaseIds
            } else {
                searchReleaseIds(title, artist).also {
                    cachedQueryKey = key
                    cachedReleaseIds = it
                }
            }
            if (releaseIds.isEmpty()) return@withContext null

            for (offset in releaseIds.indices) {
                val id = releaseIds[(index + offset) % releaseIds.size]
                val url = "https://coverartarchive.org/release/$id/front"
                if (hasCoverArt(url)) return@withContext url
            }
            null
        }

    private suspend fun searchReleaseIds(title: String, artist: String): List<String> {
        throttle()

        val query = "recording:\"${title.sanitizeForLucene()}\" AND artist:\"${artist.sanitizeForLucene()}\""
        val url = "https://musicbrainz.org/ws/2/recording".toHttpUrl().newBuilder()
            .addQueryParameter("query", query)
            .addQueryParameter("fmt", "json")
            .addQueryParameter("limit", "5")
            .build()

        val request = Request.Builder().url(url).header("User-Agent", USER_AGENT).build()

        return runCatching {
            Http.client.newCall(request).await().use { response ->
                if (!response.isSuccessful) return@use emptyList()
                val body = response.body?.string() ?: return@use emptyList()
                val recordings = JSONObject(body).optJSONArray("recordings") ?: return@use emptyList()

                buildList {
                    for (i in 0 until recordings.length()) {
                        val releases = recordings.optJSONObject(i)?.optJSONArray("releases") ?: continue
                        for (j in 0 until releases.length()) {
                            releases.optJSONObject(j)?.optString("id")?.takeIf { it.isNotBlank() }
                                ?.let { add(it) }
                        }
                    }
                }.distinct()
            }
        }.getOrDefault(emptyList())
    }

    private suspend fun hasCoverArt(frontUrl: String): Boolean {
        val request = Request.Builder().url(frontUrl).head().header("User-Agent", USER_AGENT).build()
        return runCatching {
            Http.client.newCall(request).await().use { it.isSuccessful }
        }.getOrDefault(false)
    }

    private suspend fun throttle() {
        rateLimiter.withLock {
            val wait = MIN_SEARCH_INTERVAL_MS - (System.currentTimeMillis() - lastSearchAtMs)
            if (wait > 0) delay(wait)
            lastSearchAtMs = System.currentTimeMillis()
        }
    }

    private fun String.sanitizeForLucene(): String = replace("\"", "")

    private companion object {
        const val MIN_SEARCH_INTERVAL_MS = 1100L

        const val USER_AGENT = "WhiteNoise/1.0 (https://github.com/Moderina/WhiteNoise)"
    }
}
