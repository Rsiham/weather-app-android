package com.novaweather.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novaweather.app.data.repository.WeatherRepository
import com.novaweather.app.domain.model.City
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WeatherViewModel(
    private val repository: WeatherRepository = WeatherRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var weatherJob: Job? = null

    init {
        selectCity(
            City(
                id = 6077243L,
                name = "Montreal",
                latitude = 45.5017,
                longitude = -73.5673,
                country = "Canada",
                region = "Quebec"
            )
        )
    }

    fun onSearchQueryChange(query: String) {
        searchJob?.cancel()

        _uiState.update {
            it.copy(
                searchQuery = query,
                cities = emptyList(),
                searchError = null,
                isSearching = query.trim().length >= 2
            )
        }

        if (query.trim().length < 2) return

        searchJob = viewModelScope.launch {
            delay(400)

            try {
                val cities = repository.searchCities(query)

                _uiState.update {
                    it.copy(
                        cities = cities,
                        isSearching = false,
                        searchError = if (cities.isEmpty())
                            "No cities found" else null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSearching = false,
                        searchError = "Unable to search cities. Try again."
                    )
                }
            }
        }
    }

    fun selectCity(city: City) {
        searchJob?.cancel()

        _uiState.update {
            it.copy(
                selectedCity = city,
                searchQuery = "",
                cities = emptyList(),
                isSearching = false,
                searchError = null,
                weather = null
            )
        }

        loadWeather(city)
    }

    fun refresh() {
        _uiState.value.selectedCity?.let {
            loadWeather(it)
        }
    }

    private fun loadWeather(city: City) {
        weatherJob?.cancel()

        _uiState.update {
            it.copy(isLoading = true, error = null)
        }

        weatherJob = viewModelScope.launch {
            try {
                val weather = repository.getWeather(city)

                _uiState.update {
                    it.copy(
                        weather = weather,
                        isLoading = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Unable to load weather. Please try again."
                    )
                }
            }
        }
    }
}
