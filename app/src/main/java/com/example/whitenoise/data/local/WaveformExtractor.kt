package com.example.whitenoise.data.local

import android.content.Context
import linc.com.amplituda.Amplituda
import linc.com.amplituda.Compress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WaveformExtractor(context: Context) {

    private val amplituda = Amplituda(context.applicationContext)

    suspend fun extract(filePath: String?): List<Int>? = withContext(Dispatchers.IO) {
        if (filePath.isNullOrBlank()) return@withContext null
        runCatching {
            amplituda.processAudio(filePath, Compress.withParams(Compress.AVERAGE, 1))
                .get()
                .amplitudesAsList()
                .map { it }
        }.getOrNull()?.takeIf { it.isNotEmpty() }
    }
}
