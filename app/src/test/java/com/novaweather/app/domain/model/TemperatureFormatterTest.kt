package com.novaweather.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class TemperatureFormatterTest {

    @Test
    fun celsiusRemainsUnchanged() {
        assertEquals(
            25.0,
            TemperatureFormatter.convert(
                25.0, TemperatureUnit.CELSIUS
            ),
            0.001
        )
    }

    @Test
    fun freezingPointConvertsTo32Fahrenheit() {
        assertEquals(
            32.0,
            TemperatureFormatter.convert(
                0.0, TemperatureUnit.FAHRENHEIT
            ),
            0.001
        )
    }

    @Test
    fun boilingPointConvertsTo212Fahrenheit() {
        assertEquals(
            212.0,
            TemperatureFormatter.convert(
                100.0, TemperatureUnit.FAHRENHEIT
            ),
            0.001
        )
    }

    @Test
    fun negativeTemperatureConvertsCorrectly() {
        assertEquals(
            14.0,
            TemperatureFormatter.convert(
                -10.0, TemperatureUnit.FAHRENHEIT
            ),
            0.001
        )
    }

    @Test
    fun minus40IsIdenticalInBothUnits() {
        assertEquals(
            -40.0,
            TemperatureFormatter.convert(
                -40.0, TemperatureUnit.FAHRENHEIT
            ),
            0.001
        )
    }

    @Test
    fun formatsCelsiusWithCorrectSymbol() {
        assertEquals(
            "25°C",
            TemperatureFormatter.format(
                25.0, TemperatureUnit.CELSIUS
            )
        )
    }

    @Test
    fun formatsFahrenheitWithCorrectSymbol() {
        assertEquals(
            "77°F",
            TemperatureFormatter.format(
                25.0, TemperatureUnit.FAHRENHEIT
            )
        )
    }

    @Test
    fun roundsTemperatureCorrectly() {
        assertEquals(
            "13°C",
            TemperatureFormatter.format(
                12.7, TemperatureUnit.CELSIUS
            )
        )
    }
}
