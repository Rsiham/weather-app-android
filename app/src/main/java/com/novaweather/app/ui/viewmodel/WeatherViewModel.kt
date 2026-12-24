package com.novaweather.app.ui.viewmodel

import android.app.Application
import com.novaweather.app.R
import com.novaweather.app.data.repository.PreferencesRepository
import com.novaweather.app.domain.model.TemperatureUnit
import com.novaweather.app.domain.model.AppLanguage
import com.novaweather.app.domain.model.AppTheme
import androidx.lifecycle.AndroidViewModel
import com.novaweather.app.data.local.NovaWeatherDatabase
import com.novaweather.app.data.repository.FavoritesRepository
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import androidx.lifecycle.viewModelScope
import com.novaweather.app.data.repository.WeatherRepository
import com.novaweather.app.data.repository.LocationRepository
import com.novaweather.app.domain.model.City
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WeatherViewModel(
    application: Application,
    private val repository: WeatherRepository,
    private val preferencesRepository: PreferencesRepository,
    private val locationRepository: LocationRepository,
    private val favoritesRepository: FavoritesRepository
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application = application,
        repository = WeatherRepository(),
        preferencesRepository = PreferencesRepository(application),
        locationRepository = LocationRepository(application),
        favoritesRepository = FavoritesRepository(
            NovaWeatherDatabase.getInstance(application)
                .favoriteCityDao()
        )
    )

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var weatherJob: Job? = null
    private var locationJob: Job? = null

    init {
        observeFavorites()
        observePreferences()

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

    private fun observePreferences() {
        viewModelScope.launch {
            preferencesRepository.preferences
                .catch { error ->
                    if (error is CancellationException) throw error

                    _uiState.update {
                        it.copy(
                            preferencesError =
                                R.string.error_preferences_load
                        )
                    }
                }
                .collect { preferences ->
                    _uiState.update {
                        it.copy(
                            preferences = preferences,
                            preferencesLoaded = true
                        )
                    }
                }
        }
    }

    fun setTheme(theme: AppTheme) {
        viewModelScope.launch {
            try {
                preferencesRepository.setTheme(theme)

                _uiState.update {
                    it.copy(preferencesError = null)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        preferencesError =
                            R.string.error_preferences_save
                    )
                }
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            try {
                preferencesRepository.setLanguage(language)

                _uiState.update {
                    it.copy(preferencesError = null)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        preferencesError =
                            R.string.error_preferences_save
                    )
                }
            }
        }
    }

    fun setTemperatureUnit(unit: TemperatureUnit) {
        viewModelScope.launch {
            try {
                preferencesRepository.setTemperatureUnit(unit)

                _uiState.update {
                    it.copy(preferencesError = null)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        preferencesError =
                            R.string.error_preferences_save
                    )
                }
            }
        }
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            favoritesRepository.favorites
                .catch { error ->
                    if (error is CancellationException) throw error

                    _uiState.update {
                        it.copy(
                            favoritesLoading = false,
                            favoritesError = R.string.error_favorites_load
                        )
                    }
                }
                .collect { cities ->
                    _uiState.update {
                        it.copy(
                            favorites = cities,
                            favoritesLoading = false,
                            favoritesError = null
                        )
                    }
                }
        }
    }

    fun setFavorite(city: City, isFavorite: Boolean) {
        if (city.id == -1L) return

        viewModelScope.launch {
            try {
                if (isFavorite) {
                    favoritesRepository.addFavorite(city)
                } else {
                    favoritesRepository.removeFavorite(city.id)
                }

                _uiState.update {
                    it.copy(favoritesError = null)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        favoritesError = R.string.error_favorites_save
                    )
                }
            }
        }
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
                            R.string.error_no_cities else null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSearching = false,
                        searchError = R.string.error_search
                    )
                }
            }
        }
    }

    fun useCurrentLocation() {
        locationJob?.cancel()

        _uiState.update {
            it.copy(
                isLocating = true,
                locationError = null
            )
        }

        locationJob = viewModelScope.launch {
            try {
                val city = locationRepository.getCurrentCity()

                locationJob = null
                selectCity(city)

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLocating = false,
                        locationError =
                            R.string.error_location
                    )
                }
            }
        }
    }

    fun onLocationPermissionDenied() {
        _uiState.update {
            it.copy(
                isLocating = false,
                locationError =
                    R.string.error_permission
            )
        }
    }

    fun selectCity(city: City) {
        locationJob?.cancel()
        locationJob = null

        searchJob?.cancel()

        _uiState.update {
            it.copy(
                selectedCity = city,
                isLocating = false,
                locationError = null,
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
                        error = R.string.error_weather
                    )
                }
            }
        }
    }
}
