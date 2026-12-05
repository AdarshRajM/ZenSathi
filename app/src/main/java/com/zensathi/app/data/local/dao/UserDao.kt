package com.example.studyzen.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.studyzen.data.local.entity.FacultyProfileEntity
import com.example.studyzen.data.local.entity.StudentProfileEntity
import com.example.studyzen.data.local.entity.UserEntity
import com.example.studyzen.data.model.ApprovalStatus
import com.example.studyzen.data.model.UserRole
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudentProfile(profile: StudentProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFacultyProfile(profile: FacultyProfileEntity)

    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE role = :role")
    fun getUsersByRole(role: UserRole): Flow<List<UserEntity>>

    @Query("SELECT * FROM student_profiles WHERE userEmail = :email")
    suspend fun getStudentProfile(email: String): StudentProfileEntity?

    @Query("SELECT * FROM faculty_profiles WHERE userEmail = :email")
    suspend fun getFacultyProfile(email: String): FacultyProfileEntity?

    @Query("UPDATE users SET approvalStatus = :status WHERE email = :email")
    suspend fun updateApprovalStatus(email: String, status: ApprovalStatus)
    
    @Query("SELECT * FROM users WHERE role = 'FACULTY' AND approvalStatus = 'PENDING'")
    fun getPendingFaculty(): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'STUDENT'")
    fun getStudentCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'FACULTY' AND approvalStatus = 'APPROVED'")
    fun getFacultyCount(): Flow<Int>

    @Query("SELECT * FROM users WHERE role = 'STUDENT'")
    fun getAllStudents(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE role = 'FACULTY'")
    fun getAllFaculty(): Flow<List<UserEntity>>
}
