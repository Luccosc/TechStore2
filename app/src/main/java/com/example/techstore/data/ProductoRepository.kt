package com.example.techstore.data

import com.example.techstore.model.ProductoModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProductoRepository {
    suspend fun obtenerProductos(): List<ProductoModel> = withContext(Dispatchers.IO) {
        val lista = mutableListOf<ProductoModel>()
        val db = DatabaseClient.getConnection()

        if (db != null) {
            try {

                val query = "SELECT * FROM v_productos_completo"
                val st = db.createStatement()
                val rs = st.executeQuery(query)

                while (rs.next()) {
                    lista.add(
                        ProductoModel(
                            id = rs.getInt("id_producto"),
                            nombre = rs.getString("nombre"),
                            descripcion = rs.getString("descripcion"),
                            precioCompra = rs.getDouble("precio_compra"),
                            precioAlquiler = rs.getDouble("precio_alquiler"),
                            stock = rs.getInt("stock"),
                            categoria = rs.getString("categoria"),
                            estadoStock = rs.getString("estado_stock"),
                            stock_minimo = rs.getInt("stock_minimo")
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        lista
    }

    suspend fun buscarProductos(termino: String): List<ProductoModel> = withContext(Dispatchers.IO) {
        val lista = mutableListOf<ProductoModel>()
        val db = DatabaseClient.getConnection()
        if (db != null) {
            try {
                val query = "SELECT * FROM v_productos_completo WHERE nombre LIKE ? OR categoria LIKE ?"
                val ps = db.prepareStatement(query)
                ps.setString(1, "%$termino%")
                ps.setString(2, "%$termino%")
                val rs = ps.executeQuery()

                while (rs.next()) {
                    lista.add(ProductoModel(
                        rs.getInt("id_producto"),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        rs.getDouble("precio_compra"),
                        rs.getDouble("precio_alquiler"),
                        rs.getInt("stock"),
                        rs.getString("categoria"),
                        rs.getString("estado_stock"),
                        stock_minimo = rs.getInt("stock_minimo")
                    ))
                }
            } catch (e: Exception) { e.printStackTrace() }
        }
        lista
    }

    suspend fun obtenerPrecioProducto(id: Int): Double = withContext(Dispatchers.IO) {
        var precio = 0.0
        val db = DatabaseClient.getConnection()
        if (db != null) {
            try {
                val ps = db.prepareStatement("SELECT precio_compra FROM producto WHERE id_producto = ?")
                ps.setInt(1, id)
                val rs = ps.executeQuery()
                if (rs.next()) precio = rs.getDouble("precio_compra")
            } catch (e: Exception) { e.printStackTrace() }
        }
        precio
    }

    suspend fun añadirStock(id: Int, cantidad: Int): Boolean = withContext(Dispatchers.IO) {
        val db = DatabaseClient.getConnection()
        db?.prepareStatement("UPDATE producto SET stock = stock + ? WHERE id_producto = ?")?.apply {
            setInt(1, cantidad)
            setInt(2, id)
        }?.executeUpdate()?.let { it > 0 } ?: false
    }

    suspend fun obtenerProductosComprados(dni: String): List<ProductoModel> = withContext(Dispatchers.IO) {
        val lista = mutableListOf<ProductoModel>()
        val db = DatabaseClient.getConnection()
        if (db != null) {
            try {
                val query = """
                SELECT DISTINCT p.*, 'DISPONIBLE' as estado_stock 
                FROM producto p 
                JOIN detalle_pedido dp ON p.id_producto = dp.id_producto 
                JOIN pedido ped ON dp.id_pedido = ped.id_pedido 
                WHERE ped.dni_cliente = ? AND ped.estado != 'CANCELADO'
            """.trimIndent()

                val ps = db.prepareStatement(query)
                ps.setString(1, dni)
                val rs = ps.executeQuery()

                while (rs.next()) {
                    lista.add(ProductoModel(
                        rs.getInt("id_producto"), rs.getString("nombre"),
                        rs.getString("descripcion"), rs.getDouble("precio_compra"),
                        rs.getDouble("precio_alquiler"), rs.getInt("stock"),
                        rs.getString("categoria"), rs.getString("estado_stock"),
                        rs.getInt("stock_minimo")
                    ))
                }
            } catch (e: Exception) { e.printStackTrace() }
        }
        lista
    }
}