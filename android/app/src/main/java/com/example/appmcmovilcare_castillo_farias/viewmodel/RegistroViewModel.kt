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

data class RegistroEstado(
    val cargando: Boolean = false,
    val errores: Map<String, String> = emptyMap(),
    val error: String? = null,
    val codigo: String? = null
)

class RegistroViewModel(
    private val repository: CuentaRepository = CuentaRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(RegistroEstado())
    val estado = _estado.asStateFlow()

    fun registrar(
        datos: EntradaRegistro,
        confirmacion: String
    ) {

        if (_estado.value.cargando ||
            _estado.value.codigo != null) return

        val errores = CuentaValidacion.registro(
            datos, confirmacion
        )

        if (errores.isNotEmpty()) {
            _estado.value = RegistroEstado(errores = errores)
            return
        }

        _estado.value = RegistroEstado(cargando = true)

        viewModelScope.launch {

            try {

                val resultado = repository.registrar(
                    datos.copy(
                        usuario = datos.usuario.trim(),
                        nombre = datos.nombre.trim(),
                        correo = datos.correo.trim()
                    )
                )

                _estado.value = RegistroEstado(
                    codigo = resultado.codigoRecuperacion
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                val mensaje = when (e) {
                    is HttpException -> when (e.code()) {
                        409 -> "El usuario o correo ya existe"
                        400 -> "Revisa los datos ingresados"
                        else -> "No se pudo registrar la cuenta"
                    }
                    is IOException -> "Servidor no disponible"
                    else -> "Error al registrar"
                }

                _estado.value = RegistroEstado(error = mensaje)
            }
        }
    }

    fun limpiar() {
        if (!_estado.value.cargando) {
            _estado.value = RegistroEstado()
        }
    }
}