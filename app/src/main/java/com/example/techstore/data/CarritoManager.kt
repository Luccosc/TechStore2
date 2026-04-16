package com.example.techstore.data

import androidx.compose.runtime.mutableStateListOf
import com.example.techstore.model.ProductoModel

object CarritoManager {
    val productosSeleccionados = mutableStateListOf<ProductoModel>()

    fun añadir(producto: ProductoModel) {
        productosSeleccionados.add(producto)
    }

    fun eliminar(producto: ProductoModel) {
        productosSeleccionados.remove(producto)
    }

    fun vaciar() {
        productosSeleccionados.clear()
    }

    fun obtenerTotal(): Double {
        return productosSeleccionados.sumOf { it.precioCompra }
    }
}