package com.example.techstore.model

data class EstadisticaModel(
    val productosActivos: Int = 0,
    val stockBajo: Int = 0,
    val usuariosActivos: Int = 0,
    val alquileresActivos: Int = 0,
    val reparacionesProceso: Int = 0,
    val ingresosVentas: Double = 0.0,
    val ingresosAlquiler: Double = 0.0,
    val ingresosReparacion: Double = 0.0
)