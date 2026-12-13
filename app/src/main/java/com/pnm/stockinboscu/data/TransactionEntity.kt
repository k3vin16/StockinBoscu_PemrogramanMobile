package com.pnm.stockinboscu.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tabel_transaksi")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "username")
    val username: String = "",

    @ColumnInfo(name = "transaction_id")
    val transactionId: String = "",

    @ColumnInfo(name = "waktu")
    val waktu: String = "",

    @ColumnInfo(name = "total_harga")
    val totalHarga: Int = 0,

    @ColumnInfo(name = "total_item")
    val totalItem: Int = 0,

    @ColumnInfo(name = "metode_pembayaran")
    val metodePembayaran: String = "TUNAI",

    @ColumnInfo(name = "rincian_barang")
    val rincianBarang: String = ""
)