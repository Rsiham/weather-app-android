package com.novaweather.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [FavoriteCityEntity::class],
    version = 1,
    exportSchema = true
)
abstract class NovaWeatherDatabase : RoomDatabase() {

    abstract fun favoriteCityDao(): FavoriteCityDao

    companion object {

        @Volatile
        private var INSTANCE: NovaWeatherDatabase? = null

        fun getInstance(context: Context): NovaWeatherDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NovaWeatherDatabase::class.java,
                    "novaweather.db"
                ).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
