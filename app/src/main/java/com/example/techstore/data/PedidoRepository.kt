package com.example.techstore.data

import com.example.techstore.model.PedidoModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PedidoRepository {
    suspend fun obtenerPedidos(): List<PedidoModel> = withContext(Dispatchers.IO) {
        val lista = mutableListOf<PedidoModel>()
        val db = DatabaseClient.getConnection()
        val dni = UserSession.dni
        val rol = UserSession.rol

        if (db != null) {
            try {
                val query = if (rol == "ADMIN") "SELECT * FROM v_pedidos_detalle"
                else "SELECT * FROM v_pedidos_detalle WHERE dni_cliente = ?"

                val ps = db.prepareStatement(query)
                if (rol != "ADMIN") ps.setString(1, dni)

                val rs = ps.executeQuery()
                while (rs.next()) {
                    lista.add(
                        PedidoModel(
                            rs.getInt("id_pedido"), rs.getString("cliente"),
                            rs.getString("fecha"), rs.getDouble("total"), rs.getString("estado")
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        lista
    }

    suspend fun realizarCompraRapida(dni: String, idProd: Int, precio: Double): String =
        withContext(Dispatchers.IO) {
            val db = DatabaseClient.getConnection()
            if (db == null) return@withContext "Error de conexión"

            try {
                db.autoCommit = false

                val cs = db.prepareCall("{ CALL sp_crear_pedido(?, ?, ?) }")
                cs.setString(1, dni)
                cs.registerOutParameter(2, java.sql.Types.INTEGER)
                cs.registerOutParameter(3, java.sql.Types.VARCHAR)
                cs.execute()

                val idPedido = cs.getInt(2)
                if (idPedido == -1) {
                    db.rollback()
                    return@withContext cs.getString(3)
                }

                val psDetalle = db.prepareStatement(
                    "INSERT INTO detalle_pedido (id_pedido, id_producto, cantidad, precio_unitario) VALUES (?, ?, 1, ?)"
                )
                psDetalle.setInt(1, idPedido)
                psDetalle.setInt(2, idProd)
                psDetalle.setDouble(3, precio)
                psDetalle.executeUpdate()

                val psTotal = db.prepareStatement(
                    "UPDATE pedido SET total = total + ?, estado = 'CONFIRMADO' WHERE id_pedido = ?"
                )
                psTotal.setDouble(1, precio)
                psTotal.setInt(2, idPedido)
                psTotal.executeUpdate()

                db.commit()
                db.autoCommit = true
                "¡Compra confirmada!"
            } catch (e: Exception) {
                db.rollback()
                "Error: ${e.message}"
            }
        }
}