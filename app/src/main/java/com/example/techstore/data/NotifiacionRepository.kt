package com.example.techstore.data

import com.example.techstore.model.NotificacionModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NotificacionRepository {
    suspend fun obtenerNotificaciones(): List<NotificacionModel> = withContext(Dispatchers.IO) {
        val lista = mutableListOf<NotificacionModel>()
        val db = DatabaseClient.getConnection()
        val dni = UserSession.dni
        val esAdmin = UserSession.rol == "ADMIN"

        if (db != null) {
            // El ADMIN ve todas las alertas de sistema. El CLIENTE solo sus avisos personales.
            val query = if (esAdmin) "SELECT * FROM notificacion ORDER BY fecha DESC"
            else "SELECT * FROM notificacion WHERE id_usuario = ? ORDER BY fecha DESC"

            val ps = db.prepareStatement(query)
            if (!esAdmin) ps.setString(1, dni)

            val rs = ps.executeQuery()
            while (rs.next()) {
                lista.add(NotificacionModel(
                    rs.getInt("id_notificacion"),
                    rs.getString("mensaje"),
                    rs.getString("fecha"),
                    rs.getString("tipo")
                ))
            }
        }
        lista
    }
}