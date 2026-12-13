package com.example.appmcmovilcare_castillo_farias

import com.example.appmcmovilcare_castillo_farias.data.model.Sesion
import com.example.appmcmovilcare_castillo_farias.repository.UsuarioRepository
import com.example.appmcmovilcare_castillo_farias.viewmodel.LoginViewModel
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import androidx.lifecycle.viewModelScope
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

@OptIn(ExperimentalCoroutinesApi::class)
class LoginTest {

    @Test
    fun `usuario y contrasena obligatorios`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        val repository = mockk<UsuarioRepository>()
        val vm = LoginViewModel(repository)

        try {
            vm.entrar("", "")

            assertEquals(
                "Completa usuario y contraseña",
                vm.estado.value.error
            )

            coVerify(exactly = 0) {
                repository.entrar(any(), any())
            }
        } finally {
            vm.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `inicio de sesion correcto`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        val repository = mockk<UsuarioRepository>()
        val sesion = Sesion("token-prueba", "admin", "ADMIN")

        coEvery {
            repository.entrar("admin", "clave")
        } returns sesion

        val vm = LoginViewModel(repository)

        try {
            vm.entrar("admin", "clave")
            advanceUntilIdle()

            assertEquals(sesion, vm.estado.value.sesion)
            assertFalse(vm.estado.value.cargando)
            assertNull(vm.estado.value.error)
        } finally {
            vm.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `error de conexion`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        val repository = mockk<UsuarioRepository>()

        coEvery {
            repository.entrar(any(), any())
        } throws java.io.IOException()

        val vm = LoginViewModel(repository)

        try {
            vm.entrar("admin", "clave")
            advanceUntilIdle()

            assertEquals(
                "No se pudo conectar con el servidor",
                vm.estado.value.error
            )

            assertNull(vm.estado.value.sesion)
            assertFalse(vm.estado.value.cargando)
        } finally {
            vm.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `cerrar sesion correctamente`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        val repository = mockk<UsuarioRepository>(relaxed = true)
        val sesion = Sesion("token-prueba", "admin", "ADMIN")

        coEvery {
            repository.entrar(any(), any())
        } returns sesion

        val vm = LoginViewModel(repository)

        try {
            vm.entrar("admin", "clave")
            advanceUntilIdle()

            vm.salir("token-prueba")
            advanceUntilIdle()

            assertNull(vm.estado.value.sesion)

            coVerify(exactly = 1) {
                repository.salir("token-prueba")
            }
        } finally {
            vm.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }
}