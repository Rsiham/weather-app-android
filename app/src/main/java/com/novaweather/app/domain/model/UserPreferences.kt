package com.novaweather.app.domain.model

enum class TemperatureUnit {
    CELSIUS,
    FAHRENHEIT
}

enum class AppLanguage {
    ENGLISH,
    FRENCH
}

enum class AppTheme {
    LIGHT,
    DARK
}

data class UserPreferences(
    val temperatureUnit: TemperatureUnit =
        TemperatureUnit.CELSIUS,
    val language: AppLanguage =
        AppLanguage.ENGLISH,
    val theme: AppTheme =
        AppTheme.DARK
)
