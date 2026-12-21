package com.chessoverlay.chess

data class Move(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
) {
    val uci: String get() = from.name + to.name + (promotion?.symbol ?: "")

    companion object {
        fun parse(text: String): Move? {
            if (text.length !in 4..5) return null
            val from = Square.parse(text.substring(0, 2)) ?: return null
            val to = Square.parse(text.substring(2, 4)) ?: return null
            val promotion = text.getOrNull(4)?.let { PieceType.fromSymbol(it) ?: return null }
            return Move(from, to, promotion)
        }
    }
}
