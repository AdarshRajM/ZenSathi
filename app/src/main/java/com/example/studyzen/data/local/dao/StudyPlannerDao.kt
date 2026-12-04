package com.example.studyzen.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.studyzen.data.local.entity.StudyPlanEntity
import com.example.studyzen.data.local.entity.StudyTaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyPlannerDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyPlan(plan: StudyPlanEntity): Long

    @Query("SELECT * FROM study_plans WHERE userEmail = :email AND isActive = 1 ORDER BY createdAt DESC LIMIT 1")
    fun getActiveStudyPlan(email: String): Flow<StudyPlanEntity?>

    @Query("UPDATE study_plans SET isActive = 0 WHERE userEmail = :email")
    suspend fun deactivateAllPlans(email: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyTasks(tasks: List<StudyTaskEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: StudyTaskEntity): Long

    @Query("SELECT * FROM study_tasks WHERE planId = :planId AND scheduledDate = :date ORDER BY startTime ASC")
    fun getTasksForDate(planId: Int, date: Long): Flow<List<StudyTaskEntity>>

    @Query("SELECT * FROM study_tasks WHERE planId = :planId ORDER BY scheduledDate ASC, startTime ASC")
    fun getAllTasksForPlan(planId: Int): Flow<List<StudyTaskEntity>>

    @Update
    suspend fun updateTask(task: StudyTaskEntity)

    @Delete
    suspend fun deleteTask(task: StudyTaskEntity)

    @Query("UPDATE study_tasks SET isCompleted = :isCompleted WHERE id = :taskId")
    suspend fun updateTaskCompletion(taskId: Int, isCompleted: Boolean)
}
