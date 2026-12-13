package com.example.appmcmovilcare_castillo_farias.data.model

import com.example.appmcmovilcare_castillo_farias.data.model.*
import com.example.appmcmovilcare_castillo_farias.data.remote.*
import com.example.appmcmovilcare_castillo_farias.repository.*
import com.example.appmcmovilcare_castillo_farias.domain.*

data class EntradaSesion(val usuario: String, val clave: String)

data class Sesion(val token: String, val usuario: String, val rol: String)

