package com.chessoverlay.overlay

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.net.toUri

fun Context.canDrawOverlays(): Boolean = Settings.canDrawOverlays(this)

fun Context.overlayPermissionIntent(): Intent =
    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, "package:$packageName".toUri())
