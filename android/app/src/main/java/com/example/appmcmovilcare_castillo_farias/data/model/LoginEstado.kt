package com.example.appmcmovilcare_castillo_farias.data.model

data class LoginEstado(
    val sesion: Sesion? = null,
    val cargando: Boolean = false,
    val error: String? = null
)