package com.pnm.stockinboscu.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tabel_produk")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "username")
    val username: String = "",

    @ColumnInfo(name = "barcode")
    val barcode: String,

    @ColumnInfo(name = "nama_produk")
    val namaProduk: String,

    @ColumnInfo(name = "harga_beli")
    val hargaBeli: Int,

    @ColumnInfo(name = "harga_jual")
    val hargaJual: Int,

    @ColumnInfo(name = "stok")
    var stok: Int,

    @ColumnInfo(name = "jumlah_terjual")
    var jumlahTerjual: Int = 0,

    @ColumnInfo(name = "isSynced")
    var isSynced: Boolean = false,

    @ColumnInfo(name = "foto_uri")
    val fotoUri: String? = null
)