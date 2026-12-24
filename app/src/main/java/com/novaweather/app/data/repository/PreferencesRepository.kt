package com.novaweather.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.novaweather.app.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.settingsDataStore by
    preferencesDataStore(name = "novaweather_settings")

class PreferencesRepository(
    private val dataStore: DataStore<Preferences>
) {

    constructor(context: Context) : this(
        context.applicationContext.settingsDataStore
    )

    private object Keys {
        val TEMPERATURE_UNIT =
            stringPreferencesKey("temperature_unit")

        val LANGUAGE =
            stringPreferencesKey("language")

        val THEME =
            stringPreferencesKey("theme")
    }

    val preferences: Flow<UserPreferences> =
        dataStore.data
            .catch { error ->
                if (error is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw error
                }
            }
            .map { values ->
                UserPreferences(
                    temperatureUnit =
                        TemperatureUnit.entries.firstOrNull {
                            it.name == values[Keys.TEMPERATURE_UNIT]
                        } ?: TemperatureUnit.CELSIUS,

                    language =
                        AppLanguage.entries.firstOrNull {
                            it.name == values[Keys.LANGUAGE]
                        } ?: AppLanguage.ENGLISH,

                    theme =
                        AppTheme.entries.firstOrNull {
                            it.name == values[Keys.THEME]
                        } ?: AppTheme.DARK
                )
            }

    suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        dataStore.edit { values ->
            values[Keys.TEMPERATURE_UNIT] = unit.name
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        dataStore.edit { values ->
            values[Keys.LANGUAGE] = language.name
        }
    }

    suspend fun setTheme(theme: AppTheme) {
        dataStore.edit { values ->
            values[Keys.THEME] = theme.name
        }
    }
}
