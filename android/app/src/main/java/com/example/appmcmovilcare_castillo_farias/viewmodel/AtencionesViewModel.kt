package com.example.appmcmovilcare_castillo_farias.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmcmovilcare_castillo_farias.data.model.Atencion
import com.example.appmcmovilcare_castillo_farias.repository.CareRepository
import com.example.appmcmovilcare_castillo_farias.validation.Validacion

class AtencionesViewModel internal constructor(
    private val repository: CareRepository,
    private val operaciones: EstadoCare
) : ViewModel() {

    val state = operaciones.state

    fun guardarAtencion(a: Atencion) {

        val errores = Validacion.atencion(
            a,
            state.value.equipos.map { it.id }.toSet()
        )

        if (operaciones.invalido(errores)) return

        operaciones.escribir(viewModelScope) {
            repository.guardarAtencion(
                a.copy(
                    descripcion = a.descripcion.trim(),
                    correoContacto = a.correoContacto.trim()
                )
            )
        }
    }

    fun eliminarAtencion(id: Long) {
        operaciones.escribir(viewModelScope) {
            repository.eliminarAtencion(id)
        }
    }

    fun autorizar(id: Long, valor: String) {

        val errores = if (valor in Validacion.autorizaciones) {
            emptyMap()
        } else {
            mapOf("autorizacion" to "Valor inválido")
        }

        if (operaciones.invalido(errores)) return

        operaciones.escribir(viewModelScope) {
            repository.autorizar(id, valor)
        }
    }
}
