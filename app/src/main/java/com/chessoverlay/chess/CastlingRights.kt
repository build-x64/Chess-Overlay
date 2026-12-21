package com.chessoverlay.chess

data class CastlingRights(
    val whiteKingside: Boolean,
    val whiteQueenside: Boolean,
    val blackKingside: Boolean,
    val blackQueenside: Boolean,
) {
    fun kingside(side: Side): Boolean = if (side == Side.White) whiteKingside else blackKingside

    fun queenside(side: Side): Boolean = if (side == Side.White) whiteQueenside else blackQueenside

    fun revoke(square: Square): CastlingRights = when (square.index) {
        0 -> copy(whiteQueenside = false)
        4 -> copy(whiteKingside = false, whiteQueenside = false)
        7 -> copy(whiteKingside = false)
        56 -> copy(blackQueenside = false)
        60 -> copy(blackKingside = false, blackQueenside = false)
        63 -> copy(blackKingside = false)
        else -> this
    }

    fun toFen(): String = buildString {
        if (whiteKingside) append('K')
        if (whiteQueenside) append('Q')
        if (blackKingside) append('k')
        if (blackQueenside) append('q')
    }.ifEmpty { "-" }

    companion object {
        val Full = CastlingRights(
            whiteKingside = true,
            whiteQueenside = true,
            blackKingside = true,
            blackQueenside = true,
        )
    }
}
