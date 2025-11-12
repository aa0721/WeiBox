package com.example.weiboxx.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sign_in_records")
data class SignInRecord(
    @PrimaryKey val date: String // 格式：yyyy-MM-dd
)