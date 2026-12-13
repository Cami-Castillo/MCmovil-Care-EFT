package com.example.appmcmovilcare_castillo_farias.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmcmovilcare_castillo_farias.data.model.Feriado
import com.example.appmcmovilcare_castillo_farias.repository.CareRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AgendaViewModel(
    private val repository: CareRepository
) : ViewModel() {

    private val _feriados = MutableStateFlow<List<Feriado>>(emptyList())
    val feriados = _feriados.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun cargarFeriados(year: Int) {
        viewModelScope.launch {
            try {
                _feriados.value = repository.feriados(year)
                _error.value = null

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _error.value = "No se pudo consultar la API externa. Reintenta."
            }
        }
    }
}