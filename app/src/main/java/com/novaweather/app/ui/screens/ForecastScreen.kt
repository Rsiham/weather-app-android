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
import com.novaweather.app.ui.components.HourlyForecastChart
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.novaweather.app.domain.model.TemperatureFormatter

@Composable
fun ForecastScreen(
    state: WeatherUiState,
    onRefresh: () -> Unit
) {
    val lavender = Color(0xFFE9D5FF)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF21133D),
                        Color(0xFF6842A9)
                    )
                )
            ),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                "Forecast",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (state.isLoading) {
            item {
                CircularProgressIndicator(color = lavender)
            }
        }

        state.error?.let { error ->
            item {
                Text(error, color = Color.White)
                TextButton(onClick = onRefresh) {
                    Text("Try again", color = lavender)
                }
            }
        }

        state.weather?.let { weather ->

            item {
                HourlyForecastChart(
                    forecast = weather.hourlyForecast,
                    temperatureUnit = state.preferences.temperatureUnit
                )
            }

            item {
                Text(
                    weather.city.name,
                    color = Color.White,
                    fontSize = 22.sp
                )

                Text(
                    "7-day forecast",
                    color = lavender
                )
            }

            items(weather.forecast, key = { it.date }) { day ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color.White.copy(alpha = 0.12f),
                            RoundedCornerShape(18.dp)
                        )
                        .padding(16.dp)
                ) {
                    Text(
                        LocalDate.parse(day.date).format(
                            DateTimeFormatter.ofPattern(
                                "EEEE, MMM d",
                                Locale.ENGLISH
                            )
                        ),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        WeatherCondition.description(day.weatherCode),
                        color = lavender
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Min " + TemperatureFormatter.format(day.minTemperature, state.preferences.temperatureUnit),
                            color = lavender
                        )

                        Text(
                            "Max " + TemperatureFormatter.format(day.maxTemperature, state.preferences.temperatureUnit),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item {
                Text(
                    "Weather data provided by Open-Meteo",
                    color = lavender,
                    fontSize = 11.sp
                )
            }
        }
    }
}
