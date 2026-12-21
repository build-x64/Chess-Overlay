package com.chessoverlay.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlin.math.roundToInt

class OverlayWindowController(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner,
    private val savedStateOwner: SavedStateRegistryOwner,
) {
    private val windowManager = context.getSystemService(WindowManager::class.java)
    private val screen = context.resources.displayMetrics

    private val chrome = OverlayMetrics.HeaderHeight.toPx() + OverlayMetrics.FooterHeight.toPx()
    private val minWidth = OverlayMetrics.MinBoardWidth.toPx()
    private val maxWidth = minOf(screen.widthPixels, screen.heightPixels - chrome).coerceAtLeast(minWidth)
    private val bubble = OverlayMetrics.BubbleSize.toPx()

    private var boardWidth = (screen.widthPixels * INITIAL_WIDTH_RATIO).roundToInt().coerceIn(minWidth, maxWidth)
    private var view: ComposeView? = null

    private val params = WindowManager.LayoutParams(
        boardWidth,
        boardWidth + chrome,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT,
    ).apply {
        gravity = Gravity.TOP or Gravity.START
        x = (screen.widthPixels - boardWidth) / 2
        y = INITIAL_TOP
    }

    var minimized by mutableStateOf(false)
        private set

    fun show(content: @Composable () -> Unit) {
        val composeView = ComposeView(context).apply {
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(savedStateOwner)
            setContent(content)
        }
        view = composeView
        windowManager.addView(composeView, params)
    }

    fun dragBy(deltaX: Float, deltaY: Float) {
        params.x += deltaX.roundToInt()
        params.y += deltaY.roundToInt()
        commit()
    }

    fun resizeBy(delta: Float) {
        boardWidth = (boardWidth + delta).roundToInt().coerceIn(minWidth, maxWidth)
        commit()
    }

    fun minimize() {
        minimized = true
        commit()
    }

    fun restore() {
        minimized = false
        commit()
    }

    fun dismiss() {
        view?.let {
            windowManager.removeView(it)
            it.disposeComposition()
        }
        view = null
    }

    private fun commit() {
        val target = view ?: return
        params.width = if (minimized) bubble else boardWidth
        params.height = if (minimized) bubble else boardWidth + chrome
        params.x = params.x.coerceIn(0, (screen.widthPixels - params.width).coerceAtLeast(0))
        params.y = params.y.coerceIn(0, (screen.heightPixels - params.height).coerceAtLeast(0))
        windowManager.updateViewLayout(target, params)
    }

    private fun Dp.toPx(): Int = (value * screen.density).roundToInt()

    private companion object {
        const val INITIAL_WIDTH_RATIO = 0.82f
        const val INITIAL_TOP = 240
    }
}
