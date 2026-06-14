package com.example.sleeptracker.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_sleep_tracker_table")
data class SleepEntry(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0L,

    @ColumnInfo(name = "start_time_milli")
    val bedTimeMilli: Long,

    @ColumnInfo(name = "end_time_milli")
    var wakeTimeMilli: Long,

    @ColumnInfo(name = "sleep_quality")
    var quality: Int,

    @ColumnInfo(name = "notes")
    var notes: String = ""
) {
    val durationMilli: Long
        get() = wakeTimeMilli - bedTimeMilli

    val durationHours: Double
        get() = Math.round((durationMilli.toDouble() / (1000 * 60 * 60)) * 10.0) / 10.0
}
