package com.example.studyzen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.studyzen.data.local.entity.JournalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(journal: JournalEntity): Long

    @Update
    suspend fun update(journal: JournalEntity)

    @Delete
    suspend fun delete(journal: JournalEntity)

    @Query("DELETE FROM journals WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM journals WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAllByUser(userId: String): Flow<List<JournalEntity>>

    @Query("SELECT * FROM journals WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): JournalEntity?

    @Query("SELECT * FROM journals WHERE userId = :userId AND dateString = :dateString ORDER BY timestamp DESC")
    fun getByDate(userId: String, dateString: String): Flow<List<JournalEntity>>
}
