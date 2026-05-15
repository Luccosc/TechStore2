package com.example.techstore.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserRepository {
    suspend fun validarUsuario(dni: String, pass: String): String? = withContext(Dispatchers.IO) {
        val db = DatabaseClient.getConnection()
        if (db != null) {
            try {
                val ps = db.prepareStatement("SELECT rol FROM usuarios WHERE dni = ? AND password = ? AND activo = TRUE")
                ps.setString(1, dni)
                ps.setString(2, pass)
                val rs = ps.executeQuery()

                if (rs.next()) {
                    rs.getString("rol")
                } else {
                    null
                }
            } catch (e: Exception) { null }
        } else null
    }

    suspend fun registrarUsuario(
        dni: String, nombre: String, pass: String,
        edad: Int, tlf: String, email: String, nac: String,
        direccion: String
    ): Boolean = withContext(Dispatchers.IO) {
        val db = DatabaseClient.getConnection()
        if (db != null) {
            try {
                db.autoCommit = false

                val psUser = db.prepareStatement(
                    "INSERT INTO usuarios(dni, nombre, password, edad, telefono, email, nacionalidad) VALUES(?,?,?,?,?,?,?)"
                )
                psUser.setString(1, dni)
                psUser.setString(2, nombre)
                psUser.setString(3, pass)
                psUser.setInt(4, edad)
                psUser.setString(5, tlf)
                psUser.setString(6, email)
                psUser.setString(7, nac)
                psUser.executeUpdate()

                val psCliente = db.prepareStatement(
                    "INSERT INTO cliente(dni, direccion) VALUES(?, ?)"
                )
                psCliente.setString(1, dni)
                psCliente.setString(2, direccion)
                psCliente.executeUpdate()

                db.commit()
                db.autoCommit = true
                true
            } catch (e: Exception) {
                db.rollback()
                e.printStackTrace()
                false
            }
        } else false
    }

    suspend fun cambiarPassword(dni: String, nuevaPass: String): Boolean = withContext(Dispatchers.IO) {
        val db = DatabaseClient.getConnection()
        db?.prepareStatement("UPDATE usuarios SET password = ? WHERE dni = ?")?.apply {
            setString(1, nuevaPass)
            setString(2, dni)
        }?.executeUpdate()?.let { it > 0 } ?: false
    }

    suspend fun desactivarCuenta(dni: String): Boolean = withContext(Dispatchers.IO) {
        val db = DatabaseClient.getConnection()
        db?.prepareStatement("UPDATE usuarios SET activo = FALSE WHERE dni = ?")?.apply {
            setString(1, dni)
        }
            ?.executeUpdate()?.let { it > 0 } ?: false
    }
    suspend fun enviarNotificacion(dni: String, mensaje: String, tipo: String = "INFO"): Boolean = withContext(Dispatchers.IO) {
        val db = DatabaseClient.getConnection()
        db?.prepareStatement("INSERT INTO notificacion(id_usuario, mensaje, tipo) VALUES(?,?,?)")?.apply {
            setString(1, dni)
            setString(2, mensaje)
            setString(3, tipo)
        }?.executeUpdate()?.let { it > 0 } ?: false
    }

}