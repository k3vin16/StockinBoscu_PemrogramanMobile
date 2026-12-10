package com.pnm.stockinboscu.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface NotifikasiDao {
    @Insert
    suspend fun insertNotifikasi(notifikasi: NotifikasiEntity)

    @Query("SELECT * FROM tabel_notifikasi WHERE username = :username OR username = '' ORDER BY waktu DESC")
    suspend fun getAllNotifikasi(username: String): List<NotifikasiEntity>

    @Query("UPDATE tabel_notifikasi SET isRead = 1 WHERE username = :username OR username = ''")
    suspend fun tandaiSemuaDibaca(username: String)
}