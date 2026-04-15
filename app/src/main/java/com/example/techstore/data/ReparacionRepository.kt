package com.example.techstore.data

import com.example.techstore.model.ReparacionModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ReparacionRepository {
    suspend fun obtenerReparaciones(): List<ReparacionModel> = withContext(Dispatchers.IO) {
        val lista = mutableListOf<ReparacionModel>()
        val db = DatabaseClient.getConnection()
        val dni = UserSession.dni
        val rol = UserSession.rol

        if (db != null) {
            try {
                val query = if (rol == "ADMIN") "SELECT * FROM v_reparaciones_detalle"
                else "SELECT * FROM v_reparaciones_detalle WHERE id_usuario = ?"

                val ps = db.prepareStatement(query)
                if (rol != "ADMIN") ps.setString(1, dni)

                val rs = ps.executeQuery()
                while (rs.next()) {
                    lista.add(ReparacionModel(
                        rs.getInt("id_reparacion"), rs.getString("cliente"),
                        rs.getString("producto"), rs.getString("fecha_solicitud"),
                        rs.getString("estado"), rs.getString("descripcion_problema"),
                        rs.getDouble("coste"), rs.getInt("dias_en_proceso")
                    ))
                }
            } catch (e: Exception) { e.printStackTrace() }
        }
        lista
    }

    suspend fun insertarReparacion(
        dni: String, idProd: Int, desc: String, coste: Double
    ): Boolean = withContext(Dispatchers.IO) {
        val db = DatabaseClient.getConnection()
        if (db != null) {
            try {
                val ps = db.prepareStatement(
                    "INSERT INTO reparacion(id_usuario, id_producto, fecha_solicitud, estado, descripcion_problema, coste) VALUES(?,?,CURDATE(),'PENDIENTE',?,?)"
                )
                ps.setString(1, dni)
                ps.setInt(2, idProd)
                ps.setString(3, desc)
                ps.setDouble(4, coste)

                ps.executeUpdate() > 0
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        } else false
    }

    suspend fun eliminarReparacion(id: Int): Boolean = withContext(Dispatchers.IO) {
        val db = DatabaseClient.getConnection()
        db?.prepareStatement("DELETE FROM reparacion WHERE id_reparacion = ?")?.apply {
            setInt(1, id)
        }?.executeUpdate()?.let { it > 0 } ?: false
    }

    suspend fun actualizarEstado(id: Int, nuevoEstado: String): Boolean = withContext(Dispatchers.IO) {
        val db = DatabaseClient.getConnection()
        db?.prepareStatement("UPDATE reparacion SET estado = ? WHERE id_reparacion = ?")?.apply {
            setString(1, nuevoEstado)
            setInt(2, id)
        }?.executeUpdate()?.let { it > 0 } ?: false
    }
}