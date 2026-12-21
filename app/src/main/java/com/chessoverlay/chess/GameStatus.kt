package com.chessoverlay.chess

enum class GameStatus {
    Ongoing,
    Check,
    Checkmate,
    Stalemate;

    val isOver: Boolean get() = this == Checkmate || this == Stalemate
}
