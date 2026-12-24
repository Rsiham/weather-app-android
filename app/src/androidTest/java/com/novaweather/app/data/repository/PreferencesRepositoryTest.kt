package com.novaweather.app.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.novaweather.app.domain.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class PreferencesRepositoryTest {

    private lateinit var scope: CoroutineScope
    private lateinit var file: File
    private lateinit var repository: PreferencesRepository

    private fun createRepository(): PreferencesRepository {
        scope = CoroutineScope(
            Dispatchers.IO + SupervisorJob()
        )

        val dataStore = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { file }
        )

        return PreferencesRepository(dataStore)
    }

    @Before
    fun setUp() {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        file = File(
            context.cacheDir,
            "test-${UUID.randomUUID()}.preferences_pb"
        )

        repository = createRepository()
    }

    @After
    fun tearDown() = runBlocking {
        scope.coroutineContext[Job]?.cancelAndJoin()
        file.delete()
        Unit
    }

    @Test
    fun defaultPreferencesAreCorrect() = runBlocking {
        assertEquals(
            UserPreferences(),
            repository.preferences.first()
        )
    }

    @Test
    fun savesTemperatureUnit() = runBlocking {
        repository.setTemperatureUnit(
            TemperatureUnit.FAHRENHEIT
        )

        assertEquals(
            TemperatureUnit.FAHRENHEIT,
            repository.preferences.first().temperatureUnit
        )
    }

    @Test
    fun savesLanguage() = runBlocking {
        repository.setLanguage(AppLanguage.FRENCH)

        assertEquals(
            AppLanguage.FRENCH,
            repository.preferences.first().language
        )
    }

    @Test
    fun savesTheme() = runBlocking {
        repository.setTheme(AppTheme.LIGHT)

        assertEquals(
            AppTheme.LIGHT,
            repository.preferences.first().theme
        )
    }

    @Test
    fun updatingThemePreservesOtherPreferences() =
        runBlocking {

            repository.setLanguage(AppLanguage.FRENCH)

            repository.setTemperatureUnit(
                TemperatureUnit.FAHRENHEIT
            )

            repository.setTheme(AppTheme.LIGHT)

            val preferences =
                repository.preferences.first()

            assertEquals(
                AppLanguage.FRENCH,
                preferences.language
            )

            assertEquals(
                TemperatureUnit.FAHRENHEIT,
                preferences.temperatureUnit
            )

            assertEquals(
                AppTheme.LIGHT,
                preferences.theme
            )
        }

    @Test
    fun preferencesCanBeChangedBackToDefaults() =
        runBlocking {

            repository.setTheme(AppTheme.LIGHT)
            repository.setLanguage(AppLanguage.FRENCH)

            repository.setTemperatureUnit(
                TemperatureUnit.FAHRENHEIT
            )

            repository.setTheme(AppTheme.DARK)
            repository.setLanguage(AppLanguage.ENGLISH)

            repository.setTemperatureUnit(
                TemperatureUnit.CELSIUS
            )

            assertEquals(
                UserPreferences(),
                repository.preferences.first()
            )
        }

    @Test
    fun preferencesPersistAfterReopeningDataStore() =
        runBlocking {

            repository.setTheme(AppTheme.LIGHT)
            repository.setLanguage(AppLanguage.FRENCH)

            repository.setTemperatureUnit(
                TemperatureUnit.FAHRENHEIT
            )

            scope.coroutineContext[Job]?.cancelAndJoin()

            repository = createRepository()

            val preferences =
                repository.preferences.first()

            assertEquals(
                AppTheme.LIGHT,
                preferences.theme
            )

            assertEquals(
                AppLanguage.FRENCH,
                preferences.language
            )

            assertEquals(
                TemperatureUnit.FAHRENHEIT,
                preferences.temperatureUnit
            )
        }
}
