package com.example.studyzen.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.studyzen.data.local.entity.DoubtEntity
import com.example.studyzen.data.local.entity.DoubtFollowupEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DoubtDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoubt(doubt: DoubtEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFollowup(followup: DoubtFollowupEntity)

    @Query("SELECT * FROM doubts WHERE studentEmail = :email ORDER BY timestamp DESC")
    fun getDoubtsForStudent(email: String): Flow<List<DoubtEntity>>

    @Query("SELECT * FROM doubts WHERE id = :id LIMIT 1")
    suspend fun getDoubtById(id: Int): DoubtEntity?

    @Query("SELECT * FROM doubt_followups WHERE doubtId = :doubtId ORDER BY timestamp ASC")
    fun getFollowupsForDoubt(doubtId: Int): Flow<List<DoubtFollowupEntity>>
}
