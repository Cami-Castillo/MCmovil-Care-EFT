package com.example.appmcmovilcare_castillo_farias

import androidx.lifecycle.viewModelScope
import com.example.appmcmovilcare_castillo_farias.data.model.*
import com.example.appmcmovilcare_castillo_farias.repository.*
import com.example.appmcmovilcare_castillo_farias.viewmodel.UsuarioViewModel
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class PerfilRemotoTest {

    private val token = "token-prueba"

    private val cuenta = Cuenta(
        "cliente",
        "Cliente Prueba",
        "cliente@example.com",
        "CLIENTE"
    )

    private val local = Perfil(
        direccion = "Santiago Centro",
        aceptaTerminos = true
    )

    private fun http(codigo: Int) =
        HttpException(
            Response.error<Any>(
                codigo,
                "error".toResponseBody()
            )
        )

    private fun probar(
        bloque: suspend TestScope.(
            UsuarioViewModel,
            CareRepository,
            CuentaRepository
        ) -> Unit
    ) = runTest {

        Dispatchers.setMain(
            StandardTestDispatcher(testScheduler)
        )

        val cache = mockk<CareRepository>()
        val remoto = mockk<CuentaRepository>()

        coEvery { cache.perfil() } returns local
        coEvery { cache.guardarPerfil(any()) } just Runs
        coEvery { remoto.perfil(token) } returns cuenta

        val vm = UsuarioViewModel(cache, remoto, token)

        try {
            advanceUntilIdle()
            bloque(vm, cache, remoto)
        } finally {
            vm.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `perfil combina servidor y datos locales`() = probar {
        vm, cache, remoto ->

        assertEquals(cuenta.nombre, vm.perfil.value.nombre)
        assertEquals(cuenta.correo, vm.perfil.value.correo)
        assertEquals(local.direccion, vm.perfil.value.direccion)
        assertTrue(vm.perfil.value.aceptaTerminos)
        assertFalse(vm.cargando.value)
        assertNull(vm.error.value)

        coVerify(exactly = 1) { remoto.perfil(token) }
        coVerify { cache.guardarPerfil(any()) }
    }

    @Test
    fun `actualizar perfil remoto y cache`() = probar {
        vm, cache, remoto ->

        val nuevo = Perfil(
            "Nuevo Nombre",
            "nuevo@example.com",
            "Providencia",
            true
        )

        coEvery {
            remoto.actualizar(
                token,
                EntradaPerfil(nuevo.nombre, nuevo.correo)
            )
        } returns cuenta.copy(
            nombre = nuevo.nombre,
            correo = nuevo.correo
        )

        vm.guardarPerfil(nuevo)
        advanceUntilIdle()

        assertEquals(nuevo, vm.perfil.value)
        assertEquals(
            "Perfil actualizado correctamente",
            vm.mensaje.value
        )
        assertFalse(vm.guardando.value)

        coVerify { cache.guardarPerfil(nuevo) }
    }

    @Test
    fun `perfil remoto invalido no se envia`() = probar {
        vm, _, remoto ->

        vm.guardarPerfil(Perfil())
        advanceUntilIdle()

        assertTrue(vm.errores.value.isNotEmpty())

        coVerify(exactly = 0) {
            remoto.actualizar(any(), any())
        }
    }

    @Test
    fun `direccion demasiado larga`() = probar {
        vm, _, remoto ->

        vm.guardarPerfil(
            vm.perfil.value.copy(
                direccion = "x".repeat(201)
            )
        )

        assertTrue(
            vm.errores.value.containsKey("direccion")
        )

        coVerify(exactly = 0) {
            remoto.actualizar(any(), any())
        }
    }

    @Test
    fun `correo duplicado`() = probar {
        vm, _, remoto ->

        coEvery {
            remoto.actualizar(any(), any())
        } throws http(409)

        vm.guardarPerfil(vm.perfil.value)
        advanceUntilIdle()

        assertEquals(
            "El correo ya pertenece a otra cuenta",
            vm.error.value
        )
        assertFalse(vm.guardando.value)
        assertNull(vm.mensaje.value)
    }

    @Test
    fun `servidor rechaza datos invalidos`() = probar {
        vm, _, remoto ->

        coEvery {
            remoto.actualizar(any(), any())
        } throws http(400)

        vm.guardarPerfil(vm.perfil.value)
        advanceUntilIdle()

        assertEquals(
            "Revisa los datos ingresados",
            vm.error.value
        )
    }

    @Test
    fun `error de conexion al guardar`() = probar {
        vm, _, remoto ->

        coEvery {
            remoto.actualizar(any(), any())
        } throws IOException()

        vm.guardarPerfil(vm.perfil.value)
        advanceUntilIdle()

        assertNotNull(vm.error.value)
        assertNull(vm.mensaje.value)
        assertFalse(vm.guardando.value)
    }

    @Test
    fun `error inesperado al guardar`() = probar {
        vm, _, remoto ->

        coEvery {
            remoto.actualizar(any(), any())
        } throws IllegalStateException()

        vm.guardarPerfil(vm.perfil.value)
        advanceUntilIdle()

        assertEquals(
            "No se pudo guardar el perfil",
            vm.error.value
        )
    }

    @Test
    fun `error remoto conserva perfil local`() = probar {
        vm, _, remoto ->

        coEvery {
            remoto.perfil(token)
        } throws IOException()

        vm.cargarPerfil()
        advanceUntilIdle()

        assertEquals(local, vm.perfil.value)
        assertNotNull(vm.error.value)
        assertFalse(vm.cargando.value)
    }

    @Test
    fun `evita guardar dos veces`() = probar {
        vm, _, remoto ->

        coEvery {
            remoto.actualizar(any(), any())
        } coAnswers {
            delay(100)
            cuenta
        }

        vm.guardarPerfil(vm.perfil.value)
        vm.guardarPerfil(vm.perfil.value)

        advanceUntilIdle()

        coVerify(exactly = 1) {
            remoto.actualizar(any(), any())
        }
    }

    @Test
    fun `generar codigo correctamente`() = probar {
        vm, _, remoto ->

        coEvery {
            remoto.generarCodigo(token, "clave-prueba")
        } returns CodigoResultado("codigo-ficticio")

        vm.generarCodigo("clave-prueba")
        advanceUntilIdle()

        assertEquals(
            "codigo-ficticio",
            vm.codigo.value
        )
        assertNull(vm.errorCodigo.value)
        assertFalse(vm.generando.value)

        vm.limpiarCodigo()

        assertNull(vm.codigo.value)
    }

    @Test
    fun `codigo requiere contrasena`() = probar {
        vm, _, remoto ->

        vm.generarCodigo("")

        assertNotNull(vm.errorCodigo.value)

        coVerify(exactly = 0) {
            remoto.generarCodigo(any(), any())
        }
    }

    @Test
    fun `codigo con contrasena incorrecta`() = probar {
        vm, _, remoto ->

        coEvery {
            remoto.generarCodigo(any(), any())
        } throws http(401)

        vm.generarCodigo("incorrecta")
        advanceUntilIdle()

        assertNotNull(vm.errorCodigo.value)
        assertNull(vm.codigo.value)
        assertFalse(vm.generando.value)
    }

    @Test
    fun `codigo sin conexion`() = probar {
        vm, _, remoto ->

        coEvery {
            remoto.generarCodigo(any(), any())
        } throws IOException()

        vm.generarCodigo("clave-prueba")
        advanceUntilIdle()

        assertEquals(
            "Servidor no disponible",
            vm.errorCodigo.value
        )
    }

    @Test
    fun `codigo con error inesperado`() = probar {
        vm, _, remoto ->

        coEvery {
            remoto.generarCodigo(any(), any())
        } throws IllegalStateException()

        vm.generarCodigo("clave-prueba")
        advanceUntilIdle()

        assertNotNull(vm.errorCodigo.value)
        assertNull(vm.codigo.value)
    }

    @Test
    fun `evita generar dos codigos simultaneos`() = probar {
        vm, _, remoto ->

        coEvery {
            remoto.generarCodigo(any(), any())
        } coAnswers {
            delay(100)
            CodigoResultado("codigo-prueba")
        }

        vm.generarCodigo("clave-prueba")
        vm.generarCodigo("clave-prueba")

        advanceUntilIdle()

        coVerify(exactly = 1) {
            remoto.generarCodigo(any(), any())
        }
    }
}