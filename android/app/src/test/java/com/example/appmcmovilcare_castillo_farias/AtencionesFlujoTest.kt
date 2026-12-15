package com.example.appmcmovilcare_castillo_farias

import com.example.appmcmovilcare_castillo_farias.data.model.*
import org.junit.Test
import org.junit.Assert.*
import java.time.Instant

class AtencionesFlujoTest {

    private val equipo = Equipo(
        id = "e1",
        nombre = "Notebook Lenovo",
        marca = "Lenovo",
        modelo = "IdeaPad 5",
        numeroSerie = "EFT2026001"
    )

    private val recibida = Atencion(
        id = 1,
        equipoId = "e1",
        estado = "Recibida"
    )

    private val diagnostico = recibida.copy(
        id = 2,
        estado = "Diagnóstico"
    )

    private val pendiente = recibida.copy(
        id = 3,
        estado = "Cotizada",
        autorizacion = "Pendiente"
    )

    private val aprobada = pendiente.copy(
        id = 4,
        autorizacion = "Aprobada"
    )

    private val rechazada = pendiente.copy(
        id = 5,
        autorizacion = "Rechazada"
    )

    private val reparacion = aprobada.copy(
        id = 6,
        estado = "En reparación"
    )

    private val finalizada = reparacion.copy(
        id = 7,
        estado = "Finalizada"
    )

    private val registros = listOf(
        finalizada, reparacion, rechazada,
        aprobada, pendiente, diagnostico, recibida
    )

    @Test
    fun accionRecibida() {
        assertEquals(
            AccionAtencion.DIAGNOSTICAR,
            AccionAtencion.desde(recibida)
        )
    }

    @Test
    fun accionDiagnostico() {
        assertEquals(
            AccionAtencion.COTIZAR,
            AccionAtencion.desde(diagnostico)
        )
    }

    @Test
    fun accionPendiente() {
        assertEquals(
            AccionAtencion.REVISAR,
            AccionAtencion.desde(pendiente)
        )
    }

    @Test
    fun accionAprobada() {
        assertEquals(
            AccionAtencion.REPARAR,
            AccionAtencion.desde(aprobada)
        )
    }

    @Test
    fun accionRechazada() {
        assertEquals(
            AccionAtencion.RECOTIZAR,
            AccionAtencion.desde(rechazada)
        )
    }

    @Test
    fun accionReparacion() {
        assertEquals(
            AccionAtencion.FINALIZAR,
            AccionAtencion.desde(reparacion)
        )
    }

    @Test
    fun accionFinalizada() {
        assertEquals(
            AccionAtencion.CONSULTAR,
            AccionAtencion.desde(finalizada)
        )
    }

    @Test
    fun filtrosPorEtapa() {

        val casos = mapOf(
            FiltroAtencion.RECIBIDAS to recibida,
            FiltroAtencion.DIAGNOSTICO to diagnostico,
            FiltroAtencion.PENDIENTES to pendiente,
            FiltroAtencion.APROBADAS to aprobada,
            FiltroAtencion.RECHAZADAS to rechazada,
            FiltroAtencion.REPARACION to reparacion,
            FiltroAtencion.FINALIZADAS to finalizada
        )

        casos.forEach { (filtro, esperado) ->

            assertEquals(
                listOf(esperado),
                registros.filter(filtro::coincide)
            )
        }
    }

    @Test
    fun activasExcluyenFinalizadas() {

        val resultado = registros.filter(
            FiltroAtencion.ACTIVAS::coincide
        )

        assertEquals(6, resultado.size)
        assertFalse(resultado.contains(finalizada))
    }

    @Test
    fun todasIncluyenHistorial() {

        assertEquals(
            7,
            registros.count(FiltroAtencion.TODAS::coincide)
        )
    }

    @Test
    fun buscarPorNombreSinDistinguirMayusculas() {

        val resultado = filtrarAtenciones(
            registros,
            listOf(equipo),
            FiltroAtencion.TODAS,
            "LENOVO",
            true
        )

        assertEquals(7, resultado.size)
    }

    @Test
    fun buscarPorNumeroAtencion() {

        val resultado = filtrarAtenciones(
            registros,
            listOf(equipo),
            FiltroAtencion.TODAS,
            "#4",
            true
        )

        assertEquals(listOf(aprobada), resultado)
    }

    @Test
    fun buscarPorNumeroSerie() {

        val resultado = filtrarAtenciones(
            registros,
            listOf(equipo),
            FiltroAtencion.TODAS,
            "EFT2026001",
            true
        )

        assertEquals(7, resultado.size)
    }

    @Test
    fun busquedaSinResultados() {

        val resultado = filtrarAtenciones(
            registros,
            listOf(equipo),
            FiltroAtencion.TODAS,
            "Equipo inexistente",
            true
        )

        assertTrue(resultado.isEmpty())
    }

    @Test
    fun ordenarMasAntiguasPrimero() {

        val resultado = filtrarAtenciones(
            registros,
            listOf(equipo),
            FiltroAtencion.TODAS,
            "",
            true
        )

        assertEquals(
            (1L..7L).toList(),
            resultado.map { it.id }
        )
    }

    @Test
    fun ordenarMasRecientesPrimero() {

        val resultado = filtrarAtenciones(
            registros,
            listOf(equipo),
            FiltroAtencion.TODAS,
            "",
            false
        )

        assertEquals(
            (7L downTo 1L).toList(),
            resultado.map { it.id }
        )
    }

    @Test
    fun combinarFiltroYBusqueda() {

        val resultado = filtrarAtenciones(
            registros,
            listOf(equipo),
            FiltroAtencion.APROBADAS,
            "Lenovo",
            true
        )

        assertEquals(listOf(aprobada), resultado)
    }

    @Test
    fun recuperarFechaDeIngreso() {

        val atencion = recibida.copy(
            historial = listOf(
                "2026-12-15T10:00:00Z | cliente | Creada | Recibida",
                "2026-12-15T11:00:00Z | tecnico | Actualizada | Diagnóstico"
            )
        )

        assertEquals(
            Instant.parse("2026-12-15T10:00:00Z"),
            atencion.fechaIngreso()
        )
    }

    @Test
    fun historialVacioSinFecha() {
        assertNull(recibida.fechaIngreso())
    }

    @Test
    fun historialConFechaInvalida() {

        val atencion = recibida.copy(
            historial = listOf(
                "invalida | cliente | Creada | Recibida"
            )
        )

        assertNull(atencion.fechaIngreso())
    }
}