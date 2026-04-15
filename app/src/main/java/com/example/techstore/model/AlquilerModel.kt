package com.example.techstore.model

data class AlquilerModel(
    val id: Int,
    val cliente: String,
    val producto: String,
    val fechaInicio: String,
    val fechaFin: String,
    val precio: Double,
    val estado: String,
    val diasRestantes: Int,
    val estadoReal: String
)