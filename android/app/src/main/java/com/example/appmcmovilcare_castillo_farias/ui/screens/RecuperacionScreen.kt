package com.example.appmcmovilcare_castillo_farias.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.appmcmovilcare_castillo_farias.data.model.EntradaRecuperacion
import com.example.appmcmovilcare_castillo_farias.ui.components.CampoCuenta
import com.example.appmcmovilcare_castillo_farias.viewmodel.RecuperacionViewModel

@Composable
fun RecuperacionScreen(
    vm: RecuperacionViewModel,
    volver: () -> Unit
) {
    val estado by vm.estado.collectAsStateWithLifecycle()

    var usuario by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }

    val habilitado = !estado.cargando

    BackHandler {
        if (habilitado) volver()
    }

    Surface(Modifier.fillMaxSize()) {

        Column(
            Modifier.fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Icon(
                Icons.Default.Lock,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Text(
                "Recuperar cuenta",
                style = MaterialTheme.typography.headlineMedium
            )

            if (estado.completada) {

                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )

                Text("Contrasena actualizada correctamente.")

                Text(
                    "Las sesiones anteriores fueron cerradas. " +
                    "Ingresa utilizando tu nueva contrasena."
                )

                Button(
                    onClick = volver,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Iniciar sesion")
                }

            } else {

                Text(
                    "Ingresa el codigo de recuperacion " +
                    "que guardaste al crear tu cuenta."
                )

                CampoCuenta(
                    "Usuario", usuario,
                    { usuario = it.take(80) },
                    estado.errores["usuario"],
                    habilitado = habilitado
                )

                CampoCuenta(
                    "Codigo de recuperacion", codigo,
                    { codigo = it.trim().take(32) },
                    estado.errores["codigo"],
                    secreto = true,
                    habilitado = habilitado
                )

                CampoCuenta(
                    "Nueva contrasena", clave,
                    { clave = it.take(128) },
                    estado.errores["clave"],
                    secreto = true,
                    habilitado = habilitado
                )

                CampoCuenta(
                    "Confirmar contrasena", confirmacion,
                    { confirmacion = it.take(128) },
                    estado.errores["confirmacion"],
                    secreto = true,
                    habilitado = habilitado
                )

                estado.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }

                if (estado.cargando) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }

                Button(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    enabled = habilitado,
                    onClick = {
                        vm.recuperar(
                            EntradaRecuperacion(
                                usuario,
                                codigo,
                                clave
                            ),
                            confirmacion
                        )
                    }
                ) {
                    Text("Actualizar contrasena")
                }

                TextButton(
                    onClick = volver,
                    enabled = habilitado
                ) {
                    Text("Volver al inicio de sesion")
                }
            }
        }
    }
}