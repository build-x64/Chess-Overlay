package com.chessoverlay.ui.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.chessoverlay.overlay.OverlaySession
import com.chessoverlay.overlay.OverlayWindowController
import com.chessoverlay.ui.board.BoardArrow
import com.chessoverlay.ui.board.ChessBoard
import com.chessoverlay.ui.theme.ChessOverlayTheme
import com.chessoverlay.ui.theme.SuggestionColors

private val PanelShape = RoundedCornerShape(16.dp)

@Composable
fun OverlayScreen(
    session: OverlaySession,
    window: OverlayWindowController,
    onClose: () -> Unit,
) {
    ChessOverlayTheme {
        if (window.minimized) {
            MinimizedBubble(onDrag = window::dragBy, onRestore = window::restore)
        } else {
            ExpandedPanel(session, window, onClose)
        }
    }
}

@Composable
private fun ExpandedPanel(
    session: OverlaySession,
    window: OverlayWindowController,
    onClose: () -> Unit,
) {
    val game = session.game
    val suggestions by session.suggestions.collectAsState()
    val engineStatus by session.engineStatus.collectAsState()
    val suggestion = suggestions.firstOrNull { it.rank == session.rank }
    val arrow = suggestion?.let { BoardArrow(it.move, SuggestionColors.forRank(it.rank)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(PanelShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, PanelShape),
    ) {
        OverlayHeader(
            game = game,
            onDrag = window::dragBy,
            onMinimize = window::minimize,
            onClose = onClose,
        )
        ChessBoard(game = game, arrow = arrow, modifier = Modifier.fillMaxWidth())
        OverlayFooter(
            rank = session.rank,
            suggestion = suggestion,
            engineStatus = engineStatus,
            gameStatus = game.status,
            onRankSelect = session::selectRank,
            onResize = window::resizeBy,
        )
    }
}
