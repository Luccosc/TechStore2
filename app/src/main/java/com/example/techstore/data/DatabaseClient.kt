package com.example.techstore.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.Connection
import java.sql.DriverManager

object DBConfig {
    const val URL = "jdbc:mysql://10.0.2.2:3306/techstore"
    const val USER = "root"
    const val PASS = ""
}

object DatabaseClient {
    private var connection: Connection? = null

    suspend fun getConnection(): Connection? = withContext(Dispatchers.IO) {
        try {
            if (connection == null || connection!!.isClosed) {

                Class.forName("com.mysql.jdbc.Driver")
                connection = DriverManager.getConnection(DBConfig.URL, DBConfig.USER, DBConfig.PASS)
            }
            connection
        } catch (e: Exception) {
            android.util.Log.e("DB_ERROR", "Error: ${e.message}")
            null
        }
    }
}