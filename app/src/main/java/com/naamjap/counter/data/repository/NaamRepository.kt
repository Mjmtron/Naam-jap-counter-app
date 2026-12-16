package com.naamjap.counter.data.repository

import androidx.lifecycle.LiveData
import com.naamjap.counter.data.db.DailyNaamDao
import com.naamjap.counter.data.model.DailyNaam

class NaamRepository(private val dao: DailyNaamDao) {

    fun getAllRecordsLive(): LiveData<List<DailyNaam>> = dao.getAllRecordsLive()

    fun getRecordForDateLive(date: String): LiveData<DailyNaam?> = dao.getRecordForDateLive(date)

    fun getTotalNaamLive(): LiveData<Long> = dao.getTotalNaamLive()

    suspend fun getAllRecords(): List<DailyNaam> = dao.getAllRecords()

    suspend fun getTotalNaam(): Long = dao.getTotalNaam()

    suspend fun addNaam(date: String, delta: Long) {
        val existing = dao.getAllRecords().find { it.date == date }
        if (existing == null) {
            dao.insertRecord(DailyNaam(date, maxOf(0L, delta)))
        } else {
            dao.updateNaamCount(date, delta)
        }
    }

    suspend fun resetAll() {
        dao.deleteAll()
    }
}
