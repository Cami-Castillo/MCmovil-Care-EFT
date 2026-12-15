package com.example.appmcmovilcare_castillo_farias

import com.example.appmcmovilcare_castillo_farias.data.model.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class RolUsuarioTest {

    @Test
    fun `administrador tiene permisos de gestion`() {

        val rol: RolUsuario = Administrador()

        assertTrue(rol.puedeGestionarEquipos())
        assertTrue(rol.puedeEliminarEquipos())
        assertFalse(rol.puedeAutorizar())
    }

    @Test
    fun `recepcionista gestiona pero no elimina`() {

        val rol: RolUsuario = Recepcionista()

        assertTrue(rol.puedeGestionarEquipos())
        assertFalse(rol.puedeEliminarEquipos())
        assertFalse(rol.puedeAutorizar())
    }

    @Test
    fun `tecnico no administra equipos`() {

        val rol: RolUsuario = Tecnico()

        assertFalse(rol.puedeGestionarEquipos())
        assertFalse(rol.puedeEliminarEquipos())
        assertFalse(rol.puedeAutorizar())
    }

    @Test
    fun `cliente gestiona y autoriza`() {

        val rol: RolUsuario = Cliente()

        assertTrue(rol.puedeGestionarEquipos())
        assertTrue(rol.puedeEliminarEquipos())
        assertTrue(rol.puedeAutorizar())
    }

    @Test
    fun `sobrecarga bloquea equipo con atenciones`() {

        val rol: RolUsuario = Administrador()

        assertTrue(rol.puedeEliminarEquipos())
        assertTrue(rol.puedeEliminarEquipos(false))
        assertFalse(rol.puedeEliminarEquipos(true))
    }

    @Test
    fun `sobrecarga respeta permisos originales`() {

        val rol: RolUsuario = Tecnico()

        assertFalse(rol.puedeEliminarEquipos(false))
        assertFalse(rol.puedeEliminarEquipos(true))
    }

    @Test
    fun `polimorfismo sobre coleccion de roles`() {

        val roles: List<RolUsuario> = listOf(
            Administrador(),
            Recepcionista(),
            Tecnico(),
            Cliente()
        )

        val gestores = roles.filter {
            it.puedeGestionarEquipos()
        }.map { it.codigo }

        assertEquals(
            listOf("ADMIN", "RECEPCIONISTA", "CLIENTE"),
            gestores
        )

        val autorizadores = roles.filter {
            it.puedeAutorizar()
        }

        assertEquals(1, autorizadores.size)
        assertEquals("CLIENTE", autorizadores.first().codigo)
    }

    @Test
    fun `fabrica devuelve la subclase correcta`() {

        assertTrue(
            RolUsuario.desde("ADMIN") is Administrador
        )

        assertTrue(
            RolUsuario.desde("RECEPCIONISTA") is Recepcionista
        )

        assertTrue(
            RolUsuario.desde("TECNICO") is Tecnico
        )

        assertTrue(
            RolUsuario.desde("CLIENTE") is Cliente
        )
    }

    @Test
    fun `rol desconocido no recibe permisos`() {

        val rol = RolUsuario.desde("OTRO")

        assertFalse(rol.puedeGestionarEquipos())
        assertFalse(rol.puedeEliminarEquipos())
        assertFalse(rol.puedeAutorizar())
    }
}