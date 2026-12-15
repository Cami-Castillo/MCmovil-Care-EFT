package com.example.appmcmovilcare_castillo_farias.data.model

enum class AccionAtencion(val etiqueta: String) {

    DIAGNOSTICAR("Diagnosticar y cotizar"),
    COTIZAR("Completar diagnóstico"),
    REVISAR("Revisar cotización"),
    RECOTIZAR("Reformular cotización"),
    REPARAR("Iniciar reparación"),
    FINALIZAR("Finalizar reparación"),
    CONSULTAR("Consultar historial");

    companion object {

        fun desde(a: Atencion): AccionAtencion =
            when (a.estado) {

                "Recibida" -> DIAGNOSTICAR
                "Diagnóstico" -> COTIZAR

                "Cotizada" -> when (a.autorizacion) {
                    "Aprobada" -> REPARAR
                    "Rechazada" -> RECOTIZAR
                    else -> REVISAR
                }

                "En reparación" -> FINALIZAR
                else -> CONSULTAR
            }
    }
}