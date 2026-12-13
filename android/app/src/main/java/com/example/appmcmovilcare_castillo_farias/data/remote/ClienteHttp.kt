package com.example.appmcmovilcare_castillo_farias.data.remote

import com.example.appmcmovilcare_castillo_farias.BuildConfig
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

object ClienteHttp {

    fun crear(
        token: String,
        onSesionVencida: () -> Unit
    ): OkHttpClient {

        val servidores = listOf(
            BuildConfig.CATALOGO_URL,
            BuildConfig.ATENCIONES_URL
        ).map { it.toHttpUrl() }

        return OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .followRedirects(false)
            .addInterceptor { chain ->

                val solicitud = chain.request()
                val url = solicitud.url

                val interno = servidores.any {
                    it.scheme == url.scheme &&
                            it.host == url.host &&
                            it.port == url.port
                }

                val peticion = if (interno) {
                    solicitud.newBuilder()
                        .header("Authorization", "Bearer $token")
                        .build()
                } else {
                    solicitud
                }

                val respuesta = chain.proceed(peticion)

                if (interno && respuesta.code == 401) {
                    onSesionVencida()
                }

                respuesta
            }
            .build()
    }
}