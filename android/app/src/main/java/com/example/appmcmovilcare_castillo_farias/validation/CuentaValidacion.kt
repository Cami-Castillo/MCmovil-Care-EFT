package com.example.appmcmovilcare_castillo_farias.validation

import com.example.appmcmovilcare_castillo_farias.data.model.*

object CuentaValidacion {

    fun registro(
        datos: EntradaRegistro,
        confirmacion: String
    ): Map<String, String> = buildMap {

        if (!datos.usuario.trim().matches(
                Regex("[a-zA-Z0-9._-]{4,80}")
            )) {
            put("usuario", "Ingresa un usuario valido")
        }

        putAll(perfil(EntradaPerfil(datos.nombre, datos.correo)))

        if (datos.clave.length !in 8..128) {
            put("clave", "Utiliza entre 8 y 128 caracteres")
        }

        if (datos.clave != confirmacion) {
            put("confirmacion", "Las contrasenas no coinciden")
        }
    }

    fun perfil(datos: EntradaPerfil): Map<String, String> = buildMap {

        if (datos.nombre.trim().length !in 2..120) {
            put("nombre", "Ingresa un nombre valido")
        }

        val correo = datos.correo.trim()

        if (correo.length > 150 ||
            !correo.matches(Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))) {
            put("correo", "Ingresa un correo valido")
        }
    }

    fun recuperacion(
        datos: EntradaRecuperacion,
        confirmacion: String
    ): Map<String, String> = buildMap {

        if (datos.usuario.isBlank()) {
            put("usuario", "Ingresa tu usuario")
        }

        if (!datos.codigo.matches(Regex("[A-Za-z0-9_-]{32}"))) {
            put("codigo", "Codigo de recuperacion invalido")
        }

        if (datos.nuevaClave.length !in 8..128) {
            put("clave", "Utiliza entre 8 y 128 caracteres")
        }

        if (datos.nuevaClave != confirmacion) {
            put("confirmacion", "Las contrasenas no coinciden")
        }
    }
}