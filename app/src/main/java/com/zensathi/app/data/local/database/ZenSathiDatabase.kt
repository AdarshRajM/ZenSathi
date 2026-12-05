package com.example.studyzen.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.studyzen.data.local.dao.ExamDao
import com.example.studyzen.data.local.dao.FacultyDao
import com.example.studyzen.data.local.dao.AITutorDao
import com.example.studyzen.data.local.dao.AssessmentDao
import com.example.studyzen.data.local.dao.JournalDao
import com.example.studyzen.data.local.dao.MeditationHistoryDao
import com.example.studyzen.data.local.dao.NotificationDao
import com.example.studyzen.data.local.dao.StudyPlannerDao
import com.example.studyzen.data.local.dao.MoodDao
import com.example.studyzen.data.local.dao.SleepDao
import com.example.studyzen.data.local.dao.StressDao
import com.example.studyzen.data.local.dao.StudyMaterialDao
import com.example.studyzen.data.local.dao.StudySessionDao
import com.example.studyzen.data.local.dao.UserDao
import com.example.studyzen.data.local.dao.UserSettingsDao
import com.example.studyzen.data.local.entity.ExamEntity
import com.example.studyzen.data.local.entity.JournalEntity
import com.example.studyzen.data.local.entity.MeditationHistoryEntity
import com.example.studyzen.data.local.entity.MoodEntity
import com.example.studyzen.data.local.entity.SleepEntity
import com.example.studyzen.data.local.entity.MentorshipEntity
import com.example.studyzen.data.local.entity.MessageEntity
import com.example.studyzen.data.local.entity.SupportRequestEntity
import com.example.studyzen.data.local.entity.StressEntity
import com.example.studyzen.data.local.entity.StudyMaterialEntity
import com.example.studyzen.data.local.entity.StudentProfileEntity
import com.example.studyzen.data.local.entity.SyllabusEntity
import com.example.studyzen.data.local.entity.SyllabusTopicEntity
import com.example.studyzen.data.local.entity.TopicExplanationEntity
import com.example.studyzen.data.local.entity.StudySessionEntity
import com.example.studyzen.data.local.entity.UserEntity
import com.example.studyzen.data.local.entity.UserSettingsEntity
import com.example.studyzen.data.local.entity.FlashcardEntity
import com.example.studyzen.data.local.entity.NotificationEntity
import com.example.studyzen.data.local.entity.QuizResultEntity
import com.example.studyzen.data.local.entity.StudyPlanEntity
import com.example.studyzen.data.local.entity.StudyTaskEntity
import com.example.studyzen.data.local.entity.AssignmentEntity
import com.example.studyzen.data.local.entity.SubmissionEntity
import com.example.studyzen.data.model.UserRole
import com.example.studyzen.data.local.entity.FacultyProfileEntity
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        MoodEntity::class,
        StressEntity::class,
        SleepEntity::class,
        ExamEntity::class,
        StudySessionEntity::class,
        MeditationHistoryEntity::class,
        JournalEntity::class,
        UserSettingsEntity::class,
        UserEntity::class,
        StudentProfileEntity::class,
        FacultyProfileEntity::class,
        MentorshipEntity::class,
        SupportRequestEntity::class,
        MessageEntity::class,
        StudyMaterialEntity::class,
        SyllabusEntity::class,
        SyllabusTopicEntity::class,
        TopicExplanationEntity::class,
        FlashcardEntity::class,
        QuizResultEntity::class,
        StudyPlanEntity::class,
        StudyTaskEntity::class,
        AssignmentEntity::class,
        SubmissionEntity::class,
        NotificationEntity::class,
        com.example.studyzen.data.local.entity.AuditLogEntity::class,
        com.example.studyzen.data.local.entity.BadgeEntity::class,
        com.example.studyzen.data.local.entity.DoubtEntity::class,
        com.example.studyzen.data.local.entity.DoubtFollowupEntity::class
    ],
    version = 14,
    exportSchema = false
)
abstract class ZenSathiDatabase : RoomDatabase() {

    abstract fun moodDao(): MoodDao
    abstract fun stressDao(): StressDao
    abstract fun sleepDao(): SleepDao
    abstract fun examDao(): ExamDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun meditationHistoryDao(): MeditationHistoryDao
    abstract fun journalDao(): JournalDao
    abstract fun userSettingsDao(): UserSettingsDao
    abstract fun userDao(): UserDao
    abstract fun facultyDao(): FacultyDao
    abstract fun studyMaterialDao(): StudyMaterialDao
    abstract fun aiTutorDao(): AITutorDao
    abstract fun studyPlannerDao(): StudyPlannerDao
    abstract fun assessmentDao(): AssessmentDao
    abstract fun notificationDao(): NotificationDao
    abstract fun auditLogDao(): com.example.studyzen.data.local.dao.AuditLogDao
    abstract fun badgeDao(): com.example.studyzen.data.local.dao.BadgeDao
    abstract fun doubtDao(): com.example.studyzen.data.local.dao.DoubtDao

    companion object {
        @Volatile
        private var INSTANCE: ZenSathiDatabase? = null

        fun getInstance(context: Context): ZenSathiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ZenSathiDatabase::class.java,
                    "ZenSathi_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Pre-populate admin user on database creation
                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    database.userDao().insertUser(
                                        UserEntity(
                                            email = "admin@zensathi.app",
                                            passwordHash = "admin123", // Basic mock hash for demonstration
                                            name = "System Admin",
                                            role = UserRole.ADMIN,
                                            approvalStatus = com.example.studyzen.data.model.ApprovalStatus.N_A
                                        )
                                    )
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
