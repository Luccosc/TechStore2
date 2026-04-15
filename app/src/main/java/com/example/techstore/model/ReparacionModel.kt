package com.example.techstore.model

data class ReparacionModel(
    val id: Int,
    val cliente: String,
    val producto: String,
    val fechaSolicitud: String,
    val estado: String,
    val descripcionProblema: String,
    val coste: Double,
    val diasEnProceso: Int
)