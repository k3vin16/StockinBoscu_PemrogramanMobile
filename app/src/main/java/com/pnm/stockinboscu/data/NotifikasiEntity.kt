package com.pnm.stockinboscu.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tabel_notifikasi")
data class NotifikasiEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "username")
    val username: String = "",

    val judul: String,
    val pesan: String,
    val kategori: String, // "TRANSAKSI", "PRODUK", "STOK", "INSIGHT"
    val waktu: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)