package com.example.whitenoise

import android.app.Application
import android.content.Context
import com.example.whitenoise.data.MusicRepository
import com.example.whitenoise.data.local.LibraryStore
import com.example.whitenoise.data.local.MediaStoreScanner
import com.example.whitenoise.data.local.WaveformExtractor
import com.example.whitenoise.data.remote.MusicBrainzApi
import com.example.whitenoise.data.remote.YouTubeApi
import com.example.whitenoise.playback.PlayerConnection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AppContainer(context: Context) {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val repository = MusicRepository(
        scanner = MediaStoreScanner(context),
        store = LibraryStore(context),
        waveformExtractor = WaveformExtractor(context),
        musicBrainzApi = MusicBrainzApi(),
        scope = appScope,
    )

    val youTubeApi = YouTubeApi()

    val streamServerApi = StreamServerApi()

    val playerConnection = PlayerConnection(context, appScope)
}

class WhiteNoiseApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
