package com.novaweather.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.novaweather.app.R
import androidx.compose.runtime.getValue
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.novaweather.app.ui.theme.NovaTheme
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novaweather.app.ui.components.localizedWeatherCondition
import com.novaweather.app.ui.viewmodel.WeatherUiState
import com.novaweather.app.ui.theme.WeatherPaletteProvider
import kotlin.math.roundToInt
import com.novaweather.app.domain.model.TemperatureFormatter

private val Lavender: Color
    @Composable
    get() = NovaTheme.colors.textSecondary
private val Panel: Color
    @Composable
    get() = NovaTheme.colors.card

@Composable
fun WeatherScreen(
    state: WeatherUiState,
    onRefresh: () -> Unit,
    onUseLocation: () -> Unit
) {
    val palette = WeatherPaletteProvider.getPalette(
        weatherCode = state.weather?.weatherCode ?: 0,
        isDay = state.weather?.isDay ?: false,
        darkTheme = NovaTheme.colors.isDark
    )

    val animatedTop by animateColorAsState(
        targetValue = palette.top,
        animationSpec = tween(durationMillis = 800),
        label = "weatherTop"
    )

    val animatedBottom by animateColorAsState(
        targetValue = palette.bottom,
        animationSpec = tween(durationMillis = 800),
        label = "weatherBottom"
    )

    val animatedAccent by animateColorAsState(
        targetValue = palette.accent,
        animationSpec = tween(durationMillis = 800),
        label = "weatherAccent"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        animatedTop,
                        animatedBottom
                    )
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
                    color = NovaTheme.colors.textPrimary,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                TextButton(onClick = onRefresh) {
                    Text(stringResource(R.string.refresh), color = animatedAccent)
                }
            }
        }

        item {
            Button(
                onClick = onUseLocation,
                enabled = !state.isLocating,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NovaTheme.colors.accent,
                    contentColor = Color.White
                )
            ) {
                if (state.isLocating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = NovaTheme.colors.textPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.finding_location))
                } else {
                    Text(stringResource(R.string.use_location))
                }
            }
        }

        state.locationError?.let { error ->
            item {
                Text(
                    stringResource(error),
                    color = NovaTheme.colors.error,
                    fontSize = 13.sp
                )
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
                    Text(stringResource(error), color = NovaTheme.colors.textPrimary)
                    Button(onClick = onRefresh) {
                        Text(stringResource(R.string.try_again))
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
                                    animatedTop,
                                    animatedTop.copy(alpha = 0.85f)
                                )
                            ),
                            RoundedCornerShape(24.dp)
                        )
                        .padding(24.dp)
                ) {
                    Text(
                        weather.city.name,
                        color = NovaTheme.colors.textPrimary,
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
                            TemperatureFormatter.format(
                                weather.temperature,
                                state.preferences.temperatureUnit
                            ),
                            fontSize = 76.sp,
                            color = NovaTheme.colors.textPrimary,
                            fontWeight = FontWeight.Light
                        )

                        Text(
                            weatherSymbol(weather.weatherCode, weather.isDay),
                            fontSize = 52.sp
                        )
                    }

                    Text(
                        localizedWeatherCondition(weather.weatherCode),
                        color = NovaTheme.colors.textPrimary,
                        fontSize = 19.sp
                    )

                    Text(
                        stringResource(R.string.feels_like, TemperatureFormatter.format(weather.feelsLike, state.preferences.temperatureUnit)),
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
                        stringResource(R.string.humidity),
                        "${weather.humidity}%",
                        Modifier.weight(1f)
                    )

                    WeatherMetric(
                        stringResource(R.string.wind_speed),
                        "${weather.windSpeed.roundToInt()} km/h",
                        Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(
                    stringResource(R.string.weather_provider_credit),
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
            color = NovaTheme.colors.textPrimary,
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
