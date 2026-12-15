package com.example.appmcmovilcare_castillo_farias

import com.example.appmcmovilcare_castillo_farias.data.model.*
import com.example.appmcmovilcare_castillo_farias.data.remote.*
import com.example.appmcmovilcare_castillo_farias.repository.*
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class CuentaRepositoryTest {

    private val cuenta = Cuenta(
        "cliente",
        "Cliente Prueba",
        "cliente@example.com",
        "CLIENTE"
    )

    @Test
    fun `registrar cuenta`() = runTest {

        val api = mockk<CuentaApi>()
        val repo = CuentaRepository(api)

        val entrada = EntradaRegistro(
            cuenta.usuario,
            cuenta.nombre,
            cuenta.correo,
            "clave-prueba"
        )

        val resultado = RegistroResultado(
            cuenta,
            "codigo-ficticio"
        )

        coEvery {
            api.registrar(entrada)
        } returns resultado

        assertEquals(
            resultado,
            repo.registrar(entrada)
        )

        coVerify { api.registrar(entrada) }
    }

    @Test
    fun `recuperar cuenta`() = runTest {

        val api = mockk<CuentaApi>()
        val repo = CuentaRepository(api)

        val entrada = EntradaRecuperacion(
            "cliente",
            "codigo-ficticio",
            "clave-nueva"
        )

        coEvery {
            api.recuperar(entrada)
        } just Runs

        repo.recuperar(entrada)

        coVerify(exactly = 1) {
            api.recuperar(entrada)
        }
    }

    @Test
    fun `consultar perfil con token`() = runTest {

        val api = mockk<CuentaApi>()
        val repo = CuentaRepository(api)

        coEvery {
            api.perfil("Bearer token-prueba")
        } returns cuenta

        assertEquals(
            cuenta,
            repo.perfil("token-prueba")
        )
    }

    @Test
    fun `actualizar perfil con token`() = runTest {

        val api = mockk<CuentaApi>()
        val repo = CuentaRepository(api)

        val entrada = EntradaPerfil(
            cuenta.nombre,
            cuenta.correo
        )

        coEvery {
            api.actualizar(
                "Bearer token-prueba",
                entrada
            )
        } returns cuenta

        assertEquals(
            cuenta,
            repo.actualizar("token-prueba", entrada)
        )
    }

    @Test
    fun `generar codigo con token`() = runTest {

        val api = mockk<CuentaApi>()
        val repo = CuentaRepository(api)

        val codigo = CodigoResultado("codigo-ficticio")

        coEvery {
            api.generarCodigo(
                "Bearer token-prueba",
                EntradaCodigo("clave-prueba")
            )
        } returns codigo

        assertEquals(
            codigo,
            repo.generarCodigo(
                "token-prueba",
                "clave-prueba"
            )
        )
    }

    @Test
    fun `repositorio de cuentas se inicializa`() {
        assertNotNull(CuentaRepository())
    }

    @Test
    fun `repositorio de usuario limpia nombre de acceso`() =
        runTest {

            val api = mockk<SesionApi>()
            val repo = UsuarioRepository(api)

            val sesion = Sesion(
                "token-prueba",
                "cliente",
                "CLIENTE"
            )

            coEvery {
                api.entrar(
                    EntradaSesion("cliente", "clave-prueba")
                )
            } returns sesion

            assertEquals(
                sesion,
                repo.entrar(" cliente ", "clave-prueba")
            )
        }

    @Test
    fun `repositorio de usuario cierra sesion`() =
        runTest {

            val api = mockk<SesionApi>()
            val repo = UsuarioRepository(api)

            coEvery {
                api.salir("Bearer token-prueba")
            } just Runs

            repo.salir("token-prueba")

            coVerify {
                api.salir("Bearer token-prueba")
            }
        }
}