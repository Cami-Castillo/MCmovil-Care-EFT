package com.example.appmcmovilcare_castillo_farias.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.appmcmovilcare_castillo_farias.viewmodel.UsuarioViewModel

@Composable
fun SeguridadCuenta(vm: UsuarioViewModel) {

    val codigo by vm.codigo.collectAsStateWithLifecycle()
    val error by vm.errorCodigo.collectAsStateWithLifecycle()
    val generando by vm.generando.collectAsStateWithLifecycle()

    var abierto by remember { mutableStateOf(false) }
    var clave by remember { mutableStateOf("") }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                "Seguridad de la cuenta",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                "Genera un nuevo codigo si perdiste el anterior."
            )

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    vm.limpiarCodigo()
                    clave = ""
                    abierto = true
                }
            ) {

                Icon(Icons.Default.Lock, null)

                Spacer(Modifier.width(8.dp))

                Text("Generar codigo de recuperacion")
            }
        }
    }

    if (abierto || codigo != null || generando) {

        AlertDialog(

            onDismissRequest = {
                if (!generando && codigo == null) {
                    abierto = false
                    clave = ""
                    vm.limpiarCodigo()
                }
            },

            title = {
                Text(
                    if (codigo == null)
                        "Confirmar identidad"
                    else
                        "Nuevo codigo de recuperacion"
                )
            },

            text = {

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    val resultado = codigo

                    if (resultado != null) {

                        Text(
                            "Guarda este codigo en un lugar seguro. " +
                            "El anterior ya no sera valido."
                        )

                        SelectionContainer {
                            Text(
                                resultado,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                    } else {

                        Text(
                            "Confirma tu contrasena actual. " +
                            "Esta operacion invalida el codigo anterior."
                        )

                        CampoCuenta(
                            etiqueta = "Contrasena actual",
                            valor = clave,
                            cambiar = { clave = it.take(128) },
                            secreto = true,
                            habilitado = !generando
                        )

                        error?.let {
                            Text(
                                it,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (generando) {
                            LinearProgressIndicator(
                                Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },

            confirmButton = {

                Button(
                    enabled = !generando,
                    onClick = {

                        if (codigo != null) {
                            abierto = false
                            clave = ""
                            vm.limpiarCodigo()
                        } else {
                            vm.generarCodigo(clave)
                            clave = ""
                        }
                    }
                ) {
                    Text(
                        if (codigo == null)
                            "Generar"
                        else
                            "He guardado mi codigo"
                    )
                }
            },

            dismissButton = {

                if (codigo == null) {

                    TextButton(
                        enabled = !generando,
                        onClick = {
                            abierto = false
                            clave = ""
                            vm.limpiarCodigo()
                        }
                    ) {
                        Text("Cancelar")
                    }
                }
            }
        )
    }
}