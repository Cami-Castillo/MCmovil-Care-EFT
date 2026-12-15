package com.example.appmcmovilcare_castillo_farias.ui.screens

import com.example.appmcmovilcare_castillo_farias.validation.Validacion

import com.example.appmcmovilcare_castillo_farias.data.model.*
import com.example.appmcmovilcare_castillo_farias.data.remote.*
import com.example.appmcmovilcare_castillo_farias.repository.*

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.*
import coil.compose.AsyncImage
import com.example.appmcmovilcare_castillo_farias.BuildConfig
import com.example.appmcmovilcare_castillo_farias.R
import com.example.appmcmovilcare_castillo_farias.ui.components.AdjuntoImagen
import com.example.appmcmovilcare_castillo_farias.viewmodel.CareViewModel

import java.time.LocalDate
import java.time.format.DateTimeFormatter

import com.example.appmcmovilcare_castillo_farias.ui.components.*

@Composable
fun AtencionForm(
    s: CareState,
    a: Atencion,
    onGuardar: (Atencion) -> Unit,
    onVolver: () -> Unit,
    cliente: Boolean = false,
    tecnico: Boolean = false,
    recepcionista: Boolean = false,
    foto: @Composable () -> Unit = {},
) {
    var equipoId by rememberSaveable(a.id) { mutableStateOf(a.equipoId) }
    var servicio by rememberSaveable(a.id) { mutableStateOf(a.tipoServicio) }
    var descripcion by rememberSaveable(a.id) { mutableStateOf(a.descripcion) }
    var correo by rememberSaveable(a.id) { mutableStateOf(a.correoContacto) }
    var estado by rememberSaveable(a.id) { mutableStateOf(a.estado) }
    var importe by rememberSaveable(a.id) { mutableStateOf(a.importe.toString()) }
    var informe by rememberSaveable(a.id) { mutableStateOf(a.informe) }
    var garantia by rememberSaveable(a.id) { mutableStateOf(a.garantiaHasta) }
    var mantenimiento by rememberSaveable(a.id) { mutableStateOf(a.mantenimiento) }
    val nueva = a.id == 0L
    val editarSolicitud = nueva || (!tecnico && !cliente)
    val editarTecnico = !nueva && !cliente && !recepcionista

    fun mostrarFecha(valor: String): String =
        runCatching {
            LocalDate.parse(valor).format(
                DateTimeFormatter.ofPattern("dd-MM-yy")
            )
        }.getOrDefault(valor)

    var pendiente by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(s.revision, s.guardando) {
        if (pendiente != null && s.revision > pendiente!! && !s.guardando) {
            onVolver()
            pendiente = null
        }
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            if (a.id == 0L) "Nueva solicitud" else "Editar atención",
            style = MaterialTheme.typography.headlineSmall,
        )
        if (a.id == 0L) {
            Selector(
                "Equipo",
                equipoId,
                s.equipos.filter {
                    !it.propietario.isNullOrBlank()
                }.map { it.id to it.nombre },
                { equipoId = it }
            )
        } else {
            CampoSoloLectura(
                "Equipo asociado",
                s.equipos.find { it.id == equipoId }?.nombre
                    ?: equipoId
            )
        }
        ErrorCampo(s.errores["equipoId"])
        if (editarSolicitud) {
        Selector("Servicio", servicio, Validacion.servicios.map { it to it }, { servicio = it })
        Campo(
            "Descripción",
            descripcion,
            { descripcion = it },
            s.errores["descripcion"],
            "descripcion",
        )
        Campo("Correo de contacto", correo, { correo = it }, s.errores["correoContacto"], "correo")
        } else {
            CampoSoloLectura("Servicio", servicio)
            CampoSoloLectura("Descripción", descripcion)
            CampoSoloLectura("Correo de contacto", correo)
        }
        if (editarTecnico) {
            Text("Actualización técnica", style = MaterialTheme.typography.titleMedium)
            val estadosPermitidos = when (a.estado) {
                "Recibida" -> listOf("Recibida", "Diagnóstico", "Cotizada")
                "Diagnóstico" -> listOf("Diagnóstico", "Cotizada")
                "Cotizada" -> if (a.autorizacion == "Aprobada")
                    listOf("Cotizada", "En reparación")
                else
                    listOf("Cotizada")
                "En reparación" -> listOf("En reparación", "Finalizada")
                else -> listOf(a.estado)
            }

            Selector(
                "Estado",
                estado,
                estadosPermitidos.map { it to it },
                { estado = it }
            )
            Campo("Cotización CLP", importe, { importe = it }, s.errores["importe"], "importe")
            Campo("Informe", informe, { informe = it }, s.errores["informe"], "informe")
            CampoFecha(
                "Garantía hasta (DD-MM-AA)",
                garantia,
                { garantia = it },
                s.errores["garantiaHasta"]
            )
            CampoFecha(
                "Mantención (DD-MM-AA)",
                mantenimiento,
                { mantenimiento = it },
                s.errores["mantenimiento"]
            )
        } else if (!nueva) {

            Text(
                "Información técnica",
                style = MaterialTheme.typography.titleMedium
            )

            CampoSoloLectura("Estado", estado)
            CampoSoloLectura("Cotización CLP", importe)
            CampoSoloLectura("Informe técnico", informe)
            CampoSoloLectura("Garantía hasta", mostrarFecha(garantia))
            CampoSoloLectura("Mantención", mostrarFecha(mantenimiento))
            CampoSoloLectura(
                "Evidencia",
                if (a.evidencia.isNullOrBlank())
                    "Sin fotografía"
                else
                    "Fotografía registrada"
            )
        }

        if (!nueva) {
            CampoSoloLectura(
                "Autorización del cliente",
                a.autorizacion
            )
        }

        if (editarTecnico) foto()
        Button(
            enabled = !s.guardando && !s.cargando && !s.offline,
            onClick = {
                pendiente = s.revision
                onGuardar(
                    a.copy(
                        equipoId = equipoId,
                        tipoServicio = servicio,
                        descripcion = descripcion,
                        correoContacto = correo,
                        estado = estado,
                        importe = importe.replace(',', '.').toDoubleOrNull() ?: -1.0,
                        informe = informe,
                        garantiaHasta = garantia,
                        mantenimiento = mantenimiento,
                        evidencia = a.evidencia.orEmpty(),
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("guardar_atencion"),
        ) {
            Text(if (nueva) "Guardar solicitud" else "Guardar actualización")
        }
        TextButton(onClick = onVolver) { Text("Volver") }
    }
}

