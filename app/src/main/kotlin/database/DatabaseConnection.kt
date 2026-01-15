package org.example.app

import java.sql.Connection
import java.sql.DriverManager

object DatabaseConnection {

    private const val DB_URL = "jdbc:sqlite:inventory.db"
    private var connection: Connection? = null

    fun getConnection(): Connection {
        if (connection == null || connection!!.isClosed) {
            connection = DriverManager.getConnection(DB_URL)
            connection!!.createStatement().use {
                it.execute("PRAGMA journal_mode=WAL")
            }
            createTableIfNotExists()
        }
        return connection!!
    }

    private fun createTableIfNotExists() {
        val sql = """
            CREATE TABLE IF NOT EXISTS barang (
                id TEXT PRIMARY KEY,
                nama TEXT NOT NULL,
                jenis TEXT NOT NULL,
                jumlah INTEGER NOT NULL,
                harga REAL NOT NULL,
                gudang TEXT NOT NULL,
                last_updated TEXT NOT NULL
            )
        """.trimIndent()

        connection!!.createStatement().use {
            it.execute(sql)
        }
    }

    fun close() {
        connection?.close()
        connection = null
    }
}
