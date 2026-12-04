package com.example.studyzen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.studyzen.data.local.entity.MoodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(mood: MoodEntity): Long

    @Update
    suspend fun update(mood: MoodEntity)

    @Delete
    suspend fun delete(mood: MoodEntity)

    @Query("DELETE FROM moods WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM moods WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAllByUser(userId: String): Flow<List<MoodEntity>>

    @Query("SELECT * FROM moods WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): MoodEntity?

    @Query("SELECT * FROM moods WHERE userId = :userId AND dateString = :dateString ORDER BY timestamp DESC")
    fun getByDate(userId: String, dateString: String): Flow<List<MoodEntity>>

    @Query("SELECT * FROM moods WHERE userId = :userId AND timestamp >= :startTime ORDER BY timestamp DESC")
    fun getWeeklyByUser(userId: String, startTime: Long): Flow<List<MoodEntity>>
}
