package com.novaweather.app.domain.model

import kotlin.math.roundToInt

object TemperatureFormatter {

    fun convert(
        celsius: Double,
        unit: TemperatureUnit
    ): Double {
        return when (unit) {
            TemperatureUnit.CELSIUS -> celsius
            TemperatureUnit.FAHRENHEIT ->
                celsius * 9.0 / 5.0 + 32.0
        }
    }

    fun symbol(unit: TemperatureUnit): String {
        return when (unit) {
            TemperatureUnit.CELSIUS -> "°C"
            TemperatureUnit.FAHRENHEIT -> "°F"
        }
    }

    fun format(
        celsius: Double,
        unit: TemperatureUnit
    ): String {
        val value = convert(celsius, unit).roundToInt()
        return "$value${symbol(unit)}"
    }
}
