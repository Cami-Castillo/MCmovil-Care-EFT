package com.example.appmcmovilcare_castillo_farias.navigation

import android.app.Application
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.appmcmovilcare_castillo_farias.viewmodel.*
import com.example.appmcmovilcare_castillo_farias.ui.screens.*

@Composable
fun AccesoApp(login: LoginViewModel = viewModel()) {

    val estado by login.estado.collectAsStateWithLifecycle()
    val sesion = estado.sesion

    var pantalla by rememberSaveable { mutableStateOf("login") }

    if (sesion == null) {

        val registro: RegistroViewModel = viewModel()
        val recuperacion: RecuperacionViewModel = viewModel()

        when (pantalla) {

            "registro" -> RegistroScreen(
                vm = registro,
                volver = {
                    registro.limpiar()
                    pantalla = "login"
                }
            )

            "recuperacion" -> RecuperacionScreen(
                vm = recuperacion,
                volver = {
                    recuperacion.limpiar()
                    pantalla = "login"
                }
            )

            else -> LoginScreen(
                estado = estado,
                onEntrar = login::entrar,
                onRegistro = {
                    registro.limpiar()
                    pantalla = "registro"
                },
                onRecuperacion = {
                    recuperacion.limpiar()
                    pantalla = "recuperacion"
                }
            )
        }

    } else {

        key(sesion.token) {

            val app = LocalContext.current.applicationContext as Application

            val owner = remember(login) {
                object : ViewModelStoreOwner {
                    override val viewModelStore = login.pantallas
                }
            }

            val vm: CareViewModel = viewModel(
                viewModelStoreOwner = owner,
                factory = viewModelFactory {
                    initializer {
                        CareViewModel(app, sesion) {
                            login.salir(sesion.token, true)
                        }
                    }
                }
            )

            CareApp(
                vm,
                owner = owner,
                onSalir = { login.salir(sesion.token) }
            )
        }
    }
}