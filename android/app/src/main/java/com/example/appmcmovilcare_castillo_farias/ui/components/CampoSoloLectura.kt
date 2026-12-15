package com.example.appmcmovilcare_castillo_farias.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun CampoSoloLectura(
    etiqueta: String,
    valor: String?
) {
    OutlinedTextField(
        value = valor.orEmpty().ifBlank { "Sin registrar" },
        onValueChange = {},
        modifier = Modifier.fillMaxWidth(),
        label = { Text(etiqueta) },
        readOnly = true,
        enabled = false,
        trailingIcon = {
            Icon(
                Icons.Default.Lock,
                contentDescription = "Solo lectura"
            )
        },
        colors = OutlinedTextFieldDefaults.colors(
            disabledContainerColor =
                MaterialTheme.colorScheme.surfaceVariant,
            disabledTextColor =
                MaterialTheme.colorScheme.onSurfaceVariant,
            disabledLabelColor =
                MaterialTheme.colorScheme.onSurfaceVariant,
            disabledBorderColor =
                MaterialTheme.colorScheme.outlineVariant
        )
    )
}