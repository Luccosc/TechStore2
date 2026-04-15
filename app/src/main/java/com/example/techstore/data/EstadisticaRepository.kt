package com.example.techstore.data

import com.example.techstore.model.EstadisticaModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class EstadisticaRepository {
    suspend fun obtenerReporte(): EstadisticaModel = withContext(Dispatchers.IO) {
        var stats = EstadisticaModel()
        val db = DatabaseClient.getConnection()

        if (db != null) {
            try {
                val stmt = db.createStatement()

                // 1. Productos y Stock
                var rs = stmt.executeQuery("SELECT COUNT(*) FROM producto WHERE activo = TRUE")
                if (rs.next()) stats = stats.copy(productosActivos = rs.getInt(1))

                rs = stmt.executeQuery("SELECT COUNT(*) FROM producto WHERE stock <= stock_minimo")
                if (rs.next()) stats = stats.copy(stockBajo = rs.getInt(1))

                // 2. Usuarios y Alquileres
                rs = stmt.executeQuery("SELECT COUNT(*) FROM alquiler WHERE estado IN ('PENDIENTE', 'ACTIVO')")
                if (rs.next()) {
                    stats = stats.copy(alquileresActivos = rs.getInt(1))
                }

                // 3. Reparaciones
                rs = stmt.executeQuery("SELECT COUNT(*) FROM reparacion WHERE estado NOT IN ('FINALIZADA', 'CANCELADA')")
                if (rs.next()) {
                    stats = stats.copy(reparacionesProceso = rs.getInt(1))
                }

                // 4. Ingresos
                rs = stmt.executeQuery("SELECT SUM(total) FROM pedido WHERE estado != 'CANCELADO'")
                if (rs.next()) {
                    stats = stats.copy(ingresosVentas = rs.getDouble(1))
                }

                rs = stmt.executeQuery("SELECT SUM(precio) FROM alquiler WHERE estado != 'CANCELADO'")
                if (rs.next()) {
                    stats = stats.copy(ingresosAlquiler = rs.getDouble(1))
                }

                rs = stmt.executeQuery("SELECT SUM(coste) FROM reparacion WHERE estado = 'FINALIZADA'")
                if (rs.next()) {
                    stats = stats.copy(ingresosReparacion = rs.getDouble(1))
                }

            } catch (e: Exception) { e.printStackTrace() }
        }
        stats
    }
}