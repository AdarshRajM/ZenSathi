package com.example.studyzen.data.repository

import com.example.studyzen.data.local.entity.ExamEntity
import com.example.studyzen.data.local.entity.FlashcardEntity
import com.example.studyzen.data.local.entity.AssignmentEntity
import com.example.studyzen.data.local.entity.NotificationEntity
import com.example.studyzen.data.local.entity.SubmissionEntity
import com.example.studyzen.data.local.entity.JournalEntity
import com.example.studyzen.data.local.entity.StudyPlanEntity
import com.example.studyzen.data.local.entity.StudyTaskEntity
import com.example.studyzen.data.local.entity.UserEntity
import com.example.studyzen.data.local.entity.StudyMaterialEntity
import com.example.studyzen.data.model.ApprovalStatus
import com.example.studyzen.data.local.entity.MeditationHistoryEntity
import com.example.studyzen.data.local.entity.MoodEntity
import com.example.studyzen.data.local.entity.SleepEntity
import com.example.studyzen.data.local.entity.QuizResultEntity
import com.example.studyzen.data.local.entity.StressEntity
import com.example.studyzen.data.local.entity.StudySessionEntity
import com.example.studyzen.data.local.entity.UserSettingsEntity
import com.example.studyzen.data.local.entity.MentorshipEntity
import com.example.studyzen.data.local.entity.MessageEntity
import com.example.studyzen.data.local.entity.SupportRequestEntity
import com.example.studyzen.data.model.SupportFacultyStatus
import com.example.studyzen.data.local.entity.SyllabusEntity
import com.example.studyzen.data.local.entity.SyllabusTopicEntity
import com.example.studyzen.data.local.entity.TopicExplanationEntity
import kotlinx.coroutines.flow.Flow
import com.example.studyzen.data.model.SupportStatus


interface ZenSathiRepository {

    // Mood
    suspend fun insertMood(mood: MoodEntity): Long
    suspend fun updateMood(mood: MoodEntity)
    suspend fun deleteMood(mood: MoodEntity)
    fun getMoodsByUser(userId: String): Flow<List<MoodEntity>>
    fun getMoodsByDate(userId: String, dateString: String): Flow<List<MoodEntity>>
    fun getWeeklyMoods(userId: String, startTime: Long): Flow<List<MoodEntity>>

    // Stress
    suspend fun insertStress(stress: StressEntity): Long
    fun getStressRecordsByUser(userId: String): Flow<List<StressEntity>>
    fun getWeeklyStressRecords(userId: String, startTime: Long): Flow<List<StressEntity>>

    // Sleep
    suspend fun insertSleep(sleep: SleepEntity): Long
    fun getSleepRecordsByUser(userId: String): Flow<List<SleepEntity>>

    // Exam
    suspend fun insertExam(exam: ExamEntity): Long
    suspend fun updateExam(exam: ExamEntity)
    suspend fun deleteExam(exam: ExamEntity)
    suspend fun deleteExamById(id: Long)
    fun getExamsByUser(userId: String): Flow<List<ExamEntity>>
    fun getUpcomingExamsByUser(userId: String): Flow<List<ExamEntity>>

    // Study Session
    suspend fun insertStudySession(session: StudySessionEntity): Long
    fun getStudySessionsByUser(userId: String): Flow<List<StudySessionEntity>>
    fun getWeeklyStudySessions(userId: String, startTime: Long): Flow<List<StudySessionEntity>>

    // Meditation History
    suspend fun insertMeditationHistory(meditation: MeditationHistoryEntity): Long
    fun getMeditationHistoryByUser(userId: String): Flow<List<MeditationHistoryEntity>>

    // Journal
    suspend fun insertJournal(journal: JournalEntity): Long
    suspend fun updateJournal(journal: JournalEntity)
    suspend fun deleteJournal(journal: JournalEntity)
    fun getJournalsByUser(userId: String): Flow<List<JournalEntity>>

    // User Settings
    suspend fun saveUserSettings(settings: UserSettingsEntity)
    fun getUserSettings(userId: String): Flow<UserSettingsEntity?>
    
    // Mentorship & Faculty Support
    suspend fun assignMentor(mentorship: MentorshipEntity)
    suspend fun getMentorshipForStudent(studentEmail: String): MentorshipEntity?
    fun getMentorshipsForFaculty(facultyEmail: String): Flow<List<MentorshipEntity>>
    suspend fun updateConsent(studentEmail: String, facultyEmail: String, consent: Boolean)
    suspend fun submitSupportRequest(request: SupportRequestEntity)
    fun getActiveSupportRequests(facultyEmail: String): Flow<List<SupportRequestEntity>>
    suspend fun updateSupportRequestStatus(requestId: Int, status: SupportFacultyStatus, notes: String)
    
    // Chat / Messages
    suspend fun sendMessage(message: MessageEntity)
    fun getChatHistory(user1: String, user2: String): Flow<List<MessageEntity>>
    suspend fun markMessagesAsRead(receiverEmail: String, senderEmail: String)
    
    // Admin Operations
    fun getPendingFaculty(): Flow<List<UserEntity>>
    suspend fun updateFacultyApprovalStatus(email: String, status: ApprovalStatus)
    
    // Wellness Analytics
    suspend fun getStudentAverageMood(studentEmail: String, facultyEmail: String, since: Long): Float?
    suspend fun getStudentAverageStress(studentEmail: String, facultyEmail: String, since: Long): Float?

    // Study Materials
    suspend fun insertStudyMaterial(material: StudyMaterialEntity)
    suspend fun updateStudyMaterial(material: StudyMaterialEntity)
    suspend fun deleteStudyMaterialById(id: Int)
    fun getStudyMaterialsByFaculty(facultyEmail: String): Flow<List<StudyMaterialEntity>>
    suspend fun updatePublishStatus(id: Int, isPublished: Boolean)
    suspend fun incrementDownloadCount(id: Int)
    fun getPublishedMaterialsForStudent(course: String, semester: String): Flow<List<StudyMaterialEntity>>
    fun searchPublishedMaterials(query: String): Flow<List<StudyMaterialEntity>>
    
    // AI Tutor & Syllabus
    suspend fun uploadSyllabus(syllabus: SyllabusEntity, topics: List<SyllabusTopicEntity>)
    fun getSyllabusesByStudent(email: String): Flow<List<SyllabusEntity>>
    fun getTopicsForSyllabus(syllabusId: Int): Flow<List<SyllabusTopicEntity>>
    suspend fun updateTopicStatus(topic: SyllabusTopicEntity)
    suspend fun getSavedExplanation(topicId: Int, language: String, level: String): TopicExplanationEntity?
    suspend fun saveExplanation(explanation: TopicExplanationEntity)
    
    // Flashcards & Quizzes
    suspend fun saveFlashcards(flashcards: List<FlashcardEntity>)
    fun getFlashcards(topicId: Int): Flow<List<FlashcardEntity>>
    suspend fun updateFlashcard(flashcard: FlashcardEntity)
    suspend fun saveQuizResult(result: QuizResultEntity)
    fun getQuizResults(syllabusId: Int): Flow<List<QuizResultEntity>>
    
    // Study Planner
    suspend fun saveStudyPlan(plan: StudyPlanEntity): Long
    fun getActiveStudyPlan(email: String): Flow<StudyPlanEntity?>
    suspend fun deactivateAllStudyPlans(email: String)
    suspend fun saveStudyTasks(tasks: List<StudyTaskEntity>)
    suspend fun updateStudyTask(task: StudyTaskEntity)
    suspend fun insertSingleStudyTask(task: StudyTaskEntity): Long
    suspend fun deleteStudyTask(task: StudyTaskEntity)
    fun getStudyTasksForDate(planId: Int, date: Long): Flow<List<StudyTaskEntity>>
    fun getAllTasksForPlan(planId: Int): Flow<List<StudyTaskEntity>>
    suspend fun updateStudyTaskCompletion(taskId: Int, isCompleted: Boolean)

    // Assessments & Assignments
    suspend fun saveAssignment(assignment: AssignmentEntity)
    fun getAssignmentsByFaculty(facultyEmail: String): Flow<List<AssignmentEntity>>
    fun getAssignmentsForStudent(course: String, semester: String): Flow<List<AssignmentEntity>>
    suspend fun getAssignmentById(id: Int): AssignmentEntity?
    suspend fun saveSubmission(submission: SubmissionEntity)
    fun getSubmissionsForAssignment(assignmentId: Int): Flow<List<SubmissionEntity>>
    fun getSubmissionForStudent(assignmentId: Int, studentEmail: String): Flow<SubmissionEntity?>
    suspend fun getStudentSubmissionOnce(assignmentId: Int, studentEmail: String): SubmissionEntity?

    // Notifications
    suspend fun insertNotification(notification: NotificationEntity)
    fun getNotificationsForUser(email: String): Flow<List<NotificationEntity>>
    fun getUnreadNotificationCount(email: String): Flow<Int>
    suspend fun markNotificationAsRead(id: Int)
    suspend fun markAllNotificationsAsRead(email: String)
    suspend fun deleteAllNotificationsForUser(email: String)

    // Admin & Audit
    fun getStudentCount(): Flow<Int>
    fun getFacultyCount(): Flow<Int>
    fun getAllStudents(): Flow<List<UserEntity>>
    fun getAllFaculty(): Flow<List<UserEntity>>
    suspend fun insertAuditLog(log: com.example.studyzen.data.local.entity.AuditLogEntity)
    fun getAllAuditLogs(): Flow<List<com.example.studyzen.data.local.entity.AuditLogEntity>>

    // Gamification & Badges
    suspend fun insertBadge(badge: com.example.studyzen.data.local.entity.BadgeEntity)
    fun getBadgesForUser(email: String): Flow<List<com.example.studyzen.data.local.entity.BadgeEntity>>
    suspend fun hasBadge(email: String, code: String): Boolean
    fun getCompletedTopicsCount(): Flow<Int>
    fun getTotalQuizResultsCount(): Flow<Int>
    fun getMeditationCount(email: String): Flow<Int>

    // Doubt Solver
    suspend fun insertDoubt(doubt: com.example.studyzen.data.local.entity.DoubtEntity): Long
    suspend fun insertDoubtFollowup(followup: com.example.studyzen.data.local.entity.DoubtFollowupEntity)
    fun getDoubtsForStudent(email: String): Flow<List<com.example.studyzen.data.local.entity.DoubtEntity>>
    suspend fun getDoubtById(id: Int): com.example.studyzen.data.local.entity.DoubtEntity?
    fun getFollowupsForDoubt(doubtId: Int): Flow<List<com.example.studyzen.data.local.entity.DoubtFollowupEntity>>
}
