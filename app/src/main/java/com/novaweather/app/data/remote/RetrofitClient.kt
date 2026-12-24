package com.novaweather.app.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private fun createRetrofit(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val geocodingApi: GeocodingApi by lazy {
        createRetrofit(
            "https://geocoding-api.open-meteo.com/"
        ).create(GeocodingApi::class.java)
    }

    val weatherApi: WeatherApi by lazy {
        createRetrofit(
            "https://api.open-meteo.com/"
        ).create(WeatherApi::class.java)
    }
}
