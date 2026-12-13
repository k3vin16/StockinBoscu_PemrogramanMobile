package com.pnm.stockinboscu.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Query("SELECT * FROM tabel_transaksi WHERE username = :username ORDER BY id DESC")
    suspend fun getAllTransactions(username: String): List<TransactionEntity>

    @Query("SELECT * FROM tabel_transaksi WHERE username = :username ORDER BY id DESC")
    fun getAllTransactionsSync(username: String): List<TransactionEntity>
}