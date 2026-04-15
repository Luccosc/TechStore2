package com.example.techstore.data

import com.example.techstore.model.NotificacionModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NotificacionRepository {
    suspend fun obtenerNotificaciones(): List<NotificacionModel> = withContext(Dispatchers.IO) {
        val lista = mutableListOf<NotificacionModel>()
        val db = DatabaseClient.getConnection()
        if (db != null) {
            val rs = db.createStatement().executeQuery("SELECT * FROM notificacion ORDER BY fecha DESC LIMIT 20")
            while (rs.next()) {
                lista.add(NotificacionModel(rs.getInt("id_notificacion"), rs.getString("mensaje"), rs.getString("fecha"), rs.getString("tipo")))
            }
        }
        lista
    }
}