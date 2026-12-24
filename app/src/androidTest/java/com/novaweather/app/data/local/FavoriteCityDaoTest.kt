package com.novaweather.app.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FavoriteCityDaoTest {

    private lateinit var database: NovaWeatherDatabase
    private lateinit var dao: FavoriteCityDao

    private val montreal = FavoriteCityEntity(
        id = 6077243L,
        name = "Montreal",
        latitude = 45.5017,
        longitude = -73.5673,
        country = "Canada",
        region = "Quebec",
        addedAt = 1000L
    )

    private val casablanca = FavoriteCityEntity(
        id = 2553604L,
        name = "Casablanca",
        latitude = 33.5731,
        longitude = -7.5898,
        country = "Morocco",
        region = "Casablanca-Settat",
        addedAt = 2000L
    )

    @Before
    fun setUp() {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            NovaWeatherDatabase::class.java
        ).build()

        dao = database.favoriteCityDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun databaseIsInitiallyEmpty() = runBlocking {
        val favorites = dao.observeFavorites().first()

        assertTrue(favorites.isEmpty())
    }

    @Test
    fun insertsFavoriteCity() = runBlocking {
        dao.insert(montreal)

        val favorites = dao.observeFavorites().first()

        assertEquals(1, favorites.size)
        assertEquals(montreal, favorites.first())
    }

    @Test
    fun insertsMultipleCities() = runBlocking {
        dao.insert(montreal)
        dao.insert(casablanca)

        val favorites = dao.observeFavorites().first()

        assertEquals(2, favorites.size)

        assertTrue(favorites.contains(montreal))
        assertTrue(favorites.contains(casablanca))
    }

    @Test
    fun duplicateCityIsIgnored() = runBlocking {
        dao.insert(montreal)
        dao.insert(montreal)

        val favorites = dao.observeFavorites().first()

        assertEquals(1, favorites.size)
    }

    @Test
    fun duplicateDoesNotOverwriteExistingCity() = runBlocking {
        dao.insert(montreal)

        dao.insert(
            montreal.copy(name = "Modified Montreal")
        )

        val favorites = dao.observeFavorites().first()

        assertEquals(1, favorites.size)
        assertEquals("Montreal", favorites.first().name)
    }

    @Test
    fun deletesFavoriteCity() = runBlocking {
        dao.insert(montreal)
        dao.insert(casablanca)

        dao.deleteById(montreal.id)

        val favorites = dao.observeFavorites().first()

        assertEquals(1, favorites.size)
        assertEquals(casablanca, favorites.first())
    }

    @Test
    fun deletingUnknownCityDoesNotChangeDatabase() =
        runBlocking {

            dao.insert(montreal)

            dao.deleteById(999999L)

            val favorites = dao.observeFavorites().first()

            assertEquals(1, favorites.size)
            assertEquals(montreal, favorites.first())
        }

    @Test
    fun favoritesAreSortedByMostRecentFirst() =
        runBlocking {

            dao.insert(montreal)
            dao.insert(casablanca)

            val favorites = dao.observeFavorites().first()

            assertEquals(
                listOf(casablanca, montreal),
                favorites
            )
        }
}
