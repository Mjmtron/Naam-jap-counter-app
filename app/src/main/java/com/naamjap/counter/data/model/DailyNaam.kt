package com.naamjap.counter.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_naam")
data class DailyNaam(
    @PrimaryKey val date: String,   // format: "yyyy-MM-dd"
    val naamCount: Long = 0L
)
