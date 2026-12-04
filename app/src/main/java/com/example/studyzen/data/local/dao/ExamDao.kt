package com.example.studyzen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.studyzen.data.local.entity.ExamEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExamDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exam: ExamEntity): Long

    @Update
    suspend fun update(exam: ExamEntity)

    @Delete
    suspend fun delete(exam: ExamEntity)

    @Query("DELETE FROM exams WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM exams WHERE userId = :userId ORDER BY examDateTimestamp ASC")
    fun getAllByUser(userId: String): Flow<List<ExamEntity>>

    @Query("SELECT * FROM exams WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ExamEntity?

    @Query("SELECT * FROM exams WHERE userId = :userId AND isCompleted = 0 ORDER BY examDateTimestamp ASC")
    fun getUpcomingByUser(userId: String): Flow<List<ExamEntity>>
}
