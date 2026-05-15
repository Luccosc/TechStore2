package com.example.techstore.data

import com.example.techstore.model.AlquilerModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AlquilerRepository {
    suspend fun obtenerAlquileres(): List<AlquilerModel> = withContext(Dispatchers.IO) {
        val lista = mutableListOf<AlquilerModel>()
        val db = DatabaseClient.getConnection()
        val dni = UserSession.dni
        val rol = UserSession.rol

        if (db != null) {
            try {
                val query = if (rol == "ADMIN") "SELECT * FROM v_alquileres_detalle"
                else "SELECT * FROM v_alquileres_detalle WHERE id_usuario = ?"

                val ps = db.prepareStatement(query)
                if (rol != "ADMIN") ps.setString(1, dni)

                val rs = ps.executeQuery()
                while (rs.next()) {
                    lista.add(AlquilerModel(
                        rs.getInt("id_alquiler"), rs.getString("cliente"),
                        rs.getString("producto"), rs.getString("fecha_inicio"),
                        rs.getString("fecha_fin"), rs.getDouble("precio"),
                        rs.getString("estado"), rs.getInt("dias_restantes"),
                        rs.getString("estado_real")
                    ))
                }
            } catch (e: Exception) { e.printStackTrace() }
        }
        lista
    }

    suspend fun registrarAlquiler(dni: String, idProd: Int, fInicio: String, fFin: String): String = withContext(Dispatchers.IO) {
        val db = DatabaseClient.getConnection()
        var mensajeResultado = "Error de conexión"

        if (db != null) {
            try {
                val ps = db.prepareStatement("CALL sp_registrar_alquiler(?, ?, ?, ?)")
                ps.setString(1, dni)
                ps.setInt(2, idProd)
                ps.setString(3, fInicio)
                ps.setString(4, fFin)

                val rs = ps.executeQuery()
                if (rs.next()) {
                    mensajeResultado = rs.getString("mensaje")
                }

            } catch (e: Exception) {
                mensajeResultado = "Error: ${e.message}"
            }
        }
        mensajeResultado
    }

    suspend fun actualizarEstadoAlquiler(id: Int, nuevoEstado: String): Boolean = withContext(Dispatchers.IO) {
        val db = DatabaseClient.getConnection()
        if (db != null) {
            try {
                val ps = db.prepareStatement("UPDATE alquiler SET estado = ? WHERE id_alquiler = ?")
                ps.setString(1, nuevoEstado)
                ps.setInt(2, id)
                val ok = ps.executeUpdate() > 0

                if (ok) {
                    val psDni = db.prepareStatement("SELECT id_usuario FROM alquiler WHERE id_alquiler = ?")
                    psDni.setInt(1, id)
                    val rs = psDni.executeQuery()

                    if (rs.next()) {
                        val dniCliente = rs.getString("id_usuario")

                        val mensajeNotif = when(nuevoEstado) {
                            "ACTIVO" -> "¡Buenas noticias! Tu solicitud de alquiler #$id ha sido APROBADA."
                            "RECHAZADO" -> "Lo sentimos, tu solicitud de alquiler #$id ha sido denegada."
                            "FINALIZADO" -> "El alquiler #$id ha finalizado correctamente. ¡Gracias!"
                            else -> "Tu alquiler #$id ha cambiado de estado a: $nuevoEstado"
                        }

                        com.example.techstore.data.UserRepository().enviarNotificacion(
                            dni = dniCliente,
                            mensaje = mensajeNotif,
                            tipo = if (nuevoEstado == "RECHAZADO") "ALERTA" else "EXITO"
                        )
                    }
                }
                ok
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        } else false
    }

    suspend fun eliminarAlquiler(id: Int): Boolean = withContext(Dispatchers.IO) {
        val db = DatabaseClient.getConnection()
        db?.prepareStatement("DELETE FROM alquiler WHERE id_alquiler = ?")?.apply {
            setInt(1, id)
        }?.executeUpdate()?.let { it > 0 } ?: false
    }
}