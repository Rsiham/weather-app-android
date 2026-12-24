package com.novaweather.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class NovaColors(
    val isDark: Boolean,
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val card: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val highlight: Color,
    val error: Color,
    val navigation: Color,
    val navigationIndicator: Color,
    val chartLine: Color,
    val chartGrid: Color
)

val DarkNovaColors = NovaColors(
    isDark = true,
    backgroundTop = Color(0xFF21133D),
    backgroundBottom = Color(0xFF6842A9),
    card = Color.White.copy(alpha = 0.12f),
    textPrimary = Color.White,
    textSecondary = Color(0xFFE9D5FF),
    accent = Color(0xFF6842A9),
    highlight = Color(0xFFFFD166),
    error = Color(0xFFFFB4AB),
    navigation = Color(0xFF21133D),
    navigationIndicator = Color(0xFF6842A9),
    chartLine = Color(0xFFC4A5FF),
    chartGrid = Color.White.copy(alpha = 0.12f)
)

val LightNovaColors = NovaColors(
    isDark = false,
    backgroundTop = Color(0xFFF8F5FF),
    backgroundBottom = Color(0xFFE9D5FF),
    card = Color.White.copy(alpha = 0.85f),
    textPrimary = Color(0xFF21133D),
    textSecondary = Color(0xFF594477),
    accent = Color(0xFF6842A9),
    highlight = Color(0xFF946200),
    error = Color(0xFFB3261E),
    navigation = Color(0xFFF8F5FF),
    navigationIndicator = Color(0xFFE9D5FF),
    chartLine = Color(0xFF6842A9),
    chartGrid = Color(0xFF6842A9).copy(alpha = 0.15f)
)

val LocalNovaColors =
    staticCompositionLocalOf { DarkNovaColors }

object NovaTheme {
    val colors: NovaColors
        @Composable
        get() = LocalNovaColors.current
}
