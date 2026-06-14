package com.example.sleeptracker.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface SleepDao {

    @Insert
    suspend fun insert(entry: SleepEntry)

    @Update
    suspend fun update(entry: SleepEntry)

    @Delete
    suspend fun delete(entry: SleepEntry)

    @Query("SELECT * from daily_sleep_tracker_table WHERE id = :key")
    suspend fun get(key: Long): SleepEntry?

    @Query("DELETE FROM daily_sleep_tracker_table")
    suspend fun clear()

    @Query("SELECT * FROM daily_sleep_tracker_table ORDER BY start_time_milli DESC")
    fun getAllEntries(): LiveData<List<SleepEntry>>

    @Query("SELECT * FROM daily_sleep_tracker_table ORDER BY id DESC LIMIT 1")
    suspend fun getLastEntry(): SleepEntry?

    @Query("SELECT * FROM daily_sleep_tracker_table WHERE start_time_milli >= :startTime ORDER BY start_time_milli ASC")
    fun getEntriesAfter(startTime: Long): LiveData<List<SleepEntry>>
}
