package com.example.whitenoise.data.remote

import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object Http {
    val client: OkHttpClient by lazy { OkHttpClient() }
}

/**
 * Bridges OkHttp's callback API to coroutines, cancelling the in-flight call when the
 * calling coroutine is cancelled.
 */
suspend fun Call.await(): Response = suspendCancellableCoroutine { cont ->
    enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            if (!cont.isCancelled) cont.resumeWithException(e)
        }

        override fun onResponse(call: Call, response: Response) {
            cont.resume(response)
        }
    })
    cont.invokeOnCancellation { runCatching { cancel() } }
}

internal fun urlOf(base: String, params: Map<String, String>): Request {
    val query = params.entries.joinToString("&") { (k, v) ->
        "$k=${java.net.URLEncoder.encode(v, "UTF-8")}"
    }
    return Request.Builder().url("$base?$query").get().build()
}
