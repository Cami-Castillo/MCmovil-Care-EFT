package com.example.appmcmovilcare_castillo_farias.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CacheDao {

    @Query("SELECT valor FROM cache WHERE clave=:clave")
    suspend fun leer(clave: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(registro: CacheRegistro)
}