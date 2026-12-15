package com.example.appmcmovilcare_castillo_farias.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

@Composable
fun CampoCuenta(
    etiqueta: String,
    valor: String,
    cambiar: (String) -> Unit,
    error: String? = null,
    secreto: Boolean = false,
    habilitado: Boolean = true,
    tipo: KeyboardType = KeyboardType.Text
) {
    var visible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = valor,
        onValueChange = cambiar,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(etiqueta) },
        singleLine = true,
        enabled = habilitado,
        isError = error != null,
        supportingText = {
            error?.let { Text(it) }
        },
        leadingIcon = {
            Icon(
                when {
                    secreto -> Icons.Default.Lock
                    tipo == KeyboardType.Email -> Icons.Default.Email
                    else -> Icons.Default.Person
                },
                contentDescription = null
            )
        },
        trailingIcon = {
            if (secreto) {
                IconButton(onClick = { visible = !visible }) {
                    Icon(
                        if (visible) Icons.Default.VisibilityOff
                        else Icons.Default.Visibility,
                        if (visible) "Ocultar" else "Mostrar"
                    )
                }
            } else if (error != null) {
                Icon(Icons.Default.Error, "Campo invalido")
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = if (secreto) KeyboardType.Password else tipo
        ),
        visualTransformation =
            if (secreto && !visible) PasswordVisualTransformation()
            else VisualTransformation.None,
        shape = MaterialTheme.shapes.medium
    )
}