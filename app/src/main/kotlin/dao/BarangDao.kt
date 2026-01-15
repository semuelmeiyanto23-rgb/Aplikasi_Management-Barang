package org.example.app

import java.sql.ResultSet
import java.time.LocalDateTime

class BarangDao {

    fun insert(barang: Barang) {
        val sql = """
            INSERT INTO barang (id, nama, jenis, jumlah, harga, gudang, last_updated)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """.trimIndent()

        val conn = DatabaseConnection.getConnection()
        conn.prepareStatement(sql).use {
            it.setString(1, barang.id)
            it.setString(2, barang.nama)
            it.setString(3, barang.jenis)
            it.setInt(4, barang.jumlah)
            it.setDouble(5, barang.harga)
            it.setString(6, barang.gudang)
            it.setString(7, barang.lastUpdated.toString())
            it.executeUpdate()
        }
    }

    fun update(barang: Barang) {
        val sql = """
            UPDATE barang SET
                nama = ?, jenis = ?, jumlah = ?, harga = ?, gudang = ?, last_updated = ?
            WHERE id = ?
        """.trimIndent()

        val conn = DatabaseConnection.getConnection()
        conn.prepareStatement(sql).use {
            it.setString(1, barang.nama)
            it.setString(2, barang.jenis)
            it.setInt(3, barang.jumlah)
            it.setDouble(4, barang.harga)
            it.setString(5, barang.gudang)
            it.setString(6, barang.lastUpdated.toString())
            it.setString(7, barang.id)
            it.executeUpdate()
        }
    }

    fun delete(id: String) {
        val conn = DatabaseConnection.getConnection()
        conn.prepareStatement("DELETE FROM barang WHERE id = ?").use {
            it.setString(1, id)
            it.executeUpdate()
        }
    }

    fun deleteAll() {
        val conn = DatabaseConnection.getConnection()
        conn.createStatement().use {
            it.execute("DELETE FROM barang")
        }
    }

    fun findAll(): List<Barang> {
        val result = mutableListOf<Barang>()
        val sql = "SELECT * FROM barang"

        val conn = DatabaseConnection.getConnection()
        conn.createStatement().use { stmt ->
            val rs = stmt.executeQuery(sql)
            while (rs.next()) {
                result.add(rs.toBarang())
            }
        }
        return result
    }

    fun filter(
        id: String?,
        nama: String?,
        jenis: String?,
        gudang: String?
    ): List<Barang> {
        val conditions = mutableListOf<String>()

        if (!id.isNullOrBlank()) conditions.add("id LIKE '%$id%'")
        if (!nama.isNullOrBlank()) conditions.add("nama LIKE '%$nama%'")
        if (!jenis.isNullOrBlank()) conditions.add("jenis = '$jenis'")
        if (!gudang.isNullOrBlank()) conditions.add("gudang = '$gudang'")

        val where = if (conditions.isEmpty()) "" else "WHERE " + conditions.joinToString(" AND ")
        val sql = "SELECT * FROM barang $where"

        val result = mutableListOf<Barang>()
        val conn = DatabaseConnection.getConnection()
        conn.createStatement().use {
            val rs = it.executeQuery(sql)
            while (rs.next()) result.add(rs.toBarang())
        }
        return result
    }

    private fun ResultSet.toBarang(): Barang =
        Barang(
            id = getString("id"),
            nama = getString("nama"),
            jenis = getString("jenis"),
            jumlah = getInt("jumlah"),
            harga = getDouble("harga"),
            gudang = getString("gudang"),
            lastUpdated = LocalDateTime.parse(getString("last_updated"))
        )
}
