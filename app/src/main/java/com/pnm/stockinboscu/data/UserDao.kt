package com.pnm.stockinboscu.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDao {
    // Menyimpan data akun baru
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    // Mencari pengguna berdasarkan username (untuk validasi Login dan Register)
    @Query("SELECT * FROM tabel_pengguna WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    // Perbarui data pengguna di database
    @androidx.room.Update
    suspend fun updateUser(user: UserEntity): Int
}