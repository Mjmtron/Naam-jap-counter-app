package com.naamjap.counter.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.naamjap.counter.data.model.DailyNaam

@Dao
interface DailyNaamDao {

    @Query("SELECT * FROM daily_naam ORDER BY date DESC")
    fun getAllRecordsLive(): LiveData<List<DailyNaam>>

    @Query("SELECT * FROM daily_naam ORDER BY date DESC")
    suspend fun getAllRecords(): List<DailyNaam>

    @Query("SELECT * FROM daily_naam WHERE date = :date LIMIT 1")
    fun getRecordForDateLive(date: String): LiveData<DailyNaam?>

    @Query("SELECT * FROM daily_naam WHERE date = :date LIMIT 1")
    suspend fun getRecordForDate(date: String): DailyNaam?

    @Query("SELECT COALESCE(SUM(naamCount), 0) FROM daily_naam")
    fun getTotalNaamLive(): LiveData<Long>

    @Query("SELECT COALESCE(SUM(naamCount), 0) FROM daily_naam")
    suspend fun getTotalNaam(): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRecord(record: DailyNaam)

    @Query("UPDATE daily_naam SET naamCount = naamCount + :delta WHERE date = :date")
    suspend fun updateNaamCount(date: String, delta: Long)

    @Query("DELETE FROM daily_naam")
    suspend fun deleteAll()
}
