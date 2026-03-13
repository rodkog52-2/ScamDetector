package com.scamdetector.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ScanDao {
    @Insert
    suspend fun insert(entry: ScanEntry)

    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC LIMIT 50")
    suspend fun getRecent(): List<ScanEntry>

    @Query("DELETE FROM scan_history")
    suspend fun clearAll()
}
