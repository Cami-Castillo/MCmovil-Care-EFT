package com.example.appmcmovilcare_castillo_farias.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmcmovilcare_castillo_farias.repository.CareRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PreferenciasViewModel(
    private val repository: CareRepository
) : ViewModel() {

    private val _mostrarDiagnosticos = MutableStateFlow(true)
    val mostrarDiagnosticos = _mostrarDiagnosticos.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            try {
                _mostrarDiagnosticos.value = repository.preferencia()
                _error.value = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = "No se pudieron cargar las preferencias"
            }
        }
    }

    fun cambiarPreferencia(valor: Boolean) {
        viewModelScope.launch {
            try {
                repository.preferencia(valor)
                _mostrarDiagnosticos.value = valor
                _error.value = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = "No se pudo guardar la preferencia"
            }
        }
    }
}