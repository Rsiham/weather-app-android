package com.novaweather.app.domain.model

data class City(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String?,
    val region: String?
)

data class Weather(
    val city: City,
    val temperature: Double,
    val feelsLike: Double,
    val humidity: Int,
    val windSpeed: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val timezone: String,
    val updatedAt: String,
    val forecast: List<DailyForecast>
)

data class DailyForecast(
    val date: String,
    val weatherCode: Int,
    val maxTemperature: Double,
    val minTemperature: Double,
    val precipitationProbability: Int?
)
