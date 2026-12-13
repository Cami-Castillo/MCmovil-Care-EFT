package com.example.appmcmovilcare_castillo_farias

import com.example.appmcmovilcare_castillo_farias.data.model.Feriado
import com.example.appmcmovilcare_castillo_farias.repository.CareRepository
import com.example.appmcmovilcare_castillo_farias.viewmodel.AgendaViewModel
import androidx.lifecycle.viewModelScope
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class AgendaViewModelTest {

    @Test
    fun `cargar feriados correctamente`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        val repo = mockk<CareRepository>()

        val feriados = listOf(
            Feriado("2026-12-25", "Navidad")
        )

        coEvery { repo.feriados(2026) } returns feriados

        val vm = AgendaViewModel(repo)

        try {
            vm.cargarFeriados(2026)
            advanceUntilIdle()

            assertEquals(feriados, vm.feriados.value)
            assertNull(vm.error.value)
        } finally {
            vm.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `error de conexion API externa`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        val repo = mockk<CareRepository>()

        coEvery { repo.feriados(any()) } throws IOException()

        val vm = AgendaViewModel(repo)

        try {
            vm.cargarFeriados(2026)
            advanceUntilIdle()

            assertNotNull(vm.error.value)
        } finally {
            vm.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `cancelacion no genera error`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        val repo = mockk<CareRepository>()

        coEvery {
            repo.feriados(any())
        } throws CancellationException()

        val vm = AgendaViewModel(repo)

        try {
            vm.cargarFeriados(2026)
            advanceUntilIdle()

            assertNull(vm.error.value)
        } finally {
            vm.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }
}