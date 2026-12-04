package com.example.studyzen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.studyzen.data.local.entity.StressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(stress: StressEntity): Long

    @Update
    suspend fun update(stress: StressEntity)

    @Delete
    suspend fun delete(stress: StressEntity)

    @Query("SELECT * FROM stress_records WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAllByUser(userId: String): Flow<List<StressEntity>>

    @Query("SELECT * FROM stress_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): StressEntity?

    @Query("SELECT * FROM stress_records WHERE userId = :userId AND dateString = :dateString ORDER BY timestamp DESC")
    fun getByDate(userId: String, dateString: String): Flow<List<StressEntity>>

    @Query("SELECT * FROM stress_records WHERE userId = :userId AND timestamp >= :startTime ORDER BY timestamp DESC")
    fun getWeeklyByUser(userId: String, startTime: Long): Flow<List<StressEntity>>
}
