package com.novaweather.app.ui.viewmodel

import com.novaweather.app.domain.model.City
import com.novaweather.app.domain.model.Weather
import com.novaweather.app.domain.model.UserPreferences

data class WeatherUiState(
    val searchQuery: String = "",
    val cities: List<City> = emptyList(),
    val selectedCity: City? = null,
    val weather: Weather? = null,
    val isLoading: Boolean = false,
    val isSearching: Boolean = false,
    val error: Int? = null,
    val searchError: Int? = null,
    val favorites: List<City> = emptyList(),
    val favoritesLoading: Boolean = true,
    val favoritesError: Int? = null,
    val isLocating: Boolean = false,
    val locationError: Int? = null,
    val preferences: UserPreferences = UserPreferences(),
    val preferencesError: Int? = null,
    val preferencesLoaded: Boolean = false
)
