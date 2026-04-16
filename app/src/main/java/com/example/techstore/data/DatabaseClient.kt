package com.example.techstore.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.Connection
import java.sql.DriverManager

object DBConfig {
    const val URL = "jdbc:mysql://bhy0aidunya8ewajaufp-mysql.services.clever-cloud.com:3306/bhy0aidunya8ewajaufp"
    const val USER = "urmk81m3pcqlbm66"
    const val PASS = "rMU5iOygBBC8TSMvbuya"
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
            android.util.Log.e("DB_ERROR", "Fallo al conectar a la nube: ${e.message}")
            null
        }
    }
}