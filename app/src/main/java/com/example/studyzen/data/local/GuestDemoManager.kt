package com.example.studyzen.data.local

import com.example.studyzen.data.local.database.ZenSathiDatabase
import com.example.studyzen.data.local.entity.*
import com.example.studyzen.data.model.ApprovalStatus
import com.example.studyzen.data.model.AssessmentType
import com.example.studyzen.data.model.NotificationCategory
import com.example.studyzen.data.model.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object GuestDemoManager {
    const val GUEST_EMAIL = "guest_demo@zensathi.app"
    const val GUEST_NAME = "Guest Student (Demo)"

    suspend fun seedGuestDemoData(database: ZenSathiDatabase) = withContext(Dispatchers.IO) {
        // Seed Guest User Record
        val guestUser = UserEntity(
            email = GUEST_EMAIL,
            passwordHash = "guest_demo_hash",
            name = GUEST_NAME,
            role = UserRole.STUDENT,
            approvalStatus = ApprovalStatus.APPROVED
        )
        database.userDao().insertUser(guestUser)

        val profile = StudentProfileEntity(
            userEmail = GUEST_EMAIL,
            institution = "ZenSathi Demo Campus",
            course = "B.Tech",
            department = "Computer Science",
            semester = "Semester 5",
            academicYear = "2026-2027"
        )
        database.userDao().insertStudentProfile(profile)

        // Seed Sample Mood
        database.moodDao().insert(
            MoodEntity(
                userId = GUEST_EMAIL,
                moodType = "Calm",
                rating = 4,
                note = "Completed Data Structures review session!",
                dateString = "2026-12-01"
            )
        )

        // Seed Sample Stress Record
        database.stressDao().insert(
            StressEntity(
                userId = GUEST_EMAIL,
                stressPercentage = 25,
                status = "Lower Stress Range",
                dateString = "2026-12-01"
            )
        )

        // Seed Sample Exam
        database.examDao().insert(
            ExamEntity(
                userId = GUEST_EMAIL,
                subject = "Data Structures & Algorithms",
                examDateTimestamp = System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000L),
                examDateString = "2026-12-08"
            )
        )

        // Seed Sample Material
        database.studyMaterialDao().insertMaterial(
            StudyMaterialEntity(
                title = "Demo: Operating Systems Notes",
                description = "Sample faculty study notes for OS processes and threads.",
                course = "B.Tech",
                department = "Computer Science",
                semester = "Semester 5",
                subject = "Operating Systems",
                unit = "Unit 1",
                topic = "Process Scheduling",
                academicYear = "2026-2027",
                facultyEmail = "prof.demo@zensathi.app",
                fileType = "PDF",
                fileUrl = "https://mock-storage.zensathi.app/demo_os_notes.pdf",
                isPublished = true
            )
        )

        // Seed Sample Assignment
        database.assessmentDao().insertAssignment(
            AssignmentEntity(
                title = "Demo Assignment: Array Algorithms",
                description = "Implement binary search and bubble sort in Kotlin.",
                subject = "Data Structures",
                unit = "Unit 1",
                course = "B.Tech",
                semester = "Semester 5",
                dueDate = System.currentTimeMillis() + (5 * 24 * 60 * 60 * 1000L),
                totalMarks = 50,
                type = AssessmentType.FILE_UPLOAD,
                facultyEmail = "prof.demo@zensathi.app"
            )
        )

        // Seed Sample Notification
        database.notificationDao().insertNotification(
            NotificationEntity(
                userEmail = GUEST_EMAIL,
                title = "Welcome to ZenSathi Demo!",
                message = "Explore student, faculty, and admin features in isolated demo mode.",
                category = NotificationCategory.SYSTEM
            )
        )

        // Seed Sample Badge
        database.badgeDao().insertBadge(
            BadgeEntity(
                userEmail = GUEST_EMAIL,
                badgeCode = "FIRST_STEP",
                title = "First Step",
                description = "Explored ZenSathi Demo Features",
                icon = "🥇"
            )
        )
    }

    suspend fun resetGuestDemoData(database: ZenSathiDatabase) = withContext(Dispatchers.IO) {
        database.notificationDao().deleteAllForUser(GUEST_EMAIL)
        seedGuestDemoData(database)
    }
}
