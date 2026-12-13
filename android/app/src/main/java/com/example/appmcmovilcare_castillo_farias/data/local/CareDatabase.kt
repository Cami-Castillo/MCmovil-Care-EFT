package com.example.appmcmovilcare_castillo_farias.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [CacheRegistro::class],
    version = 1,
    exportSchema = true
)
abstract class CareDatabase : RoomDatabase() {
    abstract fun cacheDao(): CacheDao
}