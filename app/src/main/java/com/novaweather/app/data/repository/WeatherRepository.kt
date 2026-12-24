package com.novaweather.app.data.repository

import com.novaweather.app.data.remote.GeocodingApi
import com.novaweather.app.data.remote.WeatherApi
import com.novaweather.app.data.remote.RetrofitClient
import com.novaweather.app.domain.model.City
import com.novaweather.app.domain.model.Weather
import com.novaweather.app.domain.model.DailyForecast
import com.novaweather.app.domain.model.HourlyForecast
import java.time.LocalDateTime

class WeatherRepository(
    private val geocodingApi: GeocodingApi =
        RetrofitClient.geocodingApi,
    private val weatherApi: WeatherApi =
        RetrofitClient.weatherApi
) {

    suspend fun searchCities(query: String): List<City> {
        if (query.trim().length < 2) return emptyList()

        return geocodingApi.searchCities(query.trim())
            .results.orEmpty()
            .map { dto ->
                City(
                    id = dto.id,
                    name = dto.name,
                    latitude = dto.latitude,
                    longitude = dto.longitude,
                    country = dto.country,
                    region = dto.admin1
                )
            }
    }

    suspend fun getWeather(city: City): Weather {
        val response = weatherApi.getWeather(
            latitude = city.latitude,
            longitude = city.longitude
        )

        val current = response.current
        val daily = response.daily

        val forecast = daily.time.mapIndexed { index, date ->
            DailyForecast(
                date = date,
                weatherCode = daily.weatherCode[index],
                maxTemperature = daily.maxTemperature[index],
                minTemperature = daily.minTemperature[index],
                precipitationProbability =
                    daily.precipitationProbability.getOrNull(index)
            )
        }

        val currentTime = LocalDateTime.parse(current.time)

        val hourlyForecast = response.hourly?.let { hourly ->
            hourly.time.mapIndexedNotNull { index, time ->
                val dateTime = LocalDateTime.parse(time)

                if (dateTime.isBefore(currentTime)) {
                    return@mapIndexedNotNull null
                }

                val temperature = hourly.temperature.getOrNull(index)
                    ?: return@mapIndexedNotNull null

                val weatherCode = hourly.weatherCode.getOrNull(index)
                    ?: return@mapIndexedNotNull null

                HourlyForecast(
                    time = time,
                    temperature = temperature,
                    weatherCode = weatherCode,
                    precipitationProbability =
                        hourly.precipitationProbability.getOrNull(index),
                    isDay = hourly.isDay.getOrNull(index) == 1
                )
            }.take(24)
        }.orEmpty()

        return Weather(
            city = city,
            temperature = current.temperature,
            feelsLike = current.feelsLike,
            humidity = current.humidity,
            windSpeed = current.windSpeed,
            weatherCode = current.weatherCode,
            isDay = current.isDay == 1,
            timezone = response.timezone,
            updatedAt = current.time,
            forecast = forecast,
            hourlyForecast = hourlyForecast
        )
    }
}
