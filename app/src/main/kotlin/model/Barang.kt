package org.example.app

import java.time.LocalDateTime

data class Barang(
    val id: String,
    var nama: String,
    var jenis: String,
    var jumlah: Int,
    var harga: Double,
    var gudang: String,
    var lastUpdated: LocalDateTime = LocalDateTime.now()
)
