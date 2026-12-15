package com.example.appmcmovilcare_castillo_farias

import com.example.appmcmovilcare_castillo_farias.data.model.*
import com.example.appmcmovilcare_castillo_farias.validation.CuentaValidacion
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class CuentaValidacionTest {

    private val registro = EntradaRegistro(
        "cliente2026",
        "Cliente Prueba",
        "cliente@example.com",
        "ClavePrueba123"
    )

    private val recuperacion = EntradaRecuperacion(
        "cliente2026",
        "A".repeat(32),
        "NuevaClave123"
    )

    @Test
    fun `registro valido`() {
        assertTrue(
            CuentaValidacion.registro(
                registro, registro.clave
            ).isEmpty()
        )
    }

    @Test
    fun `registro con campos invalidos`() {

        val datos = EntradaRegistro(
            "", "", "correo-invalido", "123"
        )

        assertEquals(
            setOf(
                "usuario", "nombre", "correo",
                "clave", "confirmacion"
            ),
            CuentaValidacion.registro(
                datos, "otra"
            ).keys
        )
    }

    @Test
    fun `limites de usuario`() {

        for (n in listOf(3, 4, 80, 81)) {

            val datos = registro.copy(
                usuario = "a".repeat(n)
            )

            assertEquals(
                n !in 4..80,
                CuentaValidacion.registro(
                    datos, datos.clave
                ).containsKey("usuario")
            )
        }
    }

    @Test
    fun `usuario con caracteres invalidos`() {

        val datos = registro.copy(usuario = "user@123")

        assertTrue(
            CuentaValidacion.registro(
                datos, datos.clave
            ).containsKey("usuario")
        )
    }

    @Test
    fun `limites de contrasena`() {

        for (n in listOf(7, 8, 128, 129)) {

            val datos = registro.copy(
                clave = "a".repeat(n)
            )

            assertEquals(
                n !in 8..128,
                CuentaValidacion.registro(
                    datos, datos.clave
                ).containsKey("clave")
            )
        }
    }

    @Test
    fun `perfil valido`() {

        assertTrue(
            CuentaValidacion.perfil(
                EntradaPerfil(
                    "Cliente Prueba",
                    "cliente@example.com"
                )
            ).isEmpty()
        )
    }

    @Test
    fun `perfil con nombre y correo invalidos`() {

        val datos = EntradaPerfil(
            "x".repeat(121),
            "a".repeat(151) + "@example.com"
        )

        assertEquals(
            setOf("nombre", "correo"),
            CuentaValidacion.perfil(datos).keys
        )
    }

    @Test
    fun `recuperacion valida`() {

        assertTrue(
            CuentaValidacion.recuperacion(
                recuperacion,
                recuperacion.nuevaClave
            ).isEmpty()
        )
    }

    @Test
    fun `recuperacion con todos los campos invalidos`() {

        val datos = EntradaRecuperacion(
            "", "codigo-invalido", "123"
        )

        assertEquals(
            setOf(
                "usuario", "codigo",
                "clave", "confirmacion"
            ),
            CuentaValidacion.recuperacion(
                datos, "otra"
            ).keys
        )
    }

    @Test
    fun `codigo requiere longitud y caracteres validos`() {

        for (codigo in listOf(
            "A".repeat(31),
            "A".repeat(33),
            "@".repeat(32)
        )) {

            val datos = recuperacion.copy(
                codigo = codigo
            )

            assertTrue(
                CuentaValidacion.recuperacion(
                    datos, datos.nuevaClave
                ).containsKey("codigo")
            )
        }
    }
}