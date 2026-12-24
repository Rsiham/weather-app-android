package com.novaweather.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.novaweather.app.R
import com.novaweather.app.data.repository.*
import com.novaweather.app.domain.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.mockito.Mockito.*
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private lateinit var repository: WeatherRepository
    private lateinit var preferencesRepository: PreferencesRepository
    private lateinit var locationRepository: LocationRepository
    private lateinit var favoritesRepository: FavoritesRepository
    private lateinit var application: Application
    private lateinit var viewModel: WeatherViewModel

    private val montreal = City(
        6077243L,
        "Montreal",
        45.5017,
        -73.5673,
        "Canada",
        "Quebec"
    )

    private val casablanca = City(
        2553604L,
        "Casablanca",
        33.5731,
        -7.5898,
        "Morocco",
        "Casablanca-Settat"
    )

    private val weather = Weather(
        city = montreal,
        temperature = -3.5,
        feelsLike = -7.0,
        humidity = 85,
        windSpeed = 12.5,
        weatherCode = 71,
        isDay = true,
        timezone = "America/Toronto",
        updatedAt = "2026-12-24T10:00",
        forecast = emptyList()
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)

        application = mock(Application::class.java)
        repository = mock(WeatherRepository::class.java)

        preferencesRepository =
            mock(PreferencesRepository::class.java)

        locationRepository =
            mock(LocationRepository::class.java)

        favoritesRepository =
            mock(FavoritesRepository::class.java)

        `when`(preferencesRepository.preferences)
            .thenReturn(flowOf(UserPreferences()))

        `when`(favoritesRepository.favorites)
            .thenReturn(flowOf(emptyList<City>()))
    }

    private suspend fun createViewModel() {
        `when`(repository.getWeather(montreal))
            .thenReturn(weather)

        viewModel = WeatherViewModel(
            application,
            repository,
            preferencesRepository,
            locationRepository,
            favoritesRepository
        )
    }

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) {
            viewModel.viewModelScope.cancel()
        }

        Dispatchers.resetMain()
    }

    @Test
    fun initialStateIsLoading() = runTest(dispatcher) {
        createViewModel()

        assertTrue(viewModel.uiState.value.isLoading)
        assertEquals(
            montreal,
            viewModel.uiState.value.selectedCity
        )

        advanceUntilIdle()
    }

    @Test
    fun successfulWeatherLoadingUpdatesState() =
        runTest(dispatcher) {

            createViewModel()
            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertFalse(state.isLoading)
            assertNull(state.error)
            assertEquals(weather, state.weather)
        }

    @Test
    fun weatherFailureUpdatesErrorState() =
        runTest(dispatcher) {

            createViewModel()

            `when`(repository.getWeather(montreal))
                .thenThrow(
                    IllegalStateException("Network unavailable")
                )

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertFalse(state.isLoading)
            assertEquals(R.string.error_weather, state.error)
            assertNull(state.weather)
        }

    @Test
    fun shortSearchDoesNotCallRepository() =
        runTest(dispatcher) {

            createViewModel()
            advanceUntilIdle()

            viewModel.onSearchQueryChange("M")
            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.isSearching)
            assertTrue(viewModel.uiState.value.cities.isEmpty())

            verify(repository, never()).searchCities("M")
        }

    @Test
    fun searchWaitsForDebounce() =
        runTest(dispatcher) {

            createViewModel()
            advanceUntilIdle()

            `when`(repository.searchCities("Casa"))
                .thenReturn(listOf(casablanca))

            viewModel.onSearchQueryChange("Casa")

            assertTrue(viewModel.uiState.value.isSearching)

            advanceTimeBy(399)
            runCurrent()

            verify(repository, never()).searchCities("Casa")

            advanceTimeBy(1)
            runCurrent()

            verify(repository).searchCities("Casa")

            assertEquals(
                listOf(casablanca),
                viewModel.uiState.value.cities
            )

            assertFalse(viewModel.uiState.value.isSearching)
        }

    @Test
    fun newSearchCancelsPreviousDebounce() =
        runTest(dispatcher) {

            createViewModel()
            advanceUntilIdle()

            `when`(repository.searchCities("Casablanca"))
                .thenReturn(listOf(casablanca))

            viewModel.onSearchQueryChange("Ca")
            advanceTimeBy(200)

            viewModel.onSearchQueryChange("Casablanca")
            advanceUntilIdle()

            verify(repository, never()).searchCities("Ca")
            verify(repository).searchCities("Casablanca")

            assertEquals(
                listOf(casablanca),
                viewModel.uiState.value.cities
            )
        }

    @Test
    fun emptySearchResultsUpdateState() =
        runTest(dispatcher) {

            createViewModel()
            advanceUntilIdle()

            `when`(repository.searchCities("Unknown"))
                .thenReturn(emptyList())

            viewModel.onSearchQueryChange("Unknown")
            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertTrue(state.cities.isEmpty())
            assertFalse(state.isSearching)
            assertEquals(
                R.string.error_no_cities,
                state.searchError
            )
        }

    @Test
    fun searchFailureUpdatesErrorState() =
        runTest(dispatcher) {

            createViewModel()
            advanceUntilIdle()

            `when`(repository.searchCities("Montreal"))
                .thenThrow(
                    IllegalStateException("Network unavailable")
                )

            viewModel.onSearchQueryChange("Montreal")
            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertFalse(state.isSearching)
            assertEquals(
                R.string.error_search,
                state.searchError
            )
        }

    @Test
    fun refreshReloadsSelectedCity() =
        runTest(dispatcher) {

            createViewModel()
            advanceUntilIdle()

            viewModel.refresh()
            advanceUntilIdle()

            verify(repository, times(2)).getWeather(montreal)

            assertEquals(
                weather,
                viewModel.uiState.value.weather
            )
        }

    @Test
    fun selectingCityLoadsItsWeather() =
        runTest(dispatcher) {

            createViewModel()
            advanceUntilIdle()

            val newWeather = weather.copy(
                city = casablanca,
                temperature = 18.0
            )

            `when`(repository.getWeather(casablanca))
                .thenReturn(newWeather)

            viewModel.selectCity(casablanca)
            advanceUntilIdle()

            assertEquals(
                casablanca,
                viewModel.uiState.value.selectedCity
            )

            assertEquals(
                newWeather,
                viewModel.uiState.value.weather
            )
        }

    @Test
    fun preferencesAreLoaded() =
        runTest(dispatcher) {

            createViewModel()
            advanceUntilIdle()

            assertTrue(
                viewModel.uiState.value.preferencesLoaded
            )

            assertEquals(
                UserPreferences(),
                viewModel.uiState.value.preferences
            )
        }

    @Test
    fun locationPermissionDeniedUpdatesState() =
        runTest(dispatcher) {

            createViewModel()
            advanceUntilIdle()

            viewModel.onLocationPermissionDenied()

            assertFalse(viewModel.uiState.value.isLocating)

            assertEquals(
                R.string.error_permission,
                viewModel.uiState.value.locationError
            )
        }
}
