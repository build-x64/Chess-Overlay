package com.chessoverlay.overlay

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.chessoverlay.chess.ChessGame
import com.chessoverlay.engine.UciEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class OverlaySession(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val engine = UciEngine(context.applicationContext)

    val game = ChessGame()
    val suggestions = engine.suggestions
    val engineStatus = engine.status

    var rank by mutableIntStateOf(1)
        private set

    fun selectRank(value: Int) {
        rank = value
    }

    fun start() {
        scope.launch {
            engine.start()
            snapshotFlow { game.position }.collect { position ->
                if (game.status.isOver) engine.halt() else engine.analyse(position.toFen())
            }
        }
    }

    fun close() {
        scope.cancel()
        engine.close()
    }
}
