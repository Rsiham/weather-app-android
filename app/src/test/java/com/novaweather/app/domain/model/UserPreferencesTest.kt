package com.novaweather.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class UserPreferencesTest {

    @Test
    fun defaultTemperatureUnitIsCelsius() {
        assertEquals(
            TemperatureUnit.CELSIUS,
            UserPreferences().temperatureUnit
        )
    }

    @Test
    fun defaultLanguageIsEnglish() {
        assertEquals(
            AppLanguage.ENGLISH,
            UserPreferences().language
        )
    }

    @Test
    fun defaultThemeIsDark() {
        assertEquals(
            AppTheme.DARK,
            UserPreferences().theme
        )
    }

    @Test
    fun changingThemePreservesOtherPreferences() {
        val original = UserPreferences(
            temperatureUnit = TemperatureUnit.FAHRENHEIT,
            language = AppLanguage.FRENCH,
            theme = AppTheme.DARK
        )

        val updated = original.copy(
            theme = AppTheme.LIGHT
        )

        assertEquals(AppTheme.LIGHT, updated.theme)
        assertEquals(AppLanguage.FRENCH, updated.language)
        assertEquals(
            TemperatureUnit.FAHRENHEIT,
            updated.temperatureUnit
        )
        assertEquals(AppTheme.DARK, original.theme)
    }
}
