package com.example.appmcmovilcare_castillo_farias.data.model

data class Cuenta(
    val usuario: String,
    val nombre: String,
    val correo: String,
    val rol: String
)

data class EntradaRegistro(
    val usuario: String,
    val nombre: String,
    val correo: String,
    val clave: String
)

data class RegistroResultado(
    val perfil: Cuenta,
    val codigoRecuperacion: String
)

data class EntradaRecuperacion(
    val usuario: String,
    val codigo: String,
    val nuevaClave: String
)

data class EntradaPerfil(
    val nombre: String,
    val correo: String
)

data class EntradaCodigo(
    val claveActual: String
)

data class CodigoResultado(
    val codigoRecuperacion: String
)