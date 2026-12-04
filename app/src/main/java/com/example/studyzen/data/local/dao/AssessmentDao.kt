package com.example.studyzen.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.studyzen.data.local.entity.AssignmentEntity
import com.example.studyzen.data.local.entity.SubmissionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AssessmentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: AssignmentEntity)

    @Update
    suspend fun updateAssignment(assignment: AssignmentEntity)

    @Query("SELECT * FROM assignments WHERE facultyEmail = :facultyEmail ORDER BY dueDate DESC")
    fun getAssignmentsByFaculty(facultyEmail: String): Flow<List<AssignmentEntity>>

    @Query("SELECT * FROM assignments WHERE course = :course AND semester = :semester ORDER BY dueDate ASC")
    fun getAssignmentsForStudent(course: String, semester: String): Flow<List<AssignmentEntity>>

    @Query("SELECT * FROM assignments WHERE id = :id")
    suspend fun getAssignmentById(id: Int): AssignmentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmission(submission: SubmissionEntity)

    @Update
    suspend fun updateSubmission(submission: SubmissionEntity)

    @Query("SELECT * FROM submissions WHERE assignmentId = :assignmentId")
    fun getSubmissionsForAssignment(assignmentId: Int): Flow<List<SubmissionEntity>>

    @Query("SELECT * FROM submissions WHERE assignmentId = :assignmentId AND studentEmail = :studentEmail")
    fun getSubmissionFlow(assignmentId: Int, studentEmail: String): Flow<SubmissionEntity?>

    @Query("SELECT * FROM submissions WHERE assignmentId = :assignmentId AND studentEmail = :studentEmail")
    suspend fun getSubmission(assignmentId: Int, studentEmail: String): SubmissionEntity?
}
