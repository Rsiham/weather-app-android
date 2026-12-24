package com.novaweather.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novaweather.app.domain.model.TemperatureUnit
import com.novaweather.app.domain.model.TemperatureFormatter
import com.novaweather.app.ui.viewmodel.WeatherUiState

@Composable
fun SettingsScreen(
    state: WeatherUiState,
    onTemperatureUnitChange: (TemperatureUnit) -> Unit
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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Settings",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Text(
                "PERSONALIZATION",
                color = lavender,
                fontSize = 13.sp
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color.White.copy(alpha = 0.12f),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(18.dp)
            ) {
                Text(
                    "Temperature unit",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    TemperatureUnit.entries.forEach { unit ->
                        FilterChip(
                            selected =
                                state.preferences.temperatureUnit == unit,
                            onClick = {
                                onTemperatureUnitChange(unit)
                            },
                            label = {
                                Text(
                                    if (unit == TemperatureUnit.CELSIUS)
                                        "Celsius °C"
                                    else
                                        "Fahrenheit °F"
                                )
                            }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                Text("Preview", color = lavender)

                Text(
                    TemperatureFormatter.format(
                        10.0,
                        state.preferences.temperatureUnit
                    ),
                    color = Color(0xFFFFD166),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        state.preferencesError?.let { error ->
            item {
                Text(error, color = Color(0xFFFFB4AB))
            }
        }

        item {
            SettingsRow("Language", "English")
        }

        item {
            SettingsRow("Appearance", "Dark")
        }

        item {
            Text(
                "ABOUT",
                color = lavender,
                fontSize = 13.sp
            )
        }

        item {
            SettingsRow("Application", "NovaWeather")
        }

        item {
            SettingsRow("Version", "1.0")
        }

        item {
            SettingsRow("Weather provider", "Open-Meteo")
        }

        item {
            Text(
                "Your sky. Your day.",
                color = lavender,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun SettingsRow(
    title: String,
    value: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color.White.copy(alpha = 0.12f),
                RoundedCornerShape(16.dp)
            )
            .padding(18.dp)
    ) {
        Text(
            title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        Spacer(Modifier.height(6.dp))

        Text(
            value,
            color = Color(0xFFE9D5FF),
            fontSize = 14.sp
        )
    }
}
