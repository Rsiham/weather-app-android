package com.novaweather.app.data.repository

import com.novaweather.app.data.local.FavoriteCityDao
import com.novaweather.app.data.local.FavoriteCityEntity
import com.novaweather.app.domain.model.City
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritesRepository(
    private val dao: FavoriteCityDao
) {

    val favorites: Flow<List<City>> =
        dao.observeFavorites().map { entities ->
            entities.map { entity ->
                City(
                    id = entity.id,
                    name = entity.name,
                    latitude = entity.latitude,
                    longitude = entity.longitude,
                    country = entity.country,
                    region = entity.region
                )
            }
        }

    suspend fun addFavorite(city: City) {
        dao.insert(
            FavoriteCityEntity(
                id = city.id,
                name = city.name,
                latitude = city.latitude,
                longitude = city.longitude,
                country = city.country,
                region = city.region
            )
        )
    }

    suspend fun removeFavorite(cityId: Long) {
        dao.deleteById(cityId)
    }
}
