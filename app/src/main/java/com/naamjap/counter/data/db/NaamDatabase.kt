package com.naamjap.counter.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.naamjap.counter.data.model.DailyNaam

@Database(entities = [DailyNaam::class], version = 1, exportSchema = false)
abstract class NaamDatabase : RoomDatabase() {

    abstract fun dailyNaamDao(): DailyNaamDao

    companion object {
        @Volatile
        private var INSTANCE: NaamDatabase? = null

        fun getInstance(context: Context): NaamDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NaamDatabase::class.java,
                    "naam_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
