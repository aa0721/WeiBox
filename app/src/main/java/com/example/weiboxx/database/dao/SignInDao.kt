package com.example.weiboxx.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.weiboxx.data.model.SignInRecord

@Dao
interface SignInDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(record: SignInRecord): Long

    @Query("SELECT * FROM sign_in_records WHERE date = :date LIMIT 1")
    suspend fun getRecordByDate(date: String): SignInRecord?

    @Query("SELECT * FROM sign_in_records ORDER BY date DESC")
    suspend fun getAllRecords(): List<SignInRecord>
}