package com.example.appmcmovilcare_castillo_farias.viewmodel

import com.example.appmcmovilcare_castillo_farias.data.model.*
import com.example.appmcmovilcare_castillo_farias.data.remote.*
import com.example.appmcmovilcare_castillo_farias.repository.*

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmcmovilcare_castillo_farias.BuildConfig
import com.example.appmcmovilcare_castillo_farias.data.local.LocalCache

import java.io.File
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*


class CareViewModel(
    app: Application,
    val sesion: Sesion,
    repository: CareRepository? = null,
    onSesionVencida: () -> Unit = {}
) : AndroidViewModel(app) {
    private val client = ClienteHttp.crear(sesion.token) {
        viewModelScope.launch(Dispatchers.Main) {
            onSesionVencida()
        }
    }
    private fun retrofit(url: String) =
        RetrofitInstance.crear(url, client)

    val repo = repository ?: RemoteCareRepository(
        retrofit(BuildConfig.CATALOGO_URL)
            .create(CatalogoApi::class.java),

        retrofit(BuildConfig.ATENCIONES_URL)
            .create(AtencionesApi::class.java),

        retrofit("https://date.nager.at/")
            .create(FeriadosApi::class.java),

        LocalCache(app, sesion.usuario)
    )
    internal val operaciones = EstadoCare(repo)
    val state = operaciones.state

    fun cargar() = operaciones.cargar(viewModelScope)

    fun subir(bytes: ByteArray, resultado: (String) -> Unit) =
        operaciones.escribir(viewModelScope, refrescar = false) {
            resultado(repo.subir(bytes))
        }

    val imagenes by lazy {
        coil.ImageLoader.Builder(app)
            .okHttpClient(client)
            .memoryCachePolicy(coil.request.CachePolicy.DISABLED)
            .diskCachePolicy(coil.request.CachePolicy.DISABLED)
            .build()
    }
    private val _foto = MutableStateFlow<String?>(null)
    val foto = _foto.asStateFlow()
    private val _ocupado = MutableStateFlow(false)
    val ocupado = _ocupado.asStateFlow()
    private val _errorFoto = MutableStateFlow<String?>(null)
    val errorFoto = _errorFoto.asStateFlow()
    var referenciaFoto: String = ""
        private set

    init {
        if (repository == null) {
            cargar()
        }
    }

    fun quitarFoto() {
        _foto.value = null
        referenciaFoto = ""
        _errorFoto.value = null
    }

    fun adjuntar(uri: Uri) {
        if (_ocupado.value || state.value.cargando || state.value.guardando) return
        _ocupado.value = true
        _errorFoto.value = null
        viewModelScope.launch {
            try {
                val bytes =
                    withContext(Dispatchers.IO) {
                        getApplication<Application>().contentResolver.openInputStream(uri)?.use {
                            input ->
                            val out = java.io.ByteArrayOutputStream()
                            val buf = ByteArray(8192)
                            var n = input.read(buf)
                            while (n != -1) {
                                require(out.size() + n <= 5 * 1024 * 1024) { "Máximo 5 MiB" }
                                out.write(buf, 0, n)
                                n = input.read(buf)
                            }
                            out.toByteArray()
                        } ?: error("No se pudo leer")
                    }
                require(bytes.size in 1..5 * 1024 * 1024) { "Imagen vacía o mayor a 5 MiB" }
                val app = getApplication<Application>()
                val nombre =
                    withContext(Dispatchers.IO) {
                        val carpeta = File(app.filesDir, "adjuntos").apply { mkdirs() }
                        File.createTempFile("foto_", ".img", carpeta)
                            .apply { writeBytes(bytes) }
                            .name
                    }
                subir(bytes) {
                    referenciaFoto = it
                    _foto.value = nombre
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorFoto.value = e.message ?: "No se pudo adjuntar la imagen"
            } finally {
                _ocupado.value = false
            }
        }
    }

    fun errorFoto(m: String) {
        _errorFoto.value = m
    }
}
