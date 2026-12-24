package com.novaweather.app.data.model

import com.google.gson.annotations.SerializedName

data class GeocodingResponse(
    val results: List<CityDto>? = null
)

data class CityDto(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String?,
    val admin1: String?
)

data class WeatherResponse(
    val timezone: String,
    val current: CurrentWeatherDto,
    val daily: DailyWeatherDto,
    val hourly: HourlyWeatherDto? = null
)

data class CurrentWeatherDto(
    val time: String,

    @SerializedName("temperature_2m")
    val temperature: Double,

    @SerializedName("relative_humidity_2m")
    val humidity: Int,

    @SerializedName("apparent_temperature")
    val feelsLike: Double,

    @SerializedName("weather_code")
    val weatherCode: Int,

    @SerializedName("wind_speed_10m")
    val windSpeed: Double,

    @SerializedName("is_day")
    val isDay: Int
)

data class DailyWeatherDto(
    val time: List<String>,

    @SerializedName("weather_code")
    val weatherCode: List<Int>,

    @SerializedName("temperature_2m_max")
    val maxTemperature: List<Double>,

    @SerializedName("temperature_2m_min")
    val minTemperature: List<Double>,

    @SerializedName("precipitation_probability_max")
    val precipitationProbability: List<Int?>
)


data class HourlyWeatherDto(
    val time: List<String>,

    @SerializedName("temperature_2m")
    val temperature: List<Double?>,

    @SerializedName("weather_code")
    val weatherCode: List<Int?>,

    @SerializedName("precipitation_probability")
    val precipitationProbability: List<Int?>,

    @SerializedName("is_day")
    val isDay: List<Int?>
)
