package com.novaweather.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFC4A5FF),
    onPrimary = Color(0xFF21133D),
    primaryContainer = Color(0xFF6842A9),
    onPrimaryContainer = Color.White,
    secondaryContainer = Color(0xFF6842A9),
    onSecondaryContainer = Color.White,
    background = Color(0xFF21133D),
    onBackground = Color.White,
    surface = Color(0xFF30204D),
    onSurface = Color.White,
    error = Color(0xFFFFB4AB)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6842A9),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE9D5FF),
    onPrimaryContainer = Color(0xFF21133D),
    secondaryContainer = Color(0xFFE9D5FF),
    onSecondaryContainer = Color(0xFF21133D),
    background = Color(0xFFF8F5FF),
    onBackground = Color(0xFF21133D),
    surface = Color.White,
    onSurface = Color(0xFF21133D),
    error = Color(0xFFB3261E)
)

@Composable
fun NovaWeatherTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme)
        DarkNovaColors
    else
        LightNovaColors

    val colorScheme = if (darkTheme)
        DarkColorScheme
    else
        LightColorScheme

    CompositionLocalProvider(
        LocalNovaColors provides colors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
