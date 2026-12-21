package com.chessoverlay.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.ServiceInfo
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.lifecycle.LifecycleService
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import com.chessoverlay.MainActivity
import com.chessoverlay.R
import com.chessoverlay.ui.overlay.OverlayScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class OverlayService : LifecycleService(), SavedStateRegistryOwner {

    private val savedStateController = SavedStateRegistryController.create(this)
    private var session: OverlaySession? = null
    private var window: OverlayWindowController? = null

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateController.savedStateRegistry

    override fun onCreate() {
        savedStateController.performAttach()
        savedStateController.performRestore(null)
        super.onCreate()
        startInForeground()
        if (!canDrawOverlays()) {
            stopSelf()
            return
        }
        val newSession = OverlaySession(this).also { it.start() }
        val newWindow = OverlayWindowController(this, this, this)
        newWindow.show { OverlayScreen(newSession, newWindow, onClose = { stopSelf() }) }
        session = newSession
        window = newWindow
        mutableRunning.value = true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        if (intent?.action == ACTION_STOP) stopSelf()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        window?.dismiss()
        session?.close()
        window = null
        session = null
        mutableRunning.value = false
        super.onDestroy()
    }

    private fun startInForeground() {
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            buildNotification(),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
        )
    }

    private fun buildNotification(): Notification {
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Chess overlay", NotificationManager.IMPORTANCE_LOW),
        )
        val stop = PendingIntent.getService(
            this,
            0,
            Intent(this, OverlayService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Chess overlay is running")
            .setContentText("Floating board with Stockfish analysis")
            .setContentIntent(open)
            .addAction(0, "Close", stop)
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "chess_overlay"
        private const val NOTIFICATION_ID = 1
        private const val ACTION_STOP = "com.chessoverlay.action.STOP"

        private val mutableRunning = MutableStateFlow(false)
        val running: StateFlow<Boolean> = mutableRunning.asStateFlow()
    }
}
