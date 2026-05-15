package com.example.techstore.model

data class ProductoModel(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val precioCompra: Double,
    val precioAlquiler: Double,
    val stock: Int,
    val categoria: String,
    val estadoStock: String,
    val stock_minimo: Int
)