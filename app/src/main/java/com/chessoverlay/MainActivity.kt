package com.chessoverlay

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.chessoverlay.overlay.OverlayService
import com.chessoverlay.overlay.canDrawOverlays
import com.chessoverlay.overlay.overlayPermissionIntent
import com.chessoverlay.ui.main.MainScreen
import com.chessoverlay.ui.theme.ChessOverlayTheme

class MainActivity : ComponentActivity() {

    private var overlayGranted by mutableStateOf(false)

    private val notificationRequest =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermission()
        setContent {
            ChessOverlayTheme {
                val running by OverlayService.running.collectAsState()
                MainScreen(
                    hasPermission = overlayGranted,
                    running = running,
                    onGrantPermission = ::requestOverlayPermission,
                    onToggleOverlay = ::toggleOverlay,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        overlayGranted = canDrawOverlays()
    }

    private fun requestNotificationPermission() {
        val needed = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (needed) notificationRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun requestOverlayPermission() {
        startActivity(overlayPermissionIntent())
    }

    private fun toggleOverlay() {
        val intent = Intent(this, OverlayService::class.java)
        if (OverlayService.running.value) {
            stopService(intent)
        } else {
            ContextCompat.startForegroundService(this, intent)
        }
    }
}
