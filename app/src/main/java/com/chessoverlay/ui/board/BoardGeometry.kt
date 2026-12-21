package com.chessoverlay.ui.board

import androidx.compose.ui.geometry.Offset
import com.chessoverlay.chess.Square

internal class BoardGeometry(val cell: Float, val flipped: Boolean) {

    fun column(square: Square): Int = if (flipped) 7 - square.file else square.file

    fun row(square: Square): Int = if (flipped) square.rank else 7 - square.rank

    fun topLeft(square: Square): Offset = Offset(column(square) * cell, row(square) * cell)

    fun center(square: Square): Offset = topLeft(square) + Offset(cell / 2f, cell / 2f)

    fun squareAt(point: Offset): Square? {
        val column = (point.x / cell).toInt()
        val row = (point.y / cell).toInt()
        if (column !in 0..7 || row !in 0..7) return null
        return if (flipped) Square.of(7 - column, row) else Square.of(column, 7 - row)
    }
}
