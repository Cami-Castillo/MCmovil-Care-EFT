package com.example.appmcmovilcare_castillo_farias.data.remote

import com.example.appmcmovilcare_castillo_farias.data.model.*
import retrofit2.http.*

interface CuentaApi {

    @POST("api/usuarios/registro")
    suspend fun registrar(
        @Body datos: EntradaRegistro
    ): RegistroResultado

    @POST("api/usuarios/recuperar")
    suspend fun recuperar(
        @Body datos: EntradaRecuperacion
    )

    @GET("api/usuarios/perfil")
    suspend fun perfil(
        @Header("Authorization") cabecera: String
    ): Cuenta

    @PUT("api/usuarios/perfil")
    suspend fun actualizar(
        @Header("Authorization") cabecera: String,
        @Body datos: EntradaPerfil
    ): Cuenta

    @POST("api/usuarios/codigo-recuperacion")
    suspend fun generarCodigo(
        @Header("Authorization") cabecera: String,
        @Body datos: EntradaCodigo
    ): CodigoResultado
}