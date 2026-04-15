package com.example.techstore.model

data class PedidoModel(
    val id: Int,
    val cliente: String,
    val fecha: String,
    val total: Double,
    val estado: String
)