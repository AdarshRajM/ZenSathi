package com.example.studyzen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.studyzen.data.local.entity.MeditationHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MeditationHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(meditation: MeditationHistoryEntity): Long

    @Update
    suspend fun update(meditation: MeditationHistoryEntity)

    @Delete
    suspend fun delete(meditation: MeditationHistoryEntity)

    @Query("SELECT * FROM meditation_history WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAllByUser(userId: String): Flow<List<MeditationHistoryEntity>>

    @Query("SELECT * FROM meditation_history WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): MeditationHistoryEntity?

    @Query("SELECT * FROM meditation_history WHERE userId = :userId AND timestamp >= :startTime ORDER BY timestamp DESC")
    fun getWeeklyByUser(userId: String, startTime: Long): Flow<List<MeditationHistoryEntity>>

    @Query("SELECT COUNT(*) FROM meditation_history WHERE userId = :userId")
    fun getSessionCountByUser(userId: String): Flow<Int>
}
