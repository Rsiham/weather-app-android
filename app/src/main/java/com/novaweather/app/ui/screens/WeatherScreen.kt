package com.novaweather.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
    onSearch: (String) -> Unit,
    onSelectCity: (com.novaweather.app.domain.model.City) -> Unit,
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

        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearch,
                placeholder = {
                    Text("Search a city...", color = Lavender)
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Lavender,
                    unfocusedBorderColor = Lavender.copy(alpha = 0.5f),
                    cursorColor = Color.White
                )
            )
        }

        if (state.isSearching) {
            item {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = Lavender
                )
            }
        }

        state.searchError?.let { error ->
            item {
                Text(error, color = Lavender)
            }
        }

        items(state.cities, key = { it.id }) { city ->
            Card(
                onClick = { onSelectCity(city) },
                colors = CardDefaults.cardColors(
                    containerColor = Panel
                )
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        city.name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        listOfNotNull(city.region, city.country)
                            .joinToString(", "),
                        color = Lavender
                    )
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
                    "7-day forecast",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            items(weather.forecast, key = { it.date }) { day ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Panel, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        java.time.LocalDate.parse(day.date)
                            .format(
                                java.time.format.DateTimeFormatter
                                    .ofPattern("EEE, MMM d", java.util.Locale.ENGLISH)
                            ),
                        modifier = Modifier.weight(1f),
                        color = Color.White,
                        fontSize = 13.sp
                    )

                    Text(
                        weatherSymbol(day.weatherCode),
                        fontSize = 23.sp
                    )

                    Spacer(Modifier.width(16.dp))

                    Text(
                        "${day.minTemperature.roundToInt()}°",
                        color = Lavender
                    )

                    Spacer(Modifier.width(12.dp))

                    Text(
                        "${day.maxTemperature.roundToInt()}°",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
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
