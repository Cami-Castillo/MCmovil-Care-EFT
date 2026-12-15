package com.example.appmcmovilcare_castillo_farias.repository

import com.example.appmcmovilcare_castillo_farias.BuildConfig
import com.example.appmcmovilcare_castillo_farias.data.model.*
import com.example.appmcmovilcare_castillo_farias.data.remote.*
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class CuentaRepository(
    private val api: CuentaApi = crearApi()
) {

    suspend fun registrar(datos: EntradaRegistro) =
        api.registrar(datos)

    suspend fun recuperar(datos: EntradaRecuperacion) =
        api.recuperar(datos)

    suspend fun perfil(token: String) =
        api.perfil("Bearer $token")

    suspend fun actualizar(token: String, datos: EntradaPerfil) =
        api.actualizar("Bearer $token", datos)

    suspend fun generarCodigo(token: String, clave: String) =
        api.generarCodigo(
            "Bearer $token",
            EntradaCodigo(clave)
        )
}

private fun crearApi(): CuentaApi {

    val cliente = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(false)
        .build()

    return RetrofitInstance
        .crear(BuildConfig.CATALOGO_URL, cliente)
        .create(CuentaApi::class.java)
}