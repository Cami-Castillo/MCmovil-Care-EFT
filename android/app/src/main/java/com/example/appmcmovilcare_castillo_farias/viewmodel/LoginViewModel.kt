package com.example.appmcmovilcare_castillo_farias.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewModelScope
import com.example.appmcmovilcare_castillo_farias.BuildConfig
import com.example.appmcmovilcare_castillo_farias.data.remote.SesionApi
import com.example.appmcmovilcare_castillo_farias.data.model.LoginEstado
import com.example.appmcmovilcare_castillo_farias.repository.UsuarioRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

class LoginViewModel(
    private val repository: UsuarioRepository = crearRepository()
) : ViewModel() {

    val pantallas = ViewModelStore()

    private val _estado = MutableStateFlow(LoginEstado())
    val estado = _estado.asStateFlow()

    fun entrar(usuario: String, clave: String) {

        if (_estado.value.cargando || _estado.value.sesion != null) return

        if (usuario.isBlank() || clave.isBlank()) {
            _estado.update {
                it.copy(error = "Completa usuario y contraseña")
            }
            return
        }

        _estado.update {
            it.copy(cargando = true, error = null)
        }

        viewModelScope.launch {
            try {
                val sesion = repository.entrar(usuario, clave)

                _estado.value = LoginEstado(sesion = sesion)

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                val mensaje = when (e) {
                    is HttpException ->
                        if (e.code() == 401)
                            "Usuario o contraseña incorrectos"
                        else
                            "El servicio de acceso no está disponible"

                    is IOException ->
                        "No se pudo conectar con el servidor"

                    else ->
                        "No se pudo iniciar sesión"
                }

                _estado.value = LoginEstado(error = mensaje)
            }
        }
    }

    fun salir(token: String, vencida: Boolean = false) {

        if (_estado.value.sesion?.token != token) return

        _estado.value = LoginEstado(
            error = if (vencida)
                "La sesión terminó. Vuelve a ingresar."
            else null
        )

        pantallas.clear()

        if (!vencida) {
            viewModelScope.launch {
                try {
                    repository.salir(token)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // La sesión local ya fue cerrada.
                }
            }
        }
    }

    override fun onCleared() {
        pantallas.clear()
        super.onCleared()
    }
}

private fun crearRepository(): UsuarioRepository {

    val cliente = OkHttpClient.Builder()
        .callTimeout(12, TimeUnit.SECONDS)
        .followRedirects(false)
        .build()

    val api = Retrofit.Builder()
        .baseUrl(BuildConfig.CATALOGO_URL)
        .client(cliente)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(SesionApi::class.java)

    return UsuarioRepository(api)
}