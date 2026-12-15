package com.example.appmcmovilcare_castillo_farias.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.appmcmovilcare_castillo_farias.data.model.EntradaRegistro
import com.example.appmcmovilcare_castillo_farias.ui.components.CampoCuenta
import com.example.appmcmovilcare_castillo_farias.viewmodel.RegistroViewModel

@Composable
fun RegistroScreen(
    vm: RegistroViewModel,
    volver: () -> Unit
) {
    val estado by vm.estado.collectAsStateWithLifecycle()

    var usuario by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }

    val habilitado = !estado.cargando

    BackHandler {
        if (habilitado && estado.codigo == null) volver()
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
                Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Text(
                "Crear cuenta",
                style = MaterialTheme.typography.headlineMedium
            )

            val codigo = estado.codigo

            if (codigo != null) {

                Card(Modifier.fillMaxWidth()) {
                    Column(
                        Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            "Cuenta creada correctamente",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            "Guarda este codigo en un lugar seguro. " +
                            "Lo necesitaras si olvidas tu contrasena."
                        )

                        SelectionContainer {
                            Text(
                                codigo,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Text(
                            "El codigo es privado y de un solo uso."
                        )
                    }
                }

                Button(
                    onClick = volver,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("He guardado mi codigo")
                }

            } else {

                Text("Registrate como cliente de MCmovil Care.")

                CampoCuenta(
                    "Usuario", usuario,
                    { usuario = it.take(80) },
                    estado.errores["usuario"],
                    habilitado = habilitado
                )

                CampoCuenta(
                    "Nombre completo", nombre,
                    { nombre = it.take(120) },
                    estado.errores["nombre"],
                    habilitado = habilitado
                )

                CampoCuenta(
                    "Correo electronico", correo,
                    { correo = it.take(150) },
                    estado.errores["correo"],
                    habilitado = habilitado,
                    tipo = KeyboardType.Email
                )

                CampoCuenta(
                    "Contrasena", clave,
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
                        vm.registrar(
                            EntradaRegistro(
                                usuario,
                                nombre,
                                correo,
                                clave
                            ),
                            confirmacion
                        )
                    }
                ) {
                    Text("Crear cuenta")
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