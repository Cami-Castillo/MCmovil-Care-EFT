package com.example.appmcmovilcare_castillo_farias.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cache")
data class CacheRegistro(
    @PrimaryKey val clave: String,
    val valor: String
)