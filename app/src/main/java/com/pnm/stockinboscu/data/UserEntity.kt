package com.pnm.stockinboscu.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tabel_pengguna")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val phone: String = "",
    val password: String
)