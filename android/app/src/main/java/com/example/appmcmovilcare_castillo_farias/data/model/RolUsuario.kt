package com.example.appmcmovilcare_castillo_farias.data.model

abstract class RolUsuario(
    val codigo: String,
    val nombre: String
) {

    abstract fun puedeGestionarEquipos(): Boolean

    abstract fun puedeEliminarEquipos(): Boolean

    abstract fun puedeAutorizar(): Boolean

    // Sobrecarga: mismo nombre, distintos parametros.

    fun puedeEliminarEquipos(
        tieneAtenciones: Boolean
    ): Boolean =
        puedeEliminarEquipos() && !tieneAtenciones

    companion object {

        fun desde(codigo: String): RolUsuario =
            when (codigo) {
                "ADMIN" -> Administrador()
                "RECEPCIONISTA" -> Recepcionista()
                "TECNICO" -> Tecnico()
                "CLIENTE" -> Cliente()
                else -> RolSinPermisos(codigo)
            }
    }
}

class Administrador :
    RolUsuario("ADMIN", "Administrador") {

    override fun puedeGestionarEquipos() = true

    override fun puedeEliminarEquipos() = true

    override fun puedeAutorizar() = false
}

class Recepcionista :
    RolUsuario("RECEPCIONISTA", "Recepcionista") {

    override fun puedeGestionarEquipos() = true

    override fun puedeEliminarEquipos() = false

    override fun puedeAutorizar() = false
}

class Tecnico :
    RolUsuario("TECNICO", "Técnico") {

    override fun puedeGestionarEquipos() = false

    override fun puedeEliminarEquipos() = false

    override fun puedeAutorizar() = false
}

class Cliente :
    RolUsuario("CLIENTE", "Cliente") {

    override fun puedeGestionarEquipos() = true

    override fun puedeEliminarEquipos() = true

    override fun puedeAutorizar() = true
}

private class RolSinPermisos(codigo: String) :
    RolUsuario(codigo, "Rol desconocido") {

    override fun puedeGestionarEquipos() = false

    override fun puedeEliminarEquipos() = false

    override fun puedeAutorizar() = false
}