package com.chessoverlay.chess

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class ChessGame {
    var position by mutableStateOf(Position.initial())
        private set
    var selected by mutableStateOf<Square?>(null)
        private set
    var lastMove by mutableStateOf<Move?>(null)
        private set
    var flipped by mutableStateOf(false)
        private set

    private val legalMoves by derivedStateOf { position.legalMoves() }

    val status: GameStatus by derivedStateOf { position.status(legalMoves) }

    val targets: Set<Square> by derivedStateOf {
        val from = selected
        if (from == null) emptySet() else legalMoves.filter { it.from == from }.map { it.to }.toSet()
    }

    val checkedKing: Square? by derivedStateOf {
        if (status == GameStatus.Check || status == GameStatus.Checkmate) {
            position.kingSquare(position.turn)
        } else {
            null
        }
    }

    fun onSquareTapped(square: Square) {
        val from = selected
        val move = from?.let { origin ->
            legalMoves.firstOrNull {
                it.from == origin && it.to == square &&
                    (it.promotion == null || it.promotion == PieceType.Queen)
            }
        }
        when {
            move != null -> {
                position = position.play(move)
                lastMove = move
                selected = null
            }
            position[square]?.side == position.turn && square != from -> selected = square
            else -> selected = null
        }
    }

    fun flip() {
        flipped = !flipped
    }

    fun reset() {
        position = Position.initial()
        selected = null
        lastMove = null
    }
}
