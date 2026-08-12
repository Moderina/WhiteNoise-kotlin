package com.example.whitenoise

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.example.whitenoise.ui.WhiteNoiseApp
import com.example.whitenoise.ui.theme.WhiteNoiseTheme


class MainActivity : ComponentActivity() {

    private val audioPermission: String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            @Suppress("DEPRECATION")
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

    private val startupPermissions: Array<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(audioPermission, Manifest.permission.POST_NOTIFICATIONS)
        } else {
            arrayOf(audioPermission)
        }

    private var hasAudioPermission by mutableStateOf(false)

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
            hasAudioPermission = results[audioPermission] ?: isAudioPermissionGranted()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        hasAudioPermission = isAudioPermissionGranted()

        val container = (application as WhiteNoiseApplication).container

        setContent {
            WhiteNoiseTheme {
                WhiteNoiseApp(
                    container = container,
                    hasAudioPermission = hasAudioPermission,
                    onRequestPermission = { permissionLauncher.launch(startupPermissions) },
                )
            }
        }

        if (!hasAudioPermission) {
            permissionLauncher.launch(startupPermissions)
        }
    }

    override fun onResume() {
        super.onResume()
        hasAudioPermission = isAudioPermissionGranted()
    }

    private fun isAudioPermissionGranted(): Boolean =
        ContextCompat.checkSelfPermission(this, audioPermission) == PackageManager.PERMISSION_GRANTED
}
