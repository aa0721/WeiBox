package com.example.weiboxx.repository

import com.example.weiboxx.database.dao.SignInDao
import com.example.weiboxx.data.model.SignInRecord
import java.text.SimpleDateFormat
import java.util.*

class SignInRepository(private val signInDao: SignInDao) {

    private val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    suspend fun signIn(): Boolean {
        val today = formatter.format(Date())
        val existing = signInDao.getRecordByDate(today)
        return if (existing == null) {
            signInDao.insert(SignInRecord(today))
            true
        } else {
            false
        }
    }

    suspend fun getConsecutiveDays(): Int {
        val records = signInDao.getAllRecords()
        if (records.isEmpty()) return 0

        var count = 1
        val calendar = Calendar.getInstance()
        var lastDate = formatter.parse(records[0].date)!!

        for (i in 1 until records.size) {
            calendar.time = lastDate
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            val expectedDate = formatter.format(calendar.time)
            if (records[i].date == expectedDate) {
                count++
                lastDate = formatter.parse(records[i].date)!!
            } else {
                break
            }
        }
        return count
    }
}