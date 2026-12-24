package com.novaweather.app.ui.navigation

enum class Screen(
    val route: String,
    val label: String,
    val symbol: String
) {
    HOME("home", "Home", "⌂"),
    FORECAST("forecast", "Forecast", "☀"),
    CITIES("cities", "Cities", "◎"),
    SETTINGS("settings", "Settings", "⚙")
}
