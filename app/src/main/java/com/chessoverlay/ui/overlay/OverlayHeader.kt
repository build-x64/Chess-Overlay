package com.chessoverlay.ui.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chessoverlay.chess.ChessGame
import com.chessoverlay.chess.GameStatus
import com.chessoverlay.chess.Side
import com.chessoverlay.overlay.OverlayMetrics

@Composable
fun OverlayHeader(
    game: ChessGame,
    onDrag: (Float, Float) -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(OverlayMetrics.HeaderHeight)
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .pointerInput(Unit) {
                    detectDragGestures { change, amount ->
                        change.consume()
                        onDrag(amount.x, amount.y)
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TurnIndicator(game.position.turn)
            Text(
                text = statusLabel(game),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        HeaderButton(Icons.Rounded.SwapVert, "Flip board", game::flip)
        HeaderButton(Icons.Rounded.Refresh, "Reset game", game::reset)
        HeaderButton(Icons.Rounded.Remove, "Minimize", onMinimize)
        HeaderButton(Icons.Rounded.Close, "Close", onClose)
    }
}

@Composable
private fun TurnIndicator(turn: Side) {
    Box(
        modifier = Modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(if (turn == Side.White) Color.White else Color(0xFF0B0D10))
            .border(1.dp, Color(0xFF6B7280), CircleShape),
    )
}

@Composable
private fun HeaderButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(32.dp)) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun statusLabel(game: ChessGame): String {
    val turn = game.position.turn
    return when (game.status) {
        GameStatus.Ongoing -> "${turn.name} to move"
        GameStatus.Check -> "${turn.name} in check"
        GameStatus.Checkmate -> "Checkmate · ${turn.opposite.name} wins"
        GameStatus.Stalemate -> "Stalemate"
    }
}
