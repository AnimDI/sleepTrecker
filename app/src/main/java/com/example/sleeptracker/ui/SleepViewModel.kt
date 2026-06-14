package com.example.sleeptracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.sleeptracker.data.SleepDatabase
import com.example.sleeptracker.data.SleepEntry
import kotlinx.coroutines.launch

class SleepViewModel(application: Application) : AndroidViewModel(application) {

    private val database = SleepDatabase.getInstance(application)
    val sleepDao = database.sleepDao

    val allEntries: LiveData<List<SleepEntry>> = sleepDao.getAllEntries()

    fun getEntriesForLastDays(days: Int = 7): LiveData<List<SleepEntry>> {
        val timeLimit = System.currentTimeMillis() - (days * 24 * 60 * 60 * 1000L)
        return sleepDao.getEntriesAfter(timeLimit)
    }

    fun insertEntry(bedTime: Long, wakeTime: Long, quality: Int, notes: String) {
        viewModelScope.launch {
            val newEntry = SleepEntry(
                bedTimeMilli = bedTime,
                wakeTimeMilli = wakeTime,
                quality = quality,
                notes = notes
            )
            sleepDao.insert(newEntry)
        }
    }

    fun updateEntry(entry: SleepEntry) {
        viewModelScope.launch {
            sleepDao.update(entry)
        }
    }

    fun deleteEntry(entry: SleepEntry) {
        viewModelScope.launch {
            sleepDao.delete(entry)
        }
    }

    fun clearAllEntries() {
        viewModelScope.launch {
            sleepDao.clear()
        }
    }
}
