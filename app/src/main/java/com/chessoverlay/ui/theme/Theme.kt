package com.chessoverlay.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ColorScheme = darkColorScheme(
    primary = Color(0xFF6BCB9B),
    onPrimary = Color(0xFF06281A),
    background = Color(0xFF12151B),
    onBackground = Color(0xFFE6E9EF),
    surface = Color(0xFF1A1E26),
    onSurface = Color(0xFFE6E9EF),
    surfaceVariant = Color(0xFF242A34),
    onSurfaceVariant = Color(0xFF9AA3B2),
    outlineVariant = Color(0xFF2C323D),
    error = Color(0xFFFF6B6B),
)

@Composable
fun ChessOverlayTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ColorScheme, content = content)
}
