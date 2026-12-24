package com.novaweather.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novaweather.app.domain.model.WeatherCondition
import com.novaweather.app.ui.viewmodel.WeatherUiState
import kotlin.math.roundToInt

private val Lavender = Color(0xFFE9D5FF)
private val Panel = Color.White.copy(alpha = 0.12f)

@Composable
fun WeatherScreen(
    state: WeatherUiState,
    onRefresh: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF241344), Color(0xFF6842AD))
                )
            )
            .safeDrawingPadding(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "NovaWeather",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                TextButton(onClick = onRefresh) {
                    Text("Refresh", color = Lavender)
                }
            }
        }

        if (state.isLoading) {
            item {
                Box(
                    Modifier.fillMaxWidth().padding(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Lavender)
                }
            }
        }

        state.error?.let { error ->
            item {
                Column {
                    Text(error, color = Color.White)
                    Button(onClick = onRefresh) {
                        Text("Try again")
                    }
                }
            }
        }

        state.weather?.let { weather ->
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF8055CF),
                                    Color(0xFF543491)
                                )
                            ),
                            RoundedCornerShape(24.dp)
                        )
                        .padding(24.dp)
                ) {
                    Text(
                        weather.city.name,
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        listOfNotNull(
                            weather.city.region,
                            weather.city.country
                        ).joinToString(", "),
                        color = Lavender
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${weather.temperature.roundToInt()}°",
                            fontSize = 76.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Light
                        )

                        Text(
                            weatherSymbol(weather.weatherCode, weather.isDay),
                            fontSize = 52.sp
                        )
                    }

                    Text(
                        WeatherCondition.description(weather.weatherCode),
                        color = Color.White,
                        fontSize = 19.sp
                    )

                    Text(
                        "Feels like ${weather.feelsLike.roundToInt()}°C",
                        color = Lavender
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WeatherMetric(
                        "Humidity",
                        "${weather.humidity}%",
                        Modifier.weight(1f)
                    )

                    WeatherMetric(
                        "Wind speed",
                        "${weather.windSpeed.roundToInt()} km/h",
                        Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(
                    "Weather data provided by Open-Meteo",
                    color = Lavender,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun WeatherMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Panel, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(label, color = Lavender, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            value,
            color = Color.White,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun weatherSymbol(
    code: Int,
    isDay: Boolean = true
): String = when (code) {
    0, 1 -> if (isDay) "☀️" else "🌙"
    2 -> if (isDay) "⛅" else "☁️"
    3 -> "☁️"
    45, 48 -> "🌫️"
    71, 73, 75, 77, 85, 86 -> "❄️"
    95, 96, 99 -> "⛈️"
    51, 53, 55, 56, 57,
    61, 63, 65, 66, 67,
    80, 81, 82 -> "🌧️"
    else -> "🌡️"
}
