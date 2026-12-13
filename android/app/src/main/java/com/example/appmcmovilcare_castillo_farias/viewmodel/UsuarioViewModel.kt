package com.example.appmcmovilcare_castillo_farias.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmcmovilcare_castillo_farias.data.model.Perfil
import com.example.appmcmovilcare_castillo_farias.repository.CareRepository
import com.example.appmcmovilcare_castillo_farias.validation.Validacion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UsuarioViewModel(
    private val repository: CareRepository
) : ViewModel() {

    private val _perfil = MutableStateFlow(Perfil())
    val perfil = _perfil.asStateFlow()

    private val _errores = MutableStateFlow<Map<String, String>>(emptyMap())
    val errores = _errores.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _guardando = MutableStateFlow(false)
    val guardando = _guardando.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje = _mensaje.asStateFlow()

    init {
        cargarPerfil()
    }

    fun cargarPerfil() {
        viewModelScope.launch {
            try {
                _perfil.value = repository.perfil()
                _error.value = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = "No se pudo cargar el perfil"
            }
        }
    }

    fun guardarPerfil(p: Perfil) {

        if (_guardando.value) return

        _errores.value = Validacion.perfil(p)

        if (_errores.value.isNotEmpty()) return

        _guardando.value = true
        _error.value = null
        _mensaje.value = null

        viewModelScope.launch {
            try {
                repository.guardarPerfil(p)
                _perfil.value = p
                _mensaje.value = "Operación guardada"

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _error.value = "No se pudo guardar el perfil"

            } finally {
                _guardando.value = false
            }
        }
    }
}