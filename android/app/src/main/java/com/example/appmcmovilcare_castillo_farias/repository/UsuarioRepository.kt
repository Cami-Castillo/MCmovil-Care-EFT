package com.example.appmcmovilcare_castillo_farias.repository

import com.example.appmcmovilcare_castillo_farias.data.model.EntradaSesion
import com.example.appmcmovilcare_castillo_farias.data.remote.SesionApi

class UsuarioRepository(private val api: SesionApi) {

    suspend fun entrar(usuario: String, clave: String) =
        api.entrar(EntradaSesion(usuario.trim(), clave))

    suspend fun salir(token: String) =
        api.salir("Bearer $token")
}