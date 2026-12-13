package com.example.appmcmovilcare_castillo_farias.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmcmovilcare_castillo_farias.data.model.Equipo
import com.example.appmcmovilcare_castillo_farias.repository.CareRepository
import com.example.appmcmovilcare_castillo_farias.validation.Validacion

class EquiposViewModel internal constructor(
    private val repository: CareRepository,
    private val operaciones: EstadoCare
) : ViewModel() {

    val state = operaciones.state

    fun guardarEquipo(e: Equipo) {

        val errores = Validacion.equipo(e)

        if (operaciones.invalido(errores)) return

        operaciones.escribir(viewModelScope) {
            repository.guardarEquipo(
                e.copy(
                    nombre = e.nombre.trim(),
                    marca = e.marca.trim(),
                    modelo = e.modelo.trim(),
                    numeroSerie = e.numeroSerie.trim(),
                    diagnostico = e.diagnostico.trim()
                )
            )
        }
    }

    fun eliminarEquipo(id: String) {
        operaciones.escribir(viewModelScope) {
            repository.eliminarEquipo(id)
        }
    }
}
