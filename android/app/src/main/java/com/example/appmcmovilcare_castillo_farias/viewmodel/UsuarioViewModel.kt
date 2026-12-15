package com.example.appmcmovilcare_castillo_farias.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmcmovilcare_castillo_farias.data.model.*
import com.example.appmcmovilcare_castillo_farias.repository.*
import com.example.appmcmovilcare_castillo_farias.validation.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class UsuarioViewModel(
    private val repository: CareRepository,
    private val cuentaRepository: CuentaRepository? = null,
    private val token: String = "",
    private val onSesionVencida: () -> Unit = {}
) : ViewModel() {

    private val _perfil = MutableStateFlow(Perfil())
    val perfil = _perfil.asStateFlow()

    private val _errores =
        MutableStateFlow<Map<String, String>>(emptyMap())
    val errores = _errores.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _guardando = MutableStateFlow(false)
    val guardando = _guardando.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje = _mensaje.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando = _cargando.asStateFlow()

    private val _codigo = MutableStateFlow<String?>(null)
    val codigo = _codigo.asStateFlow()

    private val _errorCodigo = MutableStateFlow<String?>(null)
    val errorCodigo = _errorCodigo.asStateFlow()

    private val _generando = MutableStateFlow(false)
    val generando = _generando.asStateFlow()

    init {
        cargarPerfil()
    }

    fun cargarPerfil() {

        if (_cargando.value || _guardando.value) return

        _cargando.value = true

        viewModelScope.launch {
            try {

                val local = repository.perfil()
                _perfil.value = local

                cuentaRepository?.let {

                    val remoto = it.perfil(token)

                    _perfil.value = local.copy(
                        nombre = remoto.nombre,
                        correo = remoto.correo
                    )

                    repository.guardarPerfil(_perfil.value)
                }

                _error.value = null

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                if (e is HttpException && e.code() == 401) {
                    onSesionVencida()
                }

                _error.value =
                    "No se pudo sincronizar el perfil"

            } finally {
                _cargando.value = false
            }
        }
    }

    fun guardarPerfil(p: Perfil) {

        if (_guardando.value || _cargando.value) return

        _errores.value = if (cuentaRepository == null) {
            Validacion.perfil(p)
        } else {
            CuentaValidacion.perfil(
                EntradaPerfil(p.nombre, p.correo)
            ) + buildMap<String, String> {
                if (p.direccion.trim().length > 200) {
                    put("direccion", "Maximo 200 caracteres")
                }
            }
        }

        if (_errores.value.isNotEmpty()) return

        _guardando.value = true
        _error.value = null
        _mensaje.value = null

        viewModelScope.launch {
            try {

                val remoto = cuentaRepository?.actualizar(
                    token,
                    EntradaPerfil(
                        p.nombre.trim(),
                        p.correo.trim()
                    )
                )

                val actualizado = if (remoto != null) {
                    p.copy(
                        nombre = remoto.nombre,
                        correo = remoto.correo
                    )
                } else {
                    p
                }

                _perfil.value = actualizado

                repository.guardarPerfil(actualizado)

                _mensaje.value = if (remoto != null) {
                    "Perfil actualizado correctamente"
                } else {
                    "Operacion guardada"
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                if (e is HttpException && e.code() == 401) {
                    onSesionVencida()
                }

                _error.value = when (e) {
                    is HttpException -> when (e.code()) {
                        409 -> "El correo ya pertenece a otra cuenta"
                        400 -> "Revisa los datos ingresados"
                        else -> "No se pudo actualizar el perfil"
                    }
                    is IOException -> "Error de conexion o almacenamiento"
                    else -> "No se pudo guardar el perfil"
                }

            } finally {
                _guardando.value = false
            }
        }
    }

    fun generarCodigo(clave: String) {

        if (_generando.value) return

        if (clave.isBlank()) {
            _errorCodigo.value = "Ingresa tu contrasena actual"
            return
        }

        val repo = cuentaRepository ?: return

        _generando.value = true
        _errorCodigo.value = null
        _codigo.value = null

        viewModelScope.launch {
            try {

                _codigo.value =
                    repo.generarCodigo(token, clave)
                        .codigoRecuperacion

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _errorCodigo.value = when (e) {
                    is HttpException -> when (e.code()) {
                        401 -> "Contrasena incorrecta o sesion vencida"
                        else -> "No se pudo generar el codigo"
                    }
                    is IOException -> "Servidor no disponible"
                    else -> "Error al generar el codigo"
                }

            } finally {
                _generando.value = false
            }
        }
    }

    fun limpiarCodigo() {
        if (!_generando.value) {
            _codigo.value = null
            _errorCodigo.value = null
        }
    }
}