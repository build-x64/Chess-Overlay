package com.chessoverlay.ui.overlay

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chessoverlay.chess.GameStatus
import com.chessoverlay.engine.EngineStatus
import com.chessoverlay.engine.Suggestion
import com.chessoverlay.overlay.OverlayMetrics
import com.chessoverlay.ui.theme.SuggestionColors

@Composable
fun OverlayFooter(
    rank: Int,
    suggestion: Suggestion?,
    engineStatus: EngineStatus,
    gameStatus: GameStatus,
    onRankSelect: (Int) -> Unit,
    onResize: (Float) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(OverlayMetrics.FooterHeight)
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        RankSelector(selected = rank, onSelect = onRankSelect)
        Text(
            text = summary(suggestion, engineStatus, gameStatus),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        ResizeHandle(onResize)
    }
}

@Composable
private fun RankSelector(selected: Int, onSelect: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        (1..3).forEach { rank ->
            val color = SuggestionColors.forRank(rank)
            val active = rank == selected
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (active) color else Color.Transparent)
                    .border(1.5.dp, color, CircleShape)
                    .clickable { onSelect(rank) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = rank.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (active) Color(0xFF10141A) else color,
                )
            }
        }
    }
}

@Composable
private fun ResizeHandle(onResize: (Float) -> Unit) {
    val tint = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(
        modifier = Modifier
            .size(32.dp)
            .pointerInput(Unit) {
                detectDragGestures { change, amount ->
                    change.consume()
                    onResize((amount.x + amount.y) / 2f)
                }
            },
    ) {
        val inset = 8.dp.toPx()
        val extent = size.width - inset
        listOf(0.35f, 0.65f, 0.95f).forEach { t ->
            drawLine(
                color = tint,
                start = Offset(extent * t, extent),
                end = Offset(extent, extent * t),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

private fun summary(suggestion: Suggestion?, engineStatus: EngineStatus, gameStatus: GameStatus): String = when {
    engineStatus == EngineStatus.Unavailable -> "Stockfish binary not found"
    gameStatus.isOver -> "Game over"
    suggestion != null ->
        "${suggestion.move.from.name} → ${suggestion.move.to.name}   ${suggestion.score.label}   d${suggestion.depth}"
    else -> "Analyzing…"
}
