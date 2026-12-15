package com.example.appmcmovilcare_castillo_farias.data.model

import java.time.Instant

enum class FiltroAtencion(val etiqueta: String) {

    ACTIVAS("Trabajos activos"),
    TODAS("Todas las atenciones"),
    RECIBIDAS("Por diagnosticar"),
    DIAGNOSTICO("En diagnóstico"),
    PENDIENTES("Esperando autorización"),
    APROBADAS("Listas para reparar"),
    RECHAZADAS("Cotizaciones rechazadas"),
    REPARACION("En reparación"),
    FINALIZADAS("Historial de servicios");

    fun coincide(a: Atencion): Boolean = when (this) {
        ACTIVAS -> a.estado != "Finalizada"
        TODAS -> true
        RECIBIDAS -> a.estado == "Recibida"
        DIAGNOSTICO -> a.estado == "Diagnóstico"
        PENDIENTES ->
            a.estado == "Cotizada" && a.autorizacion == "Pendiente"
        APROBADAS ->
            a.estado == "Cotizada" && a.autorizacion == "Aprobada"
        RECHAZADAS ->
            a.estado == "Cotizada" && a.autorizacion == "Rechazada"
        REPARACION -> a.estado == "En reparación"
        FINALIZADAS -> a.estado == "Finalizada"
    }
}

fun Atencion.fechaIngreso(): Instant? =
    historial.firstNotNullOfOrNull { registro ->
        if (registro.contains(" | Creada | ")) {
            runCatching {
                Instant.parse(registro.substringBefore(" | "))
            }.getOrNull()
        } else null
    }

fun filtrarAtenciones(
    atenciones: List<Atencion>,
    equipos: List<Equipo>,
    filtro: FiltroAtencion,
    busqueda: String,
    antiguasPrimero: Boolean
): List<Atencion> {

    val equiposPorId = equipos.associateBy { it.id }
    val consulta = busqueda.trim().removePrefix("#")

    val resultado = atenciones.filter { a ->

        val equipo = equiposPorId[a.equipoId]

        filtro.coincide(a) &&
            (consulta.isBlank() ||
                listOf(
                    a.id.toString(),
                    equipo?.nombre.orEmpty(),
                    equipo?.marca.orEmpty(),
                    equipo?.modelo.orEmpty(),
                    equipo?.numeroSerie.orEmpty(),
                    a.descripcion
                ).any { it.contains(consulta, ignoreCase = true) })
    }

    // El identificador correlativo representa el orden de registro.
    return if (antiguasPrimero)
        resultado.sortedBy { it.id }
    else
        resultado.sortedByDescending { it.id }
}