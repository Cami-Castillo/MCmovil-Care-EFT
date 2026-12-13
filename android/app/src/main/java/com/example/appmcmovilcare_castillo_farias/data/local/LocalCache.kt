package com.example.appmcmovilcare_castillo_farias.data.local

import android.content.Context
import androidx.room.Room
import com.example.appmcmovilcare_castillo_farias.repository.Cache

class LocalCache(
    context: Context,
    private val usuario: String
) : Cache {

    private val dao = Room.databaseBuilder(
        context.applicationContext,
        CareDatabase::class.java,
        "mccare_eva4_cache.db"
    ).build().cacheDao()

    override suspend fun leer(clave: String) =
        dao.leer("$usuario:$clave")

    override suspend fun guardar(clave: String, valor: String) =
        dao.guardar(CacheRegistro("$usuario:$clave", valor))
}