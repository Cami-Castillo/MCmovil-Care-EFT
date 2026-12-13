package com.example.appmcmovilcare_castillo_farias

import com.example.appmcmovilcare_castillo_farias.data.model.*
import com.example.appmcmovilcare_castillo_farias.data.remote.*
import com.example.appmcmovilcare_castillo_farias.repository.*
import com.example.appmcmovilcare_castillo_farias.viewmodel.CareViewModel
import com.example.appmcmovilcare_castillo_farias.viewmodel.EquiposViewModel
import com.example.appmcmovilcare_castillo_farias.viewmodel.AtencionesViewModel
import android.app.Application
import androidx.lifecycle.viewModelScope

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.*
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response
@OptIn(ExperimentalCoroutinesApi::class)
private fun probar(
    bloque: suspend TestScope.() -> Unit
) = runTest {
    Dispatchers.setMain(StandardTestDispatcher(testScheduler))

    try {
        bloque()
    } finally {
        Dispatchers.resetMain()
    }
}

private data class PantallasPrueba(
    val care: CareViewModel,
    val equipos: EquiposViewModel,
    val atenciones: AtencionesViewModel
)

private fun TestScope.crearViewModel(
    repository: CareRepository
): PantallasPrueba {

    val vm = CareViewModel(
        app = mockk<Application>(relaxed = true),
        sesion = Sesion("token-prueba", "admin", "ADMIN"),
        repository = repository
    )

    val equipos = EquiposViewModel(repository, vm.operaciones)
    val atenciones = AtencionesViewModel(repository, vm.operaciones)

    backgroundScope.coroutineContext[Job]?.invokeOnCompletion {
        vm.viewModelScope.cancel()
        equipos.viewModelScope.cancel()
        atenciones.viewModelScope.cancel()
    }

    return PantallasPrueba(vm, equipos, atenciones)
}
@OptIn(ExperimentalCoroutinesApi::class)
class CareViewModelTest :
    FunSpec({
        val e = Equipo("e1", "Notebook", "HP", "Pavilion", "123", "Recibido", "Pendiente")
        val a =
            Atencion(
                equipoId = "e1",
                descripcion = "No enciende al conectar el cargador",
                correoContacto = "cliente@example.cl",
            )
        val p = Perfil("Cliente", "prueba@example.cl", "Dirección ficticia", true)
        fun repo(): CareRepository = mockk {
            coEvery { equipos() } returns Datos(listOf(e))
            coEvery { atenciones() } returns Datos(listOf(a.copy(id = 1)))
            coEvery { perfil() } returns p
            coEvery { preferencia() } returns true
            coEvery { guardarEquipo(any()) } just Runs
            coEvery { guardarAtencion(any()) } just Runs
            coEvery { eliminarEquipo(any()) } just Runs
            coEvery { eliminarAtencion(any()) } just Runs
            coEvery { autorizar(any(), any()) } just Runs
            coEvery { guardarPerfil(any()) } just Runs
            coEvery { preferencia(any()) } just Runs
            coEvery { subir(any()) } returns "foto.img"
            coEvery { feriados(any()) } returns emptyList()
        }
        test("carga y bloquea cargas duplicadas") {
            probar {
                val r = repo()
                val c = crearViewModel(r)

                c.care.cargar()
                c.care.cargar()

                c.care.state.value.cargando shouldBe true

                advanceUntilIdle()

                c.care.state.value.equipos.size shouldBe 1
                c.care.state.value.cargando shouldBe false

                coVerify(exactly = 1) {
                    r.equipos()
                }
            }
        }
        test("guardar equipo y atencion y eliminar y autorizar") {
            probar {
                val r = repo()
                val c = crearViewModel(r)
                c.care.cargar()
                advanceUntilIdle()
                c.equipos.guardarEquipo(e)
                advanceUntilIdle()
                c.atenciones.guardarAtencion(a)
                advanceUntilIdle()
                c.atenciones.eliminarAtencion(1)
                advanceUntilIdle()
                c.equipos.eliminarEquipo("e1")
                advanceUntilIdle()
                c.atenciones.autorizar(1, "Aprobada")
                advanceUntilIdle()
                c.care.state.value.revision shouldBe 5
                coVerify {
                    r.guardarEquipo(any())
                    r.guardarAtencion(any())
                    r.eliminarAtencion(1)
                    r.eliminarEquipo("e1")
                    r.autorizar(1, "Aprobada")
                }
            }
        }
        test("invalidos no se envian") {
            probar {
                val r = repo()
                val c = crearViewModel(r)

                c.equipos.guardarEquipo(Equipo())
                c.atenciones.guardarAtencion(Atencion())
                c.atenciones.autorizar(1, "malo")

                advanceUntilIdle()

                c.care.state.value.errores.isNotEmpty() shouldBe true

                coVerify(exactly = 0) {
                    r.guardarEquipo(any())
                    r.guardarAtencion(any())
                    r.autorizar(any(), any())
                }
            }
        }
        test("subir imagen") {
            probar {
                val r = repo()
                val c = crearViewModel(r)

                var nombre = ""

                c.care.subir(byteArrayOf(1)) { nombre = it }

                advanceUntilIdle()

                nombre shouldBe "foto.img"
            }
        }

        test("modo cache bloquea escritura") {
            probar {
                val r = repo()

                coEvery { r.equipos() } returns Datos(listOf(e), true)

                val c = crearViewModel(r)

                c.care.cargar()
                advanceUntilIdle()

                c.equipos.eliminarEquipo("e1")
                advanceUntilIdle()

                c.care.state.value.error!! shouldContain "Sin conexión"

                coVerify(exactly = 0) {
                    r.eliminarEquipo(any())
                }
            }
        }
        test("guardado exitoso con refresco fallido") {
            probar {
                val r = repo()
                coEvery { r.equipos() } throws IOException()
                val c = crearViewModel(r)
                c.equipos.guardarEquipo(e)
                advanceUntilIdle()
                c.care.state.value.revision shouldBe 1
                c.care.state.value.error!! shouldContain "Se guardó"
            }
        }
        test("evita doble envio") {
            probar {
                val r = repo()
                coEvery { r.guardarEquipo(any()) } coAnswers { delay(100) }
                val c = crearViewModel(r)
                c.equipos.guardarEquipo(e)
                c.equipos.guardarEquipo(e)
                advanceUntilIdle()
                coVerify(exactly = 1) { r.guardarEquipo(any()) }
            }
        }
        for (code in listOf(400, 404, 409, 503, 500)) test("error HTTP $code") {
            probar {
                val r = repo()
                coEvery { r.equipos() } throws
                    HttpException(Response.error<Any>(code, "error".toResponseBody()))
                val c = crearViewModel(r)
                c.care.cargar()
                advanceUntilIdle()
                c.care.state.value.error!!.isNotBlank() shouldBe true
                c.care.state.value.cargando shouldBe false
            }
        }
        test("IOException de carga") {
            probar {
                val r = repo()
                coEvery { r.equipos() } throws IOException()
                val c = crearViewModel(r)
                c.care.cargar()
                advanceUntilIdle()
                c.care.state.value.error!! shouldContain "conexión"
            }
        }
        test("excepcion inesperada escritura") {
            probar {
                val r = repo()
                coEvery { r.guardarEquipo(any()) } throws IllegalStateException()
                val c = crearViewModel(r)
                c.equipos.guardarEquipo(e)
                advanceUntilIdle()
                c.care.state.value.error!! shouldContain "completar"
                c.care.state.value.guardando shouldBe false
            }
        }
        test("cancelacion no se transforma en error de usuario") {
            probar {
                val r = repo()
                coEvery { r.equipos() } throws CancellationException()
                val c = crearViewModel(r)
                c.care.cargar()
                advanceUntilIdle()
                c.care.state.value.error shouldBe null
                c.care.state.value.cargando shouldBe false
            }
        }
        test("cancelacion de envio libera guardando") {
            probar {
                val r = repo()
                coEvery { r.guardarEquipo(any()) } throws CancellationException()
                val c = crearViewModel(r)
                c.equipos.guardarEquipo(e)
                advanceUntilIdle()
                c.care.state.value.error shouldBe null
                c.care.state.value.guardando shouldBe false
            }
        }
        test("cancelacion refresco mantiene operacion guardada") {
            probar {
                val r = repo()
                coEvery { r.equipos() } throws CancellationException()
                val c = crearViewModel(r)
                c.equipos.guardarEquipo(e)
                advanceUntilIdle()
                c.care.state.value.revision shouldBe 1
                c.care.state.value.error shouldBe null
            }
        }

    })
