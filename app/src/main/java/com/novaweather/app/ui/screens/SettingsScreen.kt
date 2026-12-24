package com.novaweather.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.novaweather.app.R
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.novaweather.app.ui.theme.NovaTheme
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novaweather.app.domain.model.TemperatureUnit
import com.novaweather.app.domain.model.AppLanguage
import com.novaweather.app.domain.model.AppTheme
import com.novaweather.app.domain.model.TemperatureFormatter
import com.novaweather.app.ui.viewmodel.WeatherUiState

@Composable
fun SettingsScreen(
    state: WeatherUiState,
    onTemperatureUnitChange: (TemperatureUnit) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeChange: (AppTheme) -> Unit
) {

    val lavender = NovaTheme.colors.textSecondary

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        NovaTheme.colors.backgroundTop,
                        NovaTheme.colors.backgroundBottom
                    )
                )
            ),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                stringResource(R.string.nav_settings),
                color = NovaTheme.colors.textPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Text(
                stringResource(R.string.personalization),
                color = lavender,
                fontSize = 13.sp
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        NovaTheme.colors.card,
                        RoundedCornerShape(16.dp)
                    )
                    .padding(18.dp)
            ) {
                Text(
                    stringResource(R.string.temperature_unit),
                    color = NovaTheme.colors.textPrimary,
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
                                        stringResource(R.string.unit_celsius)
                                    else
                                        stringResource(R.string.unit_fahrenheit)
                                )
                            }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                Text(stringResource(R.string.preview), color = lavender)

                Text(
                    TemperatureFormatter.format(
                        10.0,
                        state.preferences.temperatureUnit
                    ),
                    color = NovaTheme.colors.highlight,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        state.preferencesError?.let { error ->
            item {
                Text(stringResource(error), color = NovaTheme.colors.error)
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        NovaTheme.colors.card,
                        RoundedCornerShape(16.dp)
                    )
                    .padding(18.dp)
            ) {
                Text(
                    stringResource(R.string.language),
                    color = NovaTheme.colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { language ->
                        FilterChip(
                            selected = state.preferences.language == language,
                            onClick = { onLanguageChange(language) },
                            label = {
                                Text(
                                    if (language == AppLanguage.ENGLISH)
                                        "English"
                                    else
                                        "Français"
                                )
                            }
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        NovaTheme.colors.card,
                        RoundedCornerShape(16.dp)
                    )
                    .padding(18.dp)
            ) {
                Text(
                    stringResource(R.string.appearance),
                    color = NovaTheme.colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    AppTheme.entries.forEach { theme ->
                        FilterChip(
                            selected =
                                state.preferences.theme == theme,
                            onClick = { onThemeChange(theme) },
                            label = {
                                Text(
                                    stringResource(
                                        if (theme == AppTheme.LIGHT)
                                            R.string.light_theme
                                        else
                                            R.string.dark_theme
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }

        item {
            Text(
                stringResource(R.string.privacy_title),
                color = lavender,
                fontSize = 13.sp
            )
        }

        item {
            PrivacyCard()
        }

        item {
            Text(
                stringResource(R.string.about),
                color = lavender,
                fontSize = 13.sp
            )
        }

        item {
            SettingsRow(stringResource(R.string.application), "NovaWeather")
        }

        item {
            SettingsRow(stringResource(R.string.version), "1.0")
        }

        item {
            SettingsRow(stringResource(R.string.weather_provider), "Open-Meteo")
        }

        item {
            Text(
                stringResource(R.string.slogan),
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
                NovaTheme.colors.card,
                RoundedCornerShape(16.dp)
            )
            .padding(18.dp)
    ) {
        Text(
            title,
            color = NovaTheme.colors.textPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        Spacer(Modifier.height(6.dp))

        Text(
            value,
            color = NovaTheme.colors.textSecondary,
            fontSize = 14.sp
        )
    }
}


@Composable
private fun PrivacyCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                NovaTheme.colors.card,
                RoundedCornerShape(16.dp)
            )
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PrivacyItem(
            "📍",
            stringResource(R.string.privacy_location_title),
            stringResource(R.string.privacy_location_text)
        )

        PrivacyItem(
            "💾",
            stringResource(R.string.privacy_storage_title),
            stringResource(R.string.privacy_storage_text)
        )

        PrivacyItem(
            "🌐",
            stringResource(R.string.privacy_provider_title),
            stringResource(R.string.privacy_provider_text)
        )

        PrivacyItem(
            "🔒",
            stringResource(R.string.privacy_security_title),
            stringResource(R.string.privacy_security_text)
        )

        PrivacyItem(
            "🗑️",
            stringResource(R.string.privacy_deletion_title),
            stringResource(R.string.privacy_deletion_text)
        )
    }
}

@Composable
private fun PrivacyItem(
    symbol: String,
    title: String,
    description: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(symbol, fontSize = 22.sp)

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                title,
                color = NovaTheme.colors.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Spacer(Modifier.height(4.dp))

            Text(
                description,
                color = NovaTheme.colors.textSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }
    }
}
