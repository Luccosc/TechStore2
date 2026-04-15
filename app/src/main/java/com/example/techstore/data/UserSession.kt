package com.example.techstore.data

object UserSession {
    var dni: String? = null
    var rol: String? = null

    fun login(usuarioDni: String, usuarioRol: String) {
        dni = usuarioDni
        rol = usuarioRol
    }

    fun logout() {
        dni = null
        rol = null
    }
}