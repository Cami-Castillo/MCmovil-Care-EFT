package com.example.appmcmovilcare_castillo_farias.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

import com.example.appmcmovilcare_castillo_farias.data.model.*
import com.example.appmcmovilcare_castillo_farias.ui.components.*
import com.example.appmcmovilcare_castillo_farias.validation.Validacion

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

    val nueva = a.id == 0L

    val accion = AccionAtencion.desde(a)

    val editarSolicitud =
        nueva || (!tecnico && !cliente &&
            a.estado == "Recibida")

    val editarTecnico =
        !nueva && !cliente && !recepcionista

    val soloConsulta =
        !nueva && a.estado == "Finalizada"

    val habilitado =
        !s.guardando && !s.cargando && !s.offline

    var equipoId by rememberSaveable(a.id) {
        mutableStateOf(a.equipoId)
    }

    var servicio by rememberSaveable(a.id) {
        mutableStateOf(a.tipoServicio)
    }

    var descripcion by rememberSaveable(a.id) {
        mutableStateOf(a.descripcion)
    }

    var correo by rememberSaveable(a.id) {
        mutableStateOf(a.correoContacto)
    }

    var importe by rememberSaveable(a.id) {
        mutableStateOf(a.importe.toString())
    }

    var informe by rememberSaveable(a.id) {
        mutableStateOf(
            a.informe.takeUnless { it == "Pendiente" }.orEmpty()
        )
    }

    var informeFinal by rememberSaveable(a.id) {
        mutableStateOf("")
    }

    var garantia by rememberSaveable(a.id) {
        mutableStateOf(a.garantiaHasta)
    }

    var mantenimiento by rememberSaveable(a.id) {
        mutableStateOf(a.mantenimiento)
    }

    var errorLocal by rememberSaveable(a.id) {
        mutableStateOf("")
    }

    var pendiente by remember {
        mutableStateOf<Int?>(null)
    }

    LaunchedEffect(s.revision, s.guardando) {

        if (pendiente != null &&
            s.revision > pendiente!! &&
            !s.guardando
        ) {
            pendiente = null
            onVolver()
        }
    }

    fun guardar(
        destino: String,
        monto: Double = a.importe,
        detalle: String = a.informe
    ) {

        errorLocal = ""

        pendiente = s.revision

        onGuardar(
            a.copy(
                equipoId = equipoId,
                tipoServicio = servicio,
                descripcion = descripcion,
                correoContacto = correo,
                estado = destino,
                importe = monto,
                informe = detalle,
                garantiaHasta = garantia,
                mantenimiento = mantenimiento,
                evidencia = a.evidencia.orEmpty()
            )
        )
    }

    fun cotizar() {

        val monto = importe.replace(',', '.').toDoubleOrNull()

        if (informe.trim().length < 10) {
            errorLocal = "Describe el diagnóstico técnico."
            return
        }

        if (monto == null || !monto.isFinite() ||
            monto <= 0.0 || monto > 100000000.0
        ) {
            errorLocal = "Ingresa un importe válido mayor a cero."
            return
        }

        if (accion == AccionAtencion.RECOTIZAR &&
            monto == a.importe
        ) {
            errorLocal =
                "Modifica el importe para solicitar una nueva autorización."
            return
        }

        guardar(
            "Cotizada",
            monto,
            informe.trim()
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = when {
                nueva -> "Nueva solicitud"
                soloConsulta -> "Historial de atención"
                editarTecnico -> accion.etiqueta
                else -> "Información de atención"
            },
            style = MaterialTheme.typography.headlineSmall
        )

        if (!nueva) {

            Text(
                "Atención #${a.id}",
                style = MaterialTheme.typography.titleMedium
            )

            EstadoVisual(a.estado)

            CampoSoloLectura(
                "Autorización",
                a.autorizacion
            )
        }

        if (nueva) {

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
                s.equipos.find {
                    it.id == equipoId
                }?.nombre ?: equipoId
            )
        }

        ErrorCampo(s.errores["equipoId"])

        if (editarSolicitud) {

            Selector(
                "Servicio",
                servicio,
                Validacion.servicios.map { it to it },
                { servicio = it }
            )

            Campo(
                "Descripción",
                descripcion,
                { descripcion = it },
                s.errores["descripcion"],
                "descripcion"
            )

            Campo(
                "Correo de contacto",
                correo,
                { correo = it },
                s.errores["correoContacto"],
                "correo"
            )

        } else {

            CampoSoloLectura("Servicio", servicio)
            CampoSoloLectura("Problema informado", descripcion)
            CampoSoloLectura("Correo de contacto", correo)
        }

        if (nueva) {

            Button(
                enabled = habilitado,
                onClick = { guardar("Recibida") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("guardar_atencion")
            ) {
                Text("Guardar solicitud")
            }

        } else if (editarTecnico && !soloConsulta) {

            HorizontalDivider()

            when (accion) {

                AccionAtencion.DIAGNOSTICAR,
                AccionAtencion.COTIZAR,
                AccionAtencion.RECOTIZAR,
                AccionAtencion.REVISAR -> {

                    Text(
                        "Diagnóstico y presupuesto",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Campo(
                        "Diagnóstico y reparación propuesta",
                        informe,
                        { informe = it },
                        s.errores["informe"],
                        "informe"
                    )

                    Campo(
                        "Cotización CLP",
                        importe,
                        { importe = it },
                        s.errores["importe"],
                        "importe"
                    )

                    foto()

                    if (accion == AccionAtencion.DIAGNOSTICAR ||
                        accion == AccionAtencion.COTIZAR
                    ) {

                        OutlinedButton(
                            enabled = habilitado,
                            onClick = {

                                if (informe.trim().length < 10) {
                                    errorLocal =
                                        "Describe el diagnóstico técnico."
                                } else {
                                    guardar(
                                        "Diagnóstico",
                                        a.importe,
                                        informe.trim()
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Guardar solo diagnóstico")
                        }
                    }

                    Button(
                        enabled = habilitado,
                        onClick = { cotizar() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("guardar_atencion")
                    ) {

                        Text(
                            when (accion) {
                                AccionAtencion.RECOTIZAR ->
                                    "Enviar nueva cotización"
                                AccionAtencion.REVISAR ->
                                    "Actualizar cotización"
                                else ->
                                    "Guardar y enviar cotización"
                            }
                        )
                    }
                }

                AccionAtencion.REPARAR -> {

                    Text(
                        "El cliente autorizó la reparación.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    CampoSoloLectura(
                        "Importe aprobado CLP",
                        a.importe.toString()
                    )

                    CampoSoloLectura(
                        "Diagnóstico técnico",
                        a.informe
                    )

                    Button(
                        enabled = habilitado,
                        onClick = {
                            guardar("En reparación")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("guardar_atencion")
                    ) {
                        Text("Iniciar reparación")
                    }
                }

                AccionAtencion.FINALIZAR -> {

                    CampoSoloLectura(
                        "Diagnóstico y presupuesto original",
                        a.informe
                    )

                    CampoSoloLectura(
                        "Importe aprobado CLP",
                        a.importe.toString()
                    )

                    Campo(
                        "Informe final de reparación",
                        informeFinal,
                        { informeFinal = it },
                        s.errores["informe"],
                        "informe"
                    )

                    CampoFecha(
                        "Garantía hasta",
                        garantia,
                        { garantia = it },
                        s.errores["garantiaHasta"]
                    )

                    CampoFecha(
                        "Próxima mantención",
                        mantenimiento,
                        { mantenimiento = it },
                        s.errores["mantenimiento"]
                    )

                    foto()

                    Button(
                        enabled = habilitado,
                        onClick = {

                            if (informeFinal.trim().length < 10) {

                                errorLocal =
                                    "Describe la reparación realizada."

                            } else {

                                guardar(
                                    "Finalizada",
                                    a.importe,
                                    a.informe +
                                        "\n\nInforme final:\n" +
                                        informeFinal.trim()
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("guardar_atencion")
                    ) {
                        Text("Finalizar reparación")
                    }
                }

                AccionAtencion.CONSULTAR -> Unit
            }

        } else {

            HorizontalDivider()

            Text(
                "Información técnica",
                style = MaterialTheme.typography.titleMedium
            )

            CampoSoloLectura(
                "Cotización CLP",
                a.importe.toString()
            )

            CampoSoloLectura(
                "Informe técnico",
                a.informe
            )

            CampoSoloLectura(
                "Garantía hasta",
                a.garantiaHasta.orEmpty()
            )

            CampoSoloLectura(
                "Próxima mantención",
                a.mantenimiento.orEmpty()
            )

            if (editarSolicitud && !soloConsulta) {

                Button(
                    enabled = habilitado,
                    onClick = { guardar(a.estado) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guardar_atencion")
                ) {
                    Text("Guardar solicitud")
                }
            }
        }

        if (errorLocal.isNotBlank()) {

            Text(
                errorLocal,
                color = MaterialTheme.colorScheme.error
            )
        }

        TextButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}