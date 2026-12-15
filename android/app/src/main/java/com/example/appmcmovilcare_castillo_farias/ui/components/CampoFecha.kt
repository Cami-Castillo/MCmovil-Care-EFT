package com.example.appmcmovilcare_castillo_farias.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun CampoFecha(
    etiqueta: String,
    valor: String,
    cambiar: (String) -> Unit,
    error: String? = null
) {
    val contexto = LocalContext.current

    val formato = DateTimeFormatter.ofPattern("dd-MM-yy")

    val fecha = runCatching {
        LocalDate.parse(valor)
    }.getOrNull()

    val visible = fecha?.format(formato) ?: ""

    fun abrirCalendario() {

        val inicial = fecha ?: LocalDate.now()

        DatePickerDialog(
            contexto,
            { _, anio, mes, dia ->

                val seleccion = LocalDate.of(
                    anio,
                    mes + 1,
                    dia
                )

                cambiar(seleccion.toString())
            },
            inicial.year,
            inicial.monthValue - 1,
            inicial.dayOfMonth
        ).show()
    }

    OutlinedTextField(
        value = visible,
        onValueChange = {},
        modifier = Modifier.fillMaxWidth(),
        label = { Text(etiqueta) },
        placeholder = { Text("DD-MM-AA") },
        readOnly = true,
        singleLine = true,
        isError = error != null,
        supportingText = {
            error?.let { Text(it) }
        },
        leadingIcon = {
            IconButton(onClick = { abrirCalendario() }) {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = "Seleccionar fecha"
                )
            }
        },
        trailingIcon = {
            if (valor.isNotBlank()) {
                IconButton(onClick = { cambiar("") }) {
                    Icon(
                        Icons.Default.Clear,
                        contentDescription = "Limpiar fecha"
                    )
                }
            }
        }
    )
}