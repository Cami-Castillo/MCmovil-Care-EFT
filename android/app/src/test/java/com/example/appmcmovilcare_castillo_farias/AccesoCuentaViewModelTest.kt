package com.example.appmcmovilcare_castillo_farias

import androidx.lifecycle.viewModelScope
import com.example.appmcmovilcare_castillo_farias.data.model.*
import com.example.appmcmovilcare_castillo_farias.repository.CuentaRepository
import com.example.appmcmovilcare_castillo_farias.viewmodel.*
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
class AccesoCuentaViewModelTest {

    private val codigo = "A".repeat(32)

    private val registro = EntradaRegistro(
        "cliente2026",
        "Cliente Prueba",
        "cliente@example.com",
        "ClavePrueba123"
    )

    private val recuperacion = EntradaRecuperacion(
        "cliente2026",
        codigo,
        "NuevaClave123"
    )

    private val resultado = RegistroResultado(
        Cuenta(
            registro.usuario,
            registro.nombre,
            registro.correo,
            "CLIENTE"
        ),
        codigo
    )

    private fun http(codigo: Int) =
        HttpException(
            Response.error<Any>(
                codigo,
                "error".toResponseBody()
            )
        )

    private fun probarRegistro(
        bloque: suspend TestScope.(
            RegistroViewModel,
            CuentaRepository
        ) -> Unit
    ) = runTest {

        Dispatchers.setMain(
            StandardTestDispatcher(testScheduler)
        )

        val repo = mockk<CuentaRepository>()
        val vm = RegistroViewModel(repo)

        try {
            bloque(vm, repo)
        } finally {
            vm.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    private fun probarRecuperacion(
        bloque: suspend TestScope.(
            RecuperacionViewModel,
            CuentaRepository
        ) -> Unit
    ) = runTest {

        Dispatchers.setMain(
            StandardTestDispatcher(testScheduler)
        )

        val repo = mockk<CuentaRepository>()
        val vm = RecuperacionViewModel(repo)

        try {
            bloque(vm, repo)
        } finally {
            vm.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `registro exitoso normaliza datos`() =
        probarRegistro { vm, repo ->

            coEvery {
                repo.registrar(registro)
            } returns resultado

            vm.registrar(
                registro.copy(
                    usuario = " cliente2026 ",
                    nombre = " Cliente Prueba ",
                    correo = " cliente@example.com "
                ),
                registro.clave
            )

            assertTrue(vm.estado.value.cargando)

            advanceUntilIdle()

            assertEquals(codigo, vm.estado.value.codigo)
            assertFalse(vm.estado.value.cargando)
            assertNull(vm.estado.value.error)

            coVerify(exactly = 1) {
                repo.registrar(registro)
            }

            vm.limpiar()

            assertEquals(
                RegistroEstado(),
                vm.estado.value
            )
        }

    @Test
    fun `registro invalido no consulta servidor`() =
        probarRegistro { vm, repo ->

            vm.registrar(
                EntradaRegistro("", "", "", ""),
                "otra"
            )

            assertTrue(
                vm.estado.value.errores.isNotEmpty()
            )

            coVerify(exactly = 0) {
                repo.registrar(any())
            }
        }

    @Test
    fun `registro evita envios duplicados`() =
        probarRegistro { vm, repo ->

            coEvery {
                repo.registrar(any())
            } coAnswers {
                delay(100)
                resultado
            }

            vm.registrar(registro, registro.clave)
            vm.registrar(registro, registro.clave)

            vm.limpiar()

            assertTrue(vm.estado.value.cargando)

            advanceUntilIdle()

            vm.registrar(registro, registro.clave)
            advanceUntilIdle()

            coVerify(exactly = 1) {
                repo.registrar(any())
            }

            assertEquals(codigo, vm.estado.value.codigo)
        }

    @Test
    fun `registro usuario duplicado`() =
        probarRegistro { vm, repo ->

            coEvery {
                repo.registrar(any())
            } throws http(409)

            vm.registrar(registro, registro.clave)
            advanceUntilIdle()

            assertEquals(
                "El usuario o correo ya existe",
                vm.estado.value.error
            )
            assertFalse(vm.estado.value.cargando)
        }

    @Test
    fun `registro rechazado por servidor`() =
        probarRegistro { vm, repo ->

            coEvery {
                repo.registrar(any())
            } throws http(400)

            vm.registrar(registro, registro.clave)
            advanceUntilIdle()

            assertEquals(
                "Revisa los datos ingresados",
                vm.estado.value.error
            )
        }

    @Test
    fun `registro error HTTP inesperado`() =
        probarRegistro { vm, repo ->

            coEvery {
                repo.registrar(any())
            } throws http(500)

            vm.registrar(registro, registro.clave)
            advanceUntilIdle()

            assertEquals(
                "No se pudo registrar la cuenta",
                vm.estado.value.error
            )
        }

    @Test
    fun `registro sin conexion`() =
        probarRegistro { vm, repo ->

            coEvery {
                repo.registrar(any())
            } throws IOException()

            vm.registrar(registro, registro.clave)
            advanceUntilIdle()

            assertEquals(
                "Servidor no disponible",
                vm.estado.value.error
            )
        }

    @Test
    fun `registro error inesperado`() =
        probarRegistro { vm, repo ->

            coEvery {
                repo.registrar(any())
            } throws IllegalStateException()

            vm.registrar(registro, registro.clave)
            advanceUntilIdle()

            assertEquals(
                "Error al registrar",
                vm.estado.value.error
            )
        }

    @Test
    fun `recuperacion exitosa normaliza usuario`() =
        probarRecuperacion { vm, repo ->

            coEvery {
                repo.recuperar(recuperacion)
            } just Runs

            vm.recuperar(
                recuperacion.copy(
                    usuario = " cliente2026 "
                ),
                recuperacion.nuevaClave
            )

            assertTrue(vm.estado.value.cargando)

            advanceUntilIdle()

            assertTrue(vm.estado.value.completada)
            assertFalse(vm.estado.value.cargando)
            assertNull(vm.estado.value.error)

            coVerify(exactly = 1) {
                repo.recuperar(recuperacion)
            }

            vm.limpiar()

            assertEquals(
                RecuperacionEstado(),
                vm.estado.value
            )
        }

    @Test
    fun `recuperacion invalida no consulta servidor`() =
        probarRecuperacion { vm, repo ->

            vm.recuperar(
                EntradaRecuperacion("", "", ""),
                "otra"
            )

            assertTrue(
                vm.estado.value.errores.isNotEmpty()
            )

            coVerify(exactly = 0) {
                repo.recuperar(any())
            }
        }

    @Test
    fun `recuperacion evita envios duplicados`() =
        probarRecuperacion { vm, repo ->

            coEvery {
                repo.recuperar(any())
            } coAnswers {
                delay(100)
            }

            vm.recuperar(
                recuperacion, recuperacion.nuevaClave
            )

            vm.recuperar(
                recuperacion, recuperacion.nuevaClave
            )

            vm.limpiar()

            assertTrue(vm.estado.value.cargando)

            advanceUntilIdle()

            vm.recuperar(
                recuperacion, recuperacion.nuevaClave
            )

            advanceUntilIdle()

            assertTrue(vm.estado.value.completada)

            coVerify(exactly = 1) {
                repo.recuperar(any())
            }
        }

    @Test
    fun `recuperacion codigo incorrecto`() =
        probarRecuperacion { vm, repo ->

            coEvery {
                repo.recuperar(any())
            } throws http(401)

            vm.recuperar(
                recuperacion, recuperacion.nuevaClave
            )

            advanceUntilIdle()

            assertEquals(
                "Usuario o codigo incorrecto",
                vm.estado.value.error
            )
            assertFalse(vm.estado.value.completada)
        }

    @Test
    fun `recuperacion errores HTTP adicionales`() =
        probarRecuperacion { vm, repo ->

            val casos = mapOf(
                400 to "Revisa los datos ingresados",
                500 to "No se pudo recuperar la cuenta"
            )

            casos.forEach { (codigo, mensaje) ->

                coEvery {
                    repo.recuperar(any())
                } throws http(codigo)

                vm.recuperar(
                    recuperacion,
                    recuperacion.nuevaClave
                )

                advanceUntilIdle()

                assertEquals(
                    mensaje,
                    vm.estado.value.error
                )

                assertFalse(vm.estado.value.cargando)

                vm.limpiar()
            }
        }

    @Test
    fun `recuperacion errores de conexion e inesperados`() =
        probarRecuperacion { vm, repo ->

            val casos = listOf(
                IOException() to "Servidor no disponible",
                IllegalStateException() to
                    "Error de recuperacion"
            )

            casos.forEach { (error, mensaje) ->

                coEvery {
                    repo.recuperar(any())
                } throws error

                vm.recuperar(
                    recuperacion,
                    recuperacion.nuevaClave
                )

                advanceUntilIdle()

                assertEquals(
                    mensaje,
                    vm.estado.value.error
                )

                assertFalse(vm.estado.value.cargando)

                vm.limpiar()
            }
        }
}