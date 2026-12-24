package com.novaweather.app.ui.theme

import androidx.compose.ui.graphics.Color

data class WeatherPalette(
    val top: Color,
    val bottom: Color,
    val accent: Color
)

object WeatherPaletteProvider {

    fun getPalette(
        weatherCode: Int,
        isDay: Boolean
    ): WeatherPalette {

        return when {

            weatherCode in 95..99 ->
                WeatherPalette(
                    Color(0xFF242039),
                    Color(0xFF52466E),
                    Color(0xFFFFD166)
                )

            weatherCode in 71..77 ||
            weatherCode in 85..86 ->
                WeatherPalette(
                    Color(0xFF536C99),
                    Color(0xFF526A8C),
                    Color.White
                )

            weatherCode in 51..67 ||
            weatherCode in 80..82 ->
                WeatherPalette(
                    Color(0xFF243449),
                    Color(0xFF60758D),
                    Color(0xFFD6E6FF)
                )

            !isDay ->
                WeatherPalette(
                    Color(0xFF21133D),
                    Color(0xFF6842A9),
                    Color(0xFFE9D5FF)
                )

            weatherCode in 0..1 ->
                WeatherPalette(
                    Color(0xFF3877C4),
                    Color(0xFF356A9F),
                    Color(0xFFFFD166)
                )

            else ->
                WeatherPalette(
                    Color(0xFF46546D),
                    Color(0xFF59677D),
                    Color(0xFFFFFFFF)
                )
        }
    }
}
