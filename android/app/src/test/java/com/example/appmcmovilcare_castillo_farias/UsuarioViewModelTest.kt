package com.example.appmcmovilcare_castillo_farias

import androidx.lifecycle.viewModelScope
import com.example.appmcmovilcare_castillo_farias.data.model.Perfil
import com.example.appmcmovilcare_castillo_farias.repository.CareRepository
import com.example.appmcmovilcare_castillo_farias.viewmodel.UsuarioViewModel
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

@OptIn(ExperimentalCoroutinesApi::class)
class UsuarioViewModelTest {

    @Test
    fun `guardar perfil valido`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        val repo = mockk<CareRepository>()

        val perfil = Perfil(
            "Camila Castillo",
            "camila@example.com",
            "Santiago Centro",
            true
        )

        coEvery { repo.perfil() } returns Perfil()
        coEvery { repo.guardarPerfil(perfil) } just Runs

        val vm = UsuarioViewModel(repo)

        try {
            advanceUntilIdle()

            vm.guardarPerfil(perfil)
            advanceUntilIdle()

            assertEquals(perfil, vm.perfil.value)
            assertTrue(vm.errores.value.isEmpty())

            coVerify(exactly = 1) {
                repo.guardarPerfil(perfil)
            }

        } finally {
            vm.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `no guardar perfil invalido`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        val repo = mockk<CareRepository>()

        coEvery { repo.perfil() } returns Perfil()

        val vm = UsuarioViewModel(repo)

        try {
            advanceUntilIdle()

            vm.guardarPerfil(Perfil())
            advanceUntilIdle()

            assertTrue(vm.errores.value.isNotEmpty())

            coVerify(exactly = 0) {
                repo.guardarPerfil(any())
            }

        } finally {
            vm.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }
}