package com.chessoverlay.ui.board

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import com.chessoverlay.chess.ChessGame
import com.chessoverlay.chess.Move
import com.chessoverlay.chess.Position
import com.chessoverlay.chess.Side
import com.chessoverlay.chess.Square
import com.chessoverlay.ui.theme.BoardPalette

data class BoardArrow(val move: Move, val color: Color)

@Composable
fun ChessBoard(
    game: ChessGame,
    arrow: BoardArrow?,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .pointerInput(game) {
                detectTapGestures { offset ->
                    BoardGeometry(size.width / 8f, game.flipped)
                        .squareAt(offset)
                        ?.let { game.onSquareTapped(it) }
                }
            },
    ) {
        val geometry = BoardGeometry(size.width / 8f, game.flipped)
        drawSquares(geometry)
        drawHighlights(game, geometry)
        drawCoordinates(measurer, geometry)
        drawPieces(game.position, measurer, geometry)
        arrow?.let { drawArrow(it, geometry) }
    }
}

private fun isDark(square: Square): Boolean = (square.file + square.rank) % 2 == 0

private fun DrawScope.drawSquares(geometry: BoardGeometry) {
    Square.all.forEach { square ->
        drawRect(
            color = if (isDark(square)) BoardPalette.DarkSquare else BoardPalette.LightSquare,
            topLeft = geometry.topLeft(square),
            size = Size(geometry.cell, geometry.cell),
        )
    }
}

private fun DrawScope.drawHighlights(game: ChessGame, geometry: BoardGeometry) {
    val cell = Size(geometry.cell, geometry.cell)
    game.lastMove?.let { move ->
        listOf(move.from, move.to).forEach {
            drawRect(BoardPalette.LastMove, geometry.topLeft(it), cell)
        }
    }
    game.selected?.let { drawRect(BoardPalette.Selected, geometry.topLeft(it), cell) }
    game.checkedKing?.let {
        val center = geometry.center(it)
        val radius = geometry.cell * 0.5f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(BoardPalette.CheckGlow, Color.Transparent),
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
        )
    }
    game.targets.forEach { target ->
        val center = geometry.center(target)
        if (game.position[target] != null) {
            drawCircle(
                color = BoardPalette.Target,
                radius = geometry.cell * 0.44f,
                center = center,
                style = Stroke(width = geometry.cell * 0.08f),
            )
        } else {
            drawCircle(BoardPalette.Target, radius = geometry.cell * 0.16f, center = center)
        }
    }
}

private fun DrawScope.drawCoordinates(measurer: TextMeasurer, geometry: BoardGeometry) {
    val style = TextStyle(fontSize = (geometry.cell * 0.17f).toSp(), fontWeight = FontWeight.SemiBold)
    val inset = geometry.cell * 0.06f
    Square.all.forEach { square ->
        val tone = if (isDark(square)) BoardPalette.LightSquare else BoardPalette.DarkSquare
        val origin = geometry.topLeft(square)
        if (geometry.row(square) == 7) {
            val layout = measurer.measure(('a' + square.file).toString(), style)
            val offset = Offset(
                geometry.cell - layout.size.width - inset,
                geometry.cell - layout.size.height - inset / 2f,
            )
            drawText(layout, tone, origin + offset)
        }
        if (geometry.column(square) == 0) {
            val layout = measurer.measure((square.rank + 1).toString(), style)
            drawText(layout, tone, origin + Offset(inset, inset / 2f))
        }
    }
}

private fun DrawScope.drawPieces(position: Position, measurer: TextMeasurer, geometry: BoardGeometry) {
    val style = TextStyle(fontSize = (geometry.cell * 0.8f).toSp())
    val outline = Stroke(width = geometry.cell * 0.05f, join = StrokeJoin.Round)
    Square.all.forEach { square ->
        val piece = position[square] ?: return@forEach
        val layout = measurer.measure(piece.type.glyph, style)
        val origin = geometry.center(square) - Offset(layout.size.width / 2f, layout.size.height / 2f)
        val isWhite = piece.side == Side.White
        drawText(
            textLayoutResult = layout,
            color = if (isWhite) BoardPalette.WhiteOutline else BoardPalette.BlackOutline,
            topLeft = origin,
            drawStyle = outline,
        )
        drawText(
            textLayoutResult = layout,
            color = if (isWhite) BoardPalette.WhitePiece else BoardPalette.BlackPiece,
            topLeft = origin,
        )
    }
}

private fun DrawScope.drawArrow(arrow: BoardArrow, geometry: BoardGeometry) {
    val start = geometry.center(arrow.move.from)
    val tip = geometry.center(arrow.move.to)
    val delta = tip - start
    val length = delta.getDistance()
    if (length == 0f) return

    val direction = delta / length
    val normal = Offset(-direction.y, direction.x)
    val color = arrow.color.copy(alpha = 0.88f)
    val headLength = geometry.cell * 0.46f
    val headHalfWidth = geometry.cell * 0.3f
    val shaftEnd = tip - direction * headLength

    drawLine(
        color = color,
        start = start,
        end = shaftEnd,
        strokeWidth = geometry.cell * 0.17f,
        cap = StrokeCap.Round,
    )
    val head = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(shaftEnd.x + normal.x * headHalfWidth, shaftEnd.y + normal.y * headHalfWidth)
        lineTo(shaftEnd.x - normal.x * headHalfWidth, shaftEnd.y - normal.y * headHalfWidth)
        close()
    }
    drawPath(head, color)
}
