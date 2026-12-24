package com.novaweather.app.data.repository

import com.google.gson.Gson
import com.novaweather.app.data.model.*
import com.novaweather.app.data.remote.GeocodingApi
import com.novaweather.app.data.remote.WeatherApi
import com.novaweather.app.domain.model.City
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException
import java.time.LocalDateTime

class WeatherForecastTest {

    private val city = City(
        id = 6077243L,
        name = "Montreal",
        latitude = 45.5017,
        longitude = -73.5673,
        country = "Canada",
        region = "Quebec"
    )

    private class FakeGeocodingApi : GeocodingApi {

        override suspend fun searchCities(
            name: String,
            count: Int,
            language: String,
            format: String
        ): GeocodingResponse {
            return GeocodingResponse()
        }
    }

    private class FakeWeatherApi : WeatherApi {

        var lastLatitude = 0.0
        var lastLongitude = 0.0
        var lastForecastDays = 0
        var shouldFail = false

        var response = Gson().fromJson(
            """{
                "timezone": "America/Toronto",
                "current": {
                    "time": "2026-12-24T10:00",
                    "temperature_2m": -3.5,
                    "relative_humidity_2m": 85,
                    "apparent_temperature": -7.0,
                    "weather_code": 71,
                    "wind_speed_10m": 12.5,
                    "is_day": 1
                },
                "daily": {
                    "time": ["2026-12-24", "2026-12-25"],
                    "weather_code": [71, 3],
                    "temperature_2m_max": [-1.0, 2.0],
                    "temperature_2m_min": [-8.0, -4.0],
                    "precipitation_probability_max": [80, 20]
                },
                "hourly": {
                    "time": [
                        "2026-12-24T09:00",
                        "2026-12-24T10:00",
                        "2026-12-24T11:00",
                        "2026-12-24T12:00"
                    ],
                    "temperature_2m": [-4.0, -3.5, -2.0, -1.0],
                    "weather_code": [71, 71, 3, 3],
                    "precipitation_probability": [80, 70, 20, 10],
                    "is_day": [1, 1, 1, 1]
                }
            }""",
            WeatherResponse::class.java
        )

        override suspend fun getWeather(
            latitude: Double,
            longitude: Double,
            current: String,
            daily: String,
            hourly: String,
            timezone: String,
            forecastDays: Int
        ): WeatherResponse {

            lastLatitude = latitude
            lastLongitude = longitude
            lastForecastDays = forecastDays

            if (shouldFail) {
                throw IOException("Network unavailable")
            }

            return response
        }
    }

    private val weatherApi = FakeWeatherApi()

    private val repository = WeatherRepository(
        FakeGeocodingApi(),
        weatherApi
    )

    @Test
    fun sendsCorrectCoordinates() = runTest {
        repository.getWeather(city)

        assertEquals(
            city.latitude,
            weatherApi.lastLatitude,
            0.0001
        )

        assertEquals(
            city.longitude,
            weatherApi.lastLongitude,
            0.0001
        )
    }

    @Test
    fun requestsSevenDayForecast() = runTest {
        repository.getWeather(city)

        assertEquals(7, weatherApi.lastForecastDays)
    }

    @Test
    fun mapsCurrentWeatherCorrectly() = runTest {
        val weather = repository.getWeather(city)

        assertEquals(city, weather.city)
        assertEquals(-3.5, weather.temperature, 0.001)
        assertEquals(-7.0, weather.feelsLike, 0.001)
        assertEquals(85, weather.humidity)
        assertEquals(12.5, weather.windSpeed, 0.001)
        assertEquals(71, weather.weatherCode)
        assertTrue(weather.isDay)
        assertEquals("America/Toronto", weather.timezone)
        assertEquals("2026-12-24T10:00", weather.updatedAt)
    }

    @Test
    fun mapsDailyForecastCorrectly() = runTest {
        val forecast = repository.getWeather(city).forecast

        assertEquals(2, forecast.size)

        val first = forecast.first()

        assertEquals("2026-12-24", first.date)
        assertEquals(71, first.weatherCode)
        assertEquals(-1.0, first.maxTemperature, 0.001)
        assertEquals(-8.0, first.minTemperature, 0.001)
        assertEquals(80, first.precipitationProbability)
    }

    @Test
    fun mapsHourlyForecastCorrectly() = runTest {
        val hourly = repository.getWeather(city).hourlyForecast

        assertEquals(3, hourly.size)

        val first = hourly.first()

        assertEquals("2026-12-24T10:00", first.time)
        assertEquals(-3.5, first.temperature, 0.001)
        assertEquals(71, first.weatherCode)
        assertEquals(70, first.precipitationProbability)
        assertTrue(first.isDay)
    }

    @Test
    fun excludesPastHours() = runTest {
        val hourly = repository.getWeather(city).hourlyForecast

        assertFalse(
            hourly.any { it.time == "2026-12-24T09:00" }
        )
    }

    @Test
    fun limitsHourlyForecastTo24Entries() = runTest {
        val start = LocalDateTime.parse(
            "2026-12-24T10:00"
        )

        weatherApi.response = weatherApi.response.copy(
            hourly = HourlyWeatherDto(
                time = List(48) {
                    start.plusHours(it.toLong()).toString()
                },
                temperature = List(48) { -3.0 },
                weatherCode = List(48) { 3 },
                precipitationProbability = List(48) { 10 },
                isDay = List(48) { 1 }
            )
        )

        val hourly = repository.getWeather(city).hourlyForecast

        assertEquals(24, hourly.size)
        assertEquals(start.toString(), hourly.first().time)
        assertEquals(
            start.plusHours(23).toString(),
            hourly.last().time
        )
    }

    @Test
    fun missingHourlyDataReturnsEmptyList() = runTest {
        weatherApi.response = weatherApi.response.copy(
            hourly = null
        )

        val weather = repository.getWeather(city)

        assertTrue(weather.hourlyForecast.isEmpty())
    }

    @Test
    fun skipsHourlyEntriesWithMissingTemperature() = runTest {
        val original = weatherApi.response.hourly!!

        weatherApi.response = weatherApi.response.copy(
            hourly = original.copy(
                temperature = listOf(
                    -4.0, null, -2.0, -1.0
                )
            )
        )

        val hourly = repository.getWeather(city).hourlyForecast

        assertEquals(2, hourly.size)
        assertEquals("2026-12-24T11:00", hourly.first().time)
    }

    @Test
    fun skipsHourlyEntriesWithMissingWeatherCode() = runTest {
        val original = weatherApi.response.hourly!!

        weatherApi.response = weatherApi.response.copy(
            hourly = original.copy(
                weatherCode = listOf(71, null, 3, 3)
            )
        )

        val hourly = repository.getWeather(city).hourlyForecast

        assertEquals(2, hourly.size)
    }

    @Test
    fun handlesMissingPrecipitationProbability() = runTest {
        val original = weatherApi.response.daily

        weatherApi.response = weatherApi.response.copy(
            daily = original.copy(
                precipitationProbability = emptyList()
            )
        )

        val forecast = repository.getWeather(city).forecast

        assertEquals(2, forecast.size)
        assertNull(forecast.first().precipitationProbability)
    }

    @Test
    fun weatherNetworkErrorIsPropagated() = runTest {
        weatherApi.shouldFail = true

        try {
            repository.getWeather(city)
            fail("Expected IOException")
        } catch (e: IOException) {
            assertEquals("Network unavailable", e.message)
        }
    }
}
