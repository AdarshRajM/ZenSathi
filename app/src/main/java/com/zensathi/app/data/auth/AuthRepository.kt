package com.example.studyzen.data.auth

import com.example.studyzen.data.local.dao.UserDao
import com.example.studyzen.data.local.entity.FacultyProfileEntity
import com.example.studyzen.data.local.entity.StudentProfileEntity
import com.example.studyzen.data.local.entity.UserEntity
import com.example.studyzen.data.model.ApprovalStatus
import com.example.studyzen.data.model.UserRole
import com.example.studyzen.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.delay

sealed class AuthResult {
    data class Success(val email: String, val name: String, val role: String, val isGuest: Boolean) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

/**
 * Authentication Repository.
 * Now using the local Room Database instead of an in-memory mock.
 */
class AuthRepository(
    private val preferencesRepository: UserPreferencesRepository,
    private val userDao: UserDao
) {
    suspend fun login(email: String, password: String): AuthResult {
        delay(1000)

        val trimmedEmail = email.trim().lowercase()
        val user = userDao.getUserByEmail(trimmedEmail)

        return if (user != null && user.passwordHash == password) {
            if (user.role == UserRole.FACULTY && user.approvalStatus == ApprovalStatus.PENDING) {
                AuthResult.Error("Your faculty account is pending approval by an admin.")
            } else {
                preferencesRepository.saveUserSession(trimmedEmail, user.name, user.role.name, isGuest = false)
                AuthResult.Success(trimmedEmail, user.name, user.role.name, isGuest = false)
            }
        } else {
            AuthResult.Error("Invalid credentials. Please try again.")
        }
    }

    suspend fun registerStudent(
        name: String, email: String, password: String,
        institution: String, course: String, department: String,
        semester: String, academicYear: String
    ): AuthResult {
        delay(1000)
        val trimmedEmail = email.trim().lowercase()
        
        if (userDao.getUserByEmail(trimmedEmail) != null) {
            return AuthResult.Error("An account with this email already exists.")
        }
        
        val userEntity = UserEntity(
            email = trimmedEmail,
            passwordHash = password, // In production, this must be hashed securely
            name = name.trim(),
            role = UserRole.STUDENT,
            approvalStatus = ApprovalStatus.N_A
        )
        userDao.insertUser(userEntity)
        
        val studentProfile = StudentProfileEntity(
            userEmail = trimmedEmail,
            institution = institution.trim(),
            course = course.trim(),
            department = department.trim(),
            semester = semester.trim(),
            academicYear = academicYear.trim()
        )
        userDao.insertStudentProfile(studentProfile)
        
        preferencesRepository.saveUserSession(trimmedEmail, userEntity.name, UserRole.STUDENT.name, isGuest = false)
        return AuthResult.Success(trimmedEmail, userEntity.name, UserRole.STUDENT.name, isGuest = false)
    }
    
    suspend fun registerFaculty(
        name: String, email: String, password: String,
        facultyId: String, institution: String, department: String,
        designation: String, subjectsTaught: String
    ): AuthResult {
        delay(1000)
        val trimmedEmail = email.trim().lowercase()
        
        if (userDao.getUserByEmail(trimmedEmail) != null) {
            return AuthResult.Error("An account with this email already exists.")
        }
        
        val userEntity = UserEntity(
            email = trimmedEmail,
            passwordHash = password,
            name = name.trim(),
            role = UserRole.FACULTY,
            approvalStatus = ApprovalStatus.PENDING
        )
        userDao.insertUser(userEntity)
        
        val facultyProfile = FacultyProfileEntity(
            userEmail = trimmedEmail,
            facultyId = facultyId.trim(),
            institution = institution.trim(),
            department = department.trim(),
            designation = designation.trim(),
            subjectsTaught = subjectsTaught.trim()
        )
        userDao.insertFacultyProfile(facultyProfile)
        
        // We do NOT save the user session here because faculty accounts must be approved first.
        return AuthResult.Success(trimmedEmail, userEntity.name, UserRole.FACULTY.name, isGuest = false)
    }

    suspend fun resetPassword(email: String): AuthResult {
        delay(800)
        val trimmedEmail = email.trim().lowercase()
        return if (trimmedEmail.contains("@") && trimmedEmail.contains(".")) {
            AuthResult.Success(trimmedEmail, "", "", isGuest = false)
        } else {
            AuthResult.Error("Please enter a valid email address.")
        }
    }

    suspend fun loginAsGuest(): AuthResult {
        delay(500)
        val guestEmail = "guest@zensathi.local"
        val guestName = "Guest Student"
        val guestRole = UserRole.STUDENT.name
        preferencesRepository.saveUserSession(guestEmail, guestName, guestRole, isGuest = true)
        return AuthResult.Success(guestEmail, guestName, guestRole, isGuest = true)
    }

    suspend fun loginWithGoogle(email: String = "student.google@zensathi.app", name: String = "Google Student"): AuthResult {
        delay(800)
        val trimmedEmail = email.trim().lowercase()
        val existingUser = userDao.getUserByEmail(trimmedEmail)
        if (existingUser == null) {
            val newUser = UserEntity(
                email = trimmedEmail,
                passwordHash = "google_oauth_secure",
                name = name,
                role = UserRole.STUDENT,
                approvalStatus = ApprovalStatus.APPROVED
            )
            userDao.insertUser(newUser)
            val studentProfile = StudentProfileEntity(
                userEmail = trimmedEmail,
                institution = "ZenSathi Google Campus",
                course = "B.Tech",
                department = "Computer Science",
                semester = "Semester 5",
                academicYear = "2026-2027"
            )
            userDao.insertStudentProfile(studentProfile)
        }
        preferencesRepository.saveUserSession(trimmedEmail, name, UserRole.STUDENT.name, isGuest = false)
        return AuthResult.Success(trimmedEmail, name, UserRole.STUDENT.name, isGuest = false)
    }

    suspend fun logout() {
        preferencesRepository.clearUserSession()
    }
}
