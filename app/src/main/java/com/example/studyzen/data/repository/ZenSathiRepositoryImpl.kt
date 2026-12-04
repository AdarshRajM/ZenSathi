package com.example.studyzen.data.repository

import com.example.studyzen.data.local.database.ZenSathiDatabase
import com.example.studyzen.data.local.entity.ExamEntity
import com.example.studyzen.data.local.entity.FlashcardEntity
import com.example.studyzen.data.local.entity.AssignmentEntity
import com.example.studyzen.data.local.entity.NotificationEntity
import com.example.studyzen.data.local.entity.SubmissionEntity
import com.example.studyzen.data.local.entity.JournalEntity
import com.example.studyzen.data.local.entity.StudyPlanEntity
import com.example.studyzen.data.local.entity.StudyTaskEntity
import com.example.studyzen.data.local.entity.MeditationHistoryEntity
import com.example.studyzen.data.local.entity.MoodEntity
import com.example.studyzen.data.local.entity.QuizResultEntity
import com.example.studyzen.data.local.entity.SleepEntity
import com.example.studyzen.data.local.entity.StressEntity
import com.example.studyzen.data.local.entity.StudySessionEntity
import com.example.studyzen.data.local.entity.UserSettingsEntity
import com.example.studyzen.data.local.entity.MentorshipEntity
import com.example.studyzen.data.local.entity.MessageEntity
import com.example.studyzen.data.local.entity.StudyMaterialEntity
import com.example.studyzen.data.local.entity.SupportRequestEntity
import com.example.studyzen.data.local.entity.SyllabusEntity
import com.example.studyzen.data.local.entity.SyllabusTopicEntity
import com.example.studyzen.data.local.entity.TopicExplanationEntity
import com.example.studyzen.data.local.entity.UserEntity
import com.example.studyzen.data.model.ApprovalStatus
import com.example.studyzen.data.model.SupportFacultyStatus
import com.example.studyzen.data.model.SupportStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ZenSathiRepositoryImpl(
    private val database: ZenSathiDatabase
) : ZenSathiRepository {

    // Mood
    override suspend fun insertMood(mood: MoodEntity): Long = withContext(Dispatchers.IO) {
        database.moodDao().insert(mood)
    }

    override suspend fun updateMood(mood: MoodEntity) = withContext(Dispatchers.IO) {
        database.moodDao().update(mood)
    }

    override suspend fun deleteMood(mood: MoodEntity) = withContext(Dispatchers.IO) {
        database.moodDao().delete(mood)
    }

    override fun getMoodsByUser(userId: String): Flow<List<MoodEntity>> {
        return database.moodDao().getAllByUser(userId)
    }

    override fun getMoodsByDate(userId: String, dateString: String): Flow<List<MoodEntity>> {
        return database.moodDao().getByDate(userId, dateString)
    }

    override fun getWeeklyMoods(userId: String, startTime: Long): Flow<List<MoodEntity>> {
        return database.moodDao().getWeeklyByUser(userId, startTime)
    }

    // Stress
    override suspend fun insertStress(stress: StressEntity): Long = withContext(Dispatchers.IO) {
        database.stressDao().insert(stress)
    }

    override fun getStressRecordsByUser(userId: String): Flow<List<StressEntity>> {
        return database.stressDao().getAllByUser(userId)
    }

    override fun getWeeklyStressRecords(userId: String, startTime: Long): Flow<List<StressEntity>> {
        return database.stressDao().getWeeklyByUser(userId, startTime)
    }

    // Sleep
    override suspend fun insertSleep(sleep: SleepEntity): Long = withContext(Dispatchers.IO) {
        database.sleepDao().insert(sleep)
    }

    override fun getSleepRecordsByUser(userId: String): Flow<List<SleepEntity>> {
        return database.sleepDao().getAllByUser(userId)
    }

    // Exam
    override suspend fun insertExam(exam: ExamEntity): Long = withContext(Dispatchers.IO) {
        database.examDao().insert(exam)
    }

    override suspend fun updateExam(exam: ExamEntity) = withContext(Dispatchers.IO) {
        database.examDao().update(exam)
    }

    override suspend fun deleteExam(exam: ExamEntity) = withContext(Dispatchers.IO) {
        database.examDao().delete(exam)
    }

    override suspend fun deleteExamById(id: Long) = withContext(Dispatchers.IO) {
        database.examDao().deleteById(id)
    }

    override fun getExamsByUser(userId: String): Flow<List<ExamEntity>> {
        return database.examDao().getAllByUser(userId)
    }

    override fun getUpcomingExamsByUser(userId: String): Flow<List<ExamEntity>> {
        return database.examDao().getUpcomingByUser(userId)
    }

    // Study Session
    override suspend fun insertStudySession(session: StudySessionEntity): Long = withContext(Dispatchers.IO) {
        database.studySessionDao().insert(session)
    }

    override fun getStudySessionsByUser(userId: String): Flow<List<StudySessionEntity>> {
        return database.studySessionDao().getAllByUser(userId)
    }

    override fun getWeeklyStudySessions(userId: String, startTime: Long): Flow<List<StudySessionEntity>> {
        return database.studySessionDao().getWeeklyByUser(userId, startTime)
    }

    // Meditation History
    override suspend fun insertMeditationHistory(meditation: MeditationHistoryEntity): Long = withContext(Dispatchers.IO) {
        database.meditationHistoryDao().insert(meditation)
    }

    override fun getMeditationHistoryByUser(userId: String): Flow<List<MeditationHistoryEntity>> {
        return database.meditationHistoryDao().getAllByUser(userId)
    }

    // Journal
    override suspend fun insertJournal(journal: JournalEntity): Long = withContext(Dispatchers.IO) {
        database.journalDao().insert(journal)
    }

    override suspend fun updateJournal(journal: JournalEntity) = withContext(Dispatchers.IO) {
        database.journalDao().update(journal)
    }

    override suspend fun deleteJournal(journal: JournalEntity) = withContext(Dispatchers.IO) {
        database.journalDao().delete(journal)
    }

    override fun getJournalsByUser(userId: String): Flow<List<JournalEntity>> {
        return database.journalDao().getAllByUser(userId)
    }

    // User Settings
    override suspend fun saveUserSettings(settings: UserSettingsEntity) = withContext(Dispatchers.IO) {
        database.userSettingsDao().insertOrUpdate(settings)
    }

    override fun getUserSettings(userId: String): Flow<UserSettingsEntity?> {
        return database.userSettingsDao().getSettingsFlow(userId)
    }

    // Mentorship & Faculty Support
    override suspend fun assignMentor(mentorship: MentorshipEntity) = withContext(Dispatchers.IO) {
        database.facultyDao().insertMentorship(mentorship)
    }

    override suspend fun getMentorshipForStudent(studentEmail: String): MentorshipEntity? = withContext(Dispatchers.IO) {
        database.facultyDao().getMentorshipForStudent(studentEmail)
    }

    override fun getMentorshipsForFaculty(facultyEmail: String): Flow<List<MentorshipEntity>> {
        return database.facultyDao().getMentorshipsForFaculty(facultyEmail)
    }

    override suspend fun updateConsent(studentEmail: String, facultyEmail: String, consent: Boolean) = withContext(Dispatchers.IO) {
        database.facultyDao().updateConsent(studentEmail, facultyEmail, consent)
    }

    override suspend fun submitSupportRequest(request: SupportRequestEntity) = withContext(Dispatchers.IO) {
        database.facultyDao().insertSupportRequest(request)
    }

    override fun getActiveSupportRequests(facultyEmail: String): Flow<List<SupportRequestEntity>> {
        return database.facultyDao().getActiveSupportRequests(facultyEmail)
    }

    override suspend fun updateSupportRequestStatus(requestId: Int, status: SupportFacultyStatus, notes: String) = withContext(Dispatchers.IO) {
        database.facultyDao().updateSupportRequestStatus(requestId, status, notes)
    }

    // Chat / Messages
    override suspend fun sendMessage(message: MessageEntity) = withContext(Dispatchers.IO) {
        database.facultyDao().insertMessage(message)
    }

    override fun getChatHistory(user1: String, user2: String): Flow<List<MessageEntity>> {
        return database.facultyDao().getChatHistory(user1, user2)
    }

    override suspend fun markMessagesAsRead(receiverEmail: String, senderEmail: String) = withContext(Dispatchers.IO) {
        database.facultyDao().markMessagesAsRead(receiverEmail, senderEmail)
    }
    
    // Admin Operations
    override fun getPendingFaculty(): Flow<List<UserEntity>> {
        return database.userDao().getPendingFaculty()
    }

    override suspend fun updateFacultyApprovalStatus(email: String, status: ApprovalStatus) = withContext(Dispatchers.IO) {
        database.userDao().updateApprovalStatus(email, status)
    }

    // Wellness Analytics
    override suspend fun getStudentAverageMood(studentEmail: String, facultyEmail: String, since: Long): Float? = withContext(Dispatchers.IO) {
        database.facultyDao().getStudentAverageMood(studentEmail, facultyEmail, since)
    }

    override suspend fun getStudentAverageStress(studentEmail: String, facultyEmail: String, since: Long): Float? = withContext(Dispatchers.IO) {
        database.facultyDao().getStudentAverageStress(studentEmail, facultyEmail, since)
    }

    // Study Materials
    override suspend fun insertStudyMaterial(material: StudyMaterialEntity) = withContext(Dispatchers.IO) {
        database.studyMaterialDao().insertMaterial(material)
    }

    override suspend fun updateStudyMaterial(material: StudyMaterialEntity) = withContext(Dispatchers.IO) {
        database.studyMaterialDao().updateMaterial(material)
    }

    override suspend fun deleteStudyMaterialById(id: Int) = withContext(Dispatchers.IO) {
        database.studyMaterialDao().deleteMaterialById(id)
    }

    override fun getStudyMaterialsByFaculty(facultyEmail: String): Flow<List<StudyMaterialEntity>> {
        return database.studyMaterialDao().getMaterialsByFaculty(facultyEmail)
    }

    override suspend fun updatePublishStatus(id: Int, isPublished: Boolean) = withContext(Dispatchers.IO) {
        database.studyMaterialDao().updatePublishStatus(id, isPublished)
    }

    override suspend fun incrementDownloadCount(id: Int) = withContext(Dispatchers.IO) {
        database.studyMaterialDao().incrementDownloadCount(id)
    }

    override fun getPublishedMaterialsForStudent(course: String, semester: String): Flow<List<StudyMaterialEntity>> {
        return database.studyMaterialDao().getPublishedMaterialsForStudent(course, semester)
    }

    override fun searchPublishedMaterials(query: String): Flow<List<StudyMaterialEntity>> {
        return database.studyMaterialDao().searchPublishedMaterials(query)
    }

    // AI Tutor & Syllabus
    override suspend fun uploadSyllabus(syllabus: SyllabusEntity, topics: List<SyllabusTopicEntity>) = withContext(Dispatchers.IO) {
        val existingUser = database.userDao().getUserByEmail(syllabus.studentEmail)
        if (existingUser == null) {
            database.userDao().insertUser(
                UserEntity(
                    email = syllabus.studentEmail,
                    passwordHash = "oauth_placeholder",
                    name = "Student",
                    role = com.example.studyzen.data.model.UserRole.STUDENT,
                    approvalStatus = ApprovalStatus.APPROVED
                )
            )
        }
        val syllabusId = database.aiTutorDao().insertSyllabus(syllabus)
        val topicsWithId = topics.map { it.copy(syllabusId = syllabusId.toInt()) }
        database.aiTutorDao().insertTopics(topicsWithId)
    }

    override fun getSyllabusesByStudent(email: String): Flow<List<SyllabusEntity>> {
        return database.aiTutorDao().getSyllabusesByStudent(email)
    }

    override fun getTopicsForSyllabus(syllabusId: Int): Flow<List<SyllabusTopicEntity>> {
        return database.aiTutorDao().getTopicsForSyllabus(syllabusId)
    }

    override suspend fun updateTopicStatus(topic: SyllabusTopicEntity) = withContext(Dispatchers.IO) {
        database.aiTutorDao().updateTopic(topic)
    }

    override suspend fun getSavedExplanation(topicId: Int, language: String, level: String): TopicExplanationEntity? = withContext(Dispatchers.IO) {
        database.aiTutorDao().getSavedExplanation(topicId, language, level)
    }

    override suspend fun saveExplanation(explanation: TopicExplanationEntity) = withContext(Dispatchers.IO) {
        database.aiTutorDao().insertExplanation(explanation)
    }

    // Flashcards & Quizzes
    override suspend fun saveFlashcards(flashcards: List<FlashcardEntity>) = withContext(Dispatchers.IO) {
        database.aiTutorDao().insertFlashcards(flashcards)
    }

    override fun getFlashcards(topicId: Int): Flow<List<FlashcardEntity>> {
        return database.aiTutorDao().getFlashcardsForTopic(topicId)
    }

    override suspend fun updateFlashcard(flashcard: FlashcardEntity) = withContext(Dispatchers.IO) {
        database.aiTutorDao().updateFlashcard(flashcard)
    }

    override suspend fun saveQuizResult(result: QuizResultEntity) = withContext(Dispatchers.IO) {
        database.aiTutorDao().insertQuizResult(result)
    }

    override fun getQuizResults(syllabusId: Int): Flow<List<QuizResultEntity>> {
        return database.aiTutorDao().getQuizResultsForSyllabus(syllabusId)
    }

    // Study Planner
    override suspend fun saveStudyPlan(plan: StudyPlanEntity): Long = withContext(Dispatchers.IO) {
        database.studyPlannerDao().insertStudyPlan(plan)
    }

    override fun getActiveStudyPlan(email: String): Flow<StudyPlanEntity?> {
        return database.studyPlannerDao().getActiveStudyPlan(email)
    }

    override suspend fun deactivateAllStudyPlans(email: String) = withContext(Dispatchers.IO) {
        database.studyPlannerDao().deactivateAllPlans(email)
    }

    override suspend fun saveStudyTasks(tasks: List<StudyTaskEntity>) = withContext(Dispatchers.IO) {
        database.studyPlannerDao().insertStudyTasks(tasks)
    }

    override suspend fun updateStudyTask(task: StudyTaskEntity) = withContext(Dispatchers.IO) {
        database.studyPlannerDao().updateTask(task)
    }

    override suspend fun insertSingleStudyTask(task: StudyTaskEntity): Long = withContext(Dispatchers.IO) {
        database.studyPlannerDao().insertTask(task)
    }

    override suspend fun deleteStudyTask(task: StudyTaskEntity) = withContext(Dispatchers.IO) {
        database.studyPlannerDao().deleteTask(task)
    }

    override fun getStudyTasksForDate(planId: Int, date: Long): Flow<List<StudyTaskEntity>> {
        return database.studyPlannerDao().getTasksForDate(planId, date)
    }

    override fun getAllTasksForPlan(planId: Int): Flow<List<StudyTaskEntity>> {
        return database.studyPlannerDao().getAllTasksForPlan(planId)
    }

    override suspend fun updateStudyTaskCompletion(taskId: Int, isCompleted: Boolean) = withContext(Dispatchers.IO) {
        database.studyPlannerDao().updateTaskCompletion(taskId, isCompleted)
    }

    // Assessments & Assignments
    override suspend fun saveAssignment(assignment: AssignmentEntity) = withContext(Dispatchers.IO) {
        database.assessmentDao().insertAssignment(assignment)
    }

    override fun getAssignmentsByFaculty(facultyEmail: String): Flow<List<AssignmentEntity>> {
        return database.assessmentDao().getAssignmentsByFaculty(facultyEmail)
    }

    override fun getAssignmentsForStudent(course: String, semester: String): Flow<List<AssignmentEntity>> {
        return database.assessmentDao().getAssignmentsForStudent(course, semester)
    }

    override suspend fun getAssignmentById(id: Int): AssignmentEntity? = withContext(Dispatchers.IO) {
        database.assessmentDao().getAssignmentById(id)
    }

    override suspend fun saveSubmission(submission: SubmissionEntity) = withContext(Dispatchers.IO) {
        database.assessmentDao().insertSubmission(submission)
    }

    override fun getSubmissionsForAssignment(assignmentId: Int): Flow<List<SubmissionEntity>> {
        return database.assessmentDao().getSubmissionsForAssignment(assignmentId)
    }

    override fun getSubmissionForStudent(assignmentId: Int, studentEmail: String): Flow<SubmissionEntity?> {
        return database.assessmentDao().getSubmissionFlow(assignmentId, studentEmail)
    }

    override suspend fun getStudentSubmissionOnce(assignmentId: Int, studentEmail: String): SubmissionEntity? = withContext(Dispatchers.IO) {
        database.assessmentDao().getSubmission(assignmentId, studentEmail)
    }

    // Notifications
    override suspend fun insertNotification(notification: NotificationEntity) = withContext(Dispatchers.IO) {
        database.notificationDao().insertNotification(notification)
    }

    override fun getNotificationsForUser(email: String): Flow<List<NotificationEntity>> {
        return database.notificationDao().getNotificationsForUser(email)
    }

    override fun getUnreadNotificationCount(email: String): Flow<Int> {
        return database.notificationDao().getUnreadCount(email)
    }

    override suspend fun markNotificationAsRead(id: Int) = withContext(Dispatchers.IO) {
        database.notificationDao().markAsRead(id)
    }

    override suspend fun markAllNotificationsAsRead(email: String) = withContext(Dispatchers.IO) {
        database.notificationDao().markAllAsRead(email)
    }

    override suspend fun deleteAllNotificationsForUser(email: String) = withContext(Dispatchers.IO) {
        database.notificationDao().deleteAllForUser(email)
    }

    // Admin & Audit
    override fun getStudentCount(): Flow<Int> = database.userDao().getStudentCount()
    override fun getFacultyCount(): Flow<Int> = database.userDao().getFacultyCount()
    override fun getAllStudents(): Flow<List<UserEntity>> = database.userDao().getAllStudents()
    override fun getAllFaculty(): Flow<List<UserEntity>> = database.userDao().getAllFaculty()
    override suspend fun insertAuditLog(log: com.example.studyzen.data.local.entity.AuditLogEntity) = withContext(Dispatchers.IO) {
        database.auditLogDao().insertLog(log)
    }
    override fun getAllAuditLogs(): Flow<List<com.example.studyzen.data.local.entity.AuditLogEntity>> = database.auditLogDao().getAllLogs()

    // Gamification & Badges
    override suspend fun insertBadge(badge: com.example.studyzen.data.local.entity.BadgeEntity) = withContext(Dispatchers.IO) {
        database.badgeDao().insertBadge(badge)
        Unit
    }
    override fun getBadgesForUser(email: String): Flow<List<com.example.studyzen.data.local.entity.BadgeEntity>> = database.badgeDao().getBadgesForUser(email)
    override suspend fun hasBadge(email: String, code: String): Boolean = withContext(Dispatchers.IO) {
        database.badgeDao().hasBadge(email, code)
    }
    override fun getCompletedTopicsCount(): Flow<Int> = database.aiTutorDao().getCompletedTopicsCount()
    override fun getTotalQuizResultsCount(): Flow<Int> = database.aiTutorDao().getTotalQuizResultsCount()
    override fun getMeditationCount(email: String): Flow<Int> = database.meditationHistoryDao().getSessionCountByUser(email)

    // Doubt Solver
    override suspend fun insertDoubt(doubt: com.example.studyzen.data.local.entity.DoubtEntity): Long = withContext(Dispatchers.IO) {
        database.doubtDao().insertDoubt(doubt)
    }
    override suspend fun insertDoubtFollowup(followup: com.example.studyzen.data.local.entity.DoubtFollowupEntity) = withContext(Dispatchers.IO) {
        database.doubtDao().insertFollowup(followup)
    }
    override fun getDoubtsForStudent(email: String): Flow<List<com.example.studyzen.data.local.entity.DoubtEntity>> = database.doubtDao().getDoubtsForStudent(email)
    override suspend fun getDoubtById(id: Int): com.example.studyzen.data.local.entity.DoubtEntity? = withContext(Dispatchers.IO) {
        database.doubtDao().getDoubtById(id)
    }
    override fun getFollowupsForDoubt(doubtId: Int): Flow<List<com.example.studyzen.data.local.entity.DoubtFollowupEntity>> = database.doubtDao().getFollowupsForDoubt(doubtId)
}
