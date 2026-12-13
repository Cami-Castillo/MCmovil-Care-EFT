package com.example.appmcmovilcare_castillo_farias

import androidx.lifecycle.viewModelScope
import com.example.appmcmovilcare_castillo_farias.repository.CareRepository
import com.example.appmcmovilcare_castillo_farias.viewmodel.PreferenciasViewModel
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

@OptIn(ExperimentalCoroutinesApi::class)
class PreferenciasViewModelTest {

    @Test
    fun `cargar preferencia guardada`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        val repo = mockk<CareRepository>()

        coEvery { repo.preferencia() } returns false

        val vm = PreferenciasViewModel(repo)

        try {
            advanceUntilIdle()

            assertFalse(vm.mostrarDiagnosticos.value)
            assertNull(vm.error.value)

        } finally {
            vm.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `cambiar preferencia`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        val repo = mockk<CareRepository>()

        coEvery { repo.preferencia() } returns true
        coEvery { repo.preferencia(false) } returns Unit

        val vm = PreferenciasViewModel(repo)

        try {
            advanceUntilIdle()

            vm.cambiarPreferencia(false)
            advanceUntilIdle()

            assertFalse(vm.mostrarDiagnosticos.value)

            coVerify(exactly = 1) {
                repo.preferencia(false)
            }

        } finally {
            vm.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }
}