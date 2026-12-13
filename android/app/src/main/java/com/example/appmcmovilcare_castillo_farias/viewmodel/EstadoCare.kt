package com.example.appmcmovilcare_castillo_farias.viewmodel

import com.example.appmcmovilcare_castillo_farias.data.model.CareState
import com.example.appmcmovilcare_castillo_farias.repository.CareRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

// Estado compartido por equipos y atenciones durante una sesión.
internal class EstadoCare(private val repo: CareRepository) {
    private val _state = MutableStateFlow(CareState())
    val state = _state.asStateFlow()

    fun cargar(scope: CoroutineScope) {
        if (state.value.cargando || state.value.guardando) return
        _state.update { it.copy(cargando = true, error = null) }
        scope.launch {
            try {
                refrescar()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                fallo(e)
            } finally {
                _state.update { it.copy(cargando = false) }
            }
        }
    }

    private suspend fun refrescar() {
        val equipos = repo.equipos()
        val atenciones = repo.atenciones()
        _state.update {
            it.copy(
                equipos = equipos.items,
                atenciones = atenciones.items,
                offline = equipos.cache || atenciones.cache,
            )
        }
    }
    fun invalido(errores: Map<String, String>): Boolean {
        _state.update { it.copy(errores = errores) }
        return errores.isNotEmpty()
    }

    fun escribir(scope: CoroutineScope, refrescar: Boolean = true, accion: suspend () -> Unit) {
        if (state.value.guardando || state.value.cargando) return
        if (refrescar && state.value.offline) {
            _state.update {
                it.copy(error = "Sin conexión: consulta disponible, cambios deshabilitados")
            }
            return
        }
        _state.update { it.copy(guardando = true, error = null, mensaje = null) }
        scope.launch {
            try {
                accion()
                _state.update {
                    it.copy(revision = it.revision + 1, mensaje = "Operación guardada")
                }
                if (refrescar)
                    try {
                        refrescar()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        _state.update {
                            it.copy(
                                error =
                                    "Se guardó, pero no se pudo refrescar. Actualiza antes de repetir."
                            )
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                fallo(e)
            } finally {
                _state.update { it.copy(guardando = false) }
            }
        }
    }

    private fun fallo(e: Exception) {
        val mensaje =
            when (e) {
                is HttpException ->
                    when (e.code()) {
                        400 -> "Revisa los datos enviados"
                        404 -> "El registro ya no existe"
                        409 -> "No puedes eliminar un equipo con atenciones"
                        503 -> "El otro microservicio no está disponible"
                        else -> "Error del servidor HTTP ${e.code()}"
                    }
                is IOException -> "No hay conexión. Actualiza antes de repetir un envío."
                else -> "No se pudo completar la operación"
            }
        _state.update { it.copy(error = mensaje) }
    }
}
