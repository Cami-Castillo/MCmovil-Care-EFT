package com.example.appmcmovilcare_castillo_farias.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appmcmovilcare_castillo_farias.data.model.*
import com.example.appmcmovilcare_castillo_farias.ui.components.*

@Composable
internal fun PerfilScreen(
    s: CareState,
    guardar: (Perfil) -> Unit,
    usuario: String = "",
    rol: String = "",
    seguridad: @Composable () -> Unit = {},
    volver: () -> Unit
) {

    var nombre by rememberSaveable(s.perfil) {
        mutableStateOf(s.perfil.nombre)
    }

    var correo by rememberSaveable(s.perfil) {
        mutableStateOf(s.perfil.correo)
    }

    var direccion by rememberSaveable(s.perfil) {
        mutableStateOf(s.perfil.direccion)
    }

    var terminos by rememberSaveable(s.perfil) {
        mutableStateOf(s.perfil.aceptaTerminos)
    }

    Column(
        Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Encabezado(
            "Mi perfil",
            "Gestiona tu informacion personal.",
            Icons.Default.Person
        )

        CampoSoloLectura("Usuario", usuario)

        CampoSoloLectura("Rol", rol)

        Text(
            "Datos de la cuenta",
            style = MaterialTheme.typography.titleMedium
        )

        Campo(
            "Nombre completo",
            nombre,
            { nombre = it.take(120) },
            s.errores["nombre"],
            "perfil_nombre"
        )

        Campo(
            "Correo electronico",
            correo,
            { correo = it.take(150) },
            s.errores["correo"],
            "perfil_correo"
        )

        HorizontalDivider()

        Text(
            "Datos adicionales",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            "La direccion y las preferencias se guardan en este dispositivo.",
            style = MaterialTheme.typography.bodySmall
        )

        Campo(
            "Direccion (opcional)",
            direccion,
            { direccion = it.take(200) },
            s.errores["direccion"],
            "perfil_direccion"
        )

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Checkbox(
                checked = terminos,
                onCheckedChange = { terminos = it }
            )

            Text("Acepto los terminos de la demostracion")
        }

        Button(
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = 48.dp),
            enabled = !s.guardando && !s.cargando && !s.offline,
            onClick = {
                guardar(
                    Perfil(
                        nombre,
                        correo,
                        direccion,
                        terminos
                    )
                )
            }
        ) {
            Text("Guardar cambios")
        }

        if (s.guardando || s.cargando) {
            LinearProgressIndicator(
                Modifier.fillMaxWidth()
            )
        }

        s.mensaje?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.primary
            )
        }

        s.error?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error
            )
        }

        HorizontalDivider()

        seguridad()

        TextButton(onClick = volver) {
            Text("Volver")
        }
    }
}