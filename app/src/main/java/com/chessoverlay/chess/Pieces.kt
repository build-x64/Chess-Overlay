package com.chessoverlay.chess

enum class Side {
    White,
    Black;

    val opposite: Side get() = if (this == White) Black else White
    val pawnStep: Int get() = if (this == White) 1 else -1
    val homeRank: Int get() = if (this == White) 0 else 7
    val pawnStartRank: Int get() = if (this == White) 1 else 6
    val promotionRank: Int get() = if (this == White) 7 else 0
}

enum class PieceType(val symbol: Char, val glyph: String) {
    Pawn('p', "\u265F\uFE0E"),
    Knight('n', "\u265E\uFE0E"),
    Bishop('b', "\u265D\uFE0E"),
    Rook('r', "\u265C\uFE0E"),
    Queen('q', "\u265B\uFE0E"),
    King('k', "\u265A\uFE0E");

    companion object {
        fun fromSymbol(symbol: Char): PieceType? =
            entries.firstOrNull { it.symbol == symbol.lowercaseChar() }
    }
}

data class Piece(val type: PieceType, val side: Side) {
    val fenChar: Char
        get() = if (side == Side.White) type.symbol.uppercaseChar() else type.symbol
}
