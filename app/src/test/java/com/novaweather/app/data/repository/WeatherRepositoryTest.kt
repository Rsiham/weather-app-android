package com.novaweather.app.data.repository

import com.google.gson.Gson
import com.novaweather.app.data.model.GeocodingResponse
import com.novaweather.app.data.model.WeatherResponse
import com.novaweather.app.data.remote.GeocodingApi
import com.novaweather.app.data.remote.WeatherApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class WeatherRepositoryTest {

    private class FakeGeocodingApi : GeocodingApi {

        var calls = 0
        var lastQuery = ""
        var shouldFail = false

        var response = Gson().fromJson(
            """{
                "results": [
                    {
                        "id": 6077243,
                        "name": "Montreal",
                        "latitude": 45.5017,
                        "longitude": -73.5673,
                        "country": "Canada",
                        "admin1": "Quebec"
                    }
                ]
            }""",
            GeocodingResponse::class.java
        )

        override suspend fun searchCities(
            name: String,
            count: Int,
            language: String,
            format: String
        ): GeocodingResponse {
            calls++
            lastQuery = name

            if (shouldFail) {
                throw IOException("Network unavailable")
            }

            return response
        }
    }

    private class FakeWeatherApi : WeatherApi {

        override suspend fun getWeather(
            latitude: Double,
            longitude: Double,
            current: String,
            daily: String,
            hourly: String,
            timezone: String,
            forecastDays: Int
        ): WeatherResponse {
            error("Weather API not configured")
        }
    }

    private val geocodingApi = FakeGeocodingApi()

    private val repository = WeatherRepository(
        geocodingApi,
        FakeWeatherApi()
    )

    @Test
    fun shortQueryDoesNotCallApi() = runTest {
        val cities = repository.searchCities("M")

        assertTrue(cities.isEmpty())
        assertEquals(0, geocodingApi.calls)
    }

    @Test
    fun blankQueryDoesNotCallApi() = runTest {
        val cities = repository.searchCities("   ")

        assertTrue(cities.isEmpty())
        assertEquals(0, geocodingApi.calls)
    }

    @Test
    fun searchQueryIsTrimmed() = runTest {
        repository.searchCities("  Montreal  ")

        assertEquals("Montreal", geocodingApi.lastQuery)
        assertEquals(1, geocodingApi.calls)
    }

    @Test
    fun mapsApiResponseToDomainCity() = runTest {
        val cities = repository.searchCities("Montreal")

        assertEquals(1, cities.size)

        val city = cities.first()

        assertEquals(6077243L, city.id)
        assertEquals("Montreal", city.name)
        assertEquals("Canada", city.country)
        assertEquals("Quebec", city.region)
        assertEquals(45.5017, city.latitude, 0.0001)
        assertEquals(-73.5673, city.longitude, 0.0001)
    }

    @Test
    fun emptyResultsReturnEmptyList() = runTest {
        geocodingApi.response = Gson().fromJson(
            """{"results": []}""",
            GeocodingResponse::class.java
        )

        assertTrue(
            repository.searchCities("Unknown").isEmpty()
        )
    }

    @Test
    fun missingResultsReturnEmptyList() = runTest {
        geocodingApi.response = Gson().fromJson(
            "{}",
            GeocodingResponse::class.java
        )

        assertTrue(
            repository.searchCities("Unknown").isEmpty()
        )
    }

    @Test
    fun networkErrorIsPropagated() = runTest {
        geocodingApi.shouldFail = true

        try {
            repository.searchCities("Montreal")
            fail("Expected IOException")
        } catch (e: IOException) {
            assertEquals(
                "Network unavailable",
                e.message
            )
        }
    }
}
