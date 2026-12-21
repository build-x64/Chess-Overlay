package com.chessoverlay.ui.theme

import androidx.compose.ui.graphics.Color

object BoardPalette {
    val LightSquare = Color(0xFFEEEED2)
    val DarkSquare = Color(0xFF769656)
    val LastMove = Color(0x66F2E94E)
    val Selected = Color(0x99F2E94E)
    val Target = Color(0x47000000)
    val CheckGlow = Color(0xFFE53935)
    val WhitePiece = Color(0xFFFFFFFF)
    val WhiteOutline = Color(0xFF1B1B1B)
    val BlackPiece = Color(0xFF202020)
    val BlackOutline = Color(0xFFD6D6D6)
}

object SuggestionColors {
    private val colors = listOf(Color(0xFF43D17A), Color(0xFFFFB300), Color(0xFF42A5F5))

    fun forRank(rank: Int): Color = colors[(rank - 1).coerceIn(0, colors.lastIndex)]
}
