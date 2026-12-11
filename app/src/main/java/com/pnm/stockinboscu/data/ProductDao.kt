package com.pnm.stockinboscu.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface ProductDao {
    // Tambah barang baru
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    // Cari barang spesifik milik user tertentu lewat pemindai barcode
    @Query("SELECT * FROM tabel_produk WHERE barcode = :barcode AND username = :username LIMIT 1")
    suspend fun getProductByBarcode(barcode: String, username: String): ProductEntity?

    // Cari barang berdasarkan pencarian nama produk fleksibel untuk AI Object Detection
    @Query("SELECT * FROM tabel_produk WHERE nama_produk LIKE :query AND username = :username LIMIT 1")
    suspend fun getProductByNameQuery(query: String, username: String): ProductEntity?

    @Query("SELECT * FROM tabel_produk WHERE nama_produk LIKE :query LIMIT 1")
    suspend fun getProductByNameQuery(query: String): ProductEntity?

    // Cari barang berdasarkan nama atau barcode fleksibel
    @Query("SELECT * FROM tabel_produk WHERE (nama_produk LIKE :query OR barcode = :rawLabel) AND username = :username LIMIT 1")
    suspend fun getProductByNameOrBarcode(query: String, rawLabel: String, username: String): ProductEntity?

    // Perbarui data barang
    @Update
    suspend fun updateProduct(product: ProductEntity): Int

    // Tarik daftar semua barang khusus milik user/toko yang sedang login
    @Query("SELECT * FROM tabel_produk WHERE username = :username")
    suspend fun getAllProducts(username: String): List<ProductEntity>

    // Tarik data transaksi offline yang belum terkirim ke server
    @Query("SELECT * FROM tabel_produk WHERE isSynced = 0 AND username = :username")
    suspend fun getUnsyncedProducts(username: String): List<ProductEntity>

    // Tarik barang milik user dengan stok menipis (stok <= 5) untuk Insight AI
    @Query("SELECT * FROM tabel_produk WHERE stok <= 5 AND username = :username ORDER BY stok ASC")
    suspend fun getLowStockProducts(username: String): List<ProductEntity>

    // Query List biasa tanpa LiveData / suspend untuk sync langsung di Dispatchers.IO
    @Query("SELECT * FROM tabel_produk")
    fun getAllProductsSync(): List<ProductEntity>

    @Query("SELECT * FROM tabel_produk WHERE username = :username")
    fun getAllProductsSync(username: String): List<ProductEntity>
}