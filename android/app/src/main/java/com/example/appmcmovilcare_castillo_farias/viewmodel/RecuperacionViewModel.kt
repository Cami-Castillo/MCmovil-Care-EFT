package com.example.appmcmovilcare_castillo_farias.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmcmovilcare_castillo_farias.data.model.*
import com.example.appmcmovilcare_castillo_farias.repository.CuentaRepository
import com.example.appmcmovilcare_castillo_farias.validation.CuentaValidacion
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import retrofit2.HttpException
import java.io.IOException

data class RecuperacionEstado(
    val cargando: Boolean = false,
    val errores: Map<String, String> = emptyMap(),
    val error: String? = null,
    val completada: Boolean = false
)

class RecuperacionViewModel(
    private val repository: CuentaRepository = CuentaRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(RecuperacionEstado())
    val estado = _estado.asStateFlow()

    fun recuperar(
        datos: EntradaRecuperacion,
        confirmacion: String
    ) {

        if (_estado.value.cargando ||
            _estado.value.completada) return

        val errores = CuentaValidacion.recuperacion(
            datos, confirmacion
        )

        if (errores.isNotEmpty()) {
            _estado.value = RecuperacionEstado(errores = errores)
            return
        }

        _estado.value = RecuperacionEstado(cargando = true)

        viewModelScope.launch {

            try {

                repository.recuperar(
                    datos.copy(usuario = datos.usuario.trim())
                )

                _estado.value = RecuperacionEstado(
                    completada = true
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                val mensaje = when (e) {
                    is HttpException -> when (e.code()) {
                        401 -> "Usuario o codigo incorrecto"
                        400 -> "Revisa los datos ingresados"
                        else -> "No se pudo recuperar la cuenta"
                    }
                    is IOException -> "Servidor no disponible"
                    else -> "Error de recuperacion"
                }

                _estado.value = RecuperacionEstado(
                    error = mensaje
                )
            }
        }
    }

    fun limpiar() {
        if (!_estado.value.cargando) {
            _estado.value = RecuperacionEstado()
        }
    }
}