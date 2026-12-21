package com.chessoverlay.engine

import com.chessoverlay.chess.Move
import java.util.Locale
import kotlin.math.abs

data class Score(val value: Int, val isMate: Boolean) {
    val label: String
        get() = when {
            !isMate -> String.format(Locale.US, "%+.2f", value / 100f)
            value < 0 -> "-M${abs(value)}"
            else -> "M$value"
        }
}

data class Suggestion(
    val rank: Int,
    val move: Move,
    val score: Score,
    val depth: Int,
)

enum class EngineStatus {
    Starting,
    Ready,
    Unavailable,
}
