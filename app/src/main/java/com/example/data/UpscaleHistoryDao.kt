package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UpscaleHistoryDao {
    @Query("SELECT * FROM upscale_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<UpscaleHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(item: UpscaleHistoryEntity): Long

    @Query("DELETE FROM upscale_history WHERE id = :id")
    suspend fun deleteHistoryById(id: Long)

    @Query("DELETE FROM upscale_history")
    suspend fun clearAllHistory()
}
