package com.example.studyzen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.studyzen.data.local.entity.SleepEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(sleep: SleepEntity): Long

    @Update
    suspend fun update(sleep: SleepEntity)

    @Delete
    suspend fun delete(sleep: SleepEntity)

    @Query("SELECT * FROM sleep_records WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAllByUser(userId: String): Flow<List<SleepEntity>>

    @Query("SELECT * FROM sleep_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SleepEntity?

    @Query("SELECT * FROM sleep_records WHERE userId = :userId AND dateString = :dateString ORDER BY timestamp DESC")
    fun getByDate(userId: String, dateString: String): Flow<List<SleepEntity>>
}
