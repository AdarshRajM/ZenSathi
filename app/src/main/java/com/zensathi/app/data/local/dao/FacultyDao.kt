package com.example.studyzen.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.studyzen.data.local.entity.MentorshipEntity
import com.example.studyzen.data.local.entity.MessageEntity
import com.example.studyzen.data.local.entity.SupportRequestEntity
import com.example.studyzen.data.model.SupportFacultyStatus
import kotlinx.coroutines.flow.Flow
import com.example.studyzen.data.model.SupportStatus


@Dao
interface FacultyDao {

    // Mentorship Management
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMentorship(mentorship: MentorshipEntity)

    @Query("SELECT * FROM mentorships WHERE studentEmail = :studentEmail")
    suspend fun getMentorshipForStudent(studentEmail: String): MentorshipEntity?

    @Query("SELECT * FROM mentorships WHERE facultyEmail = :facultyEmail")
    fun getMentorshipsForFaculty(facultyEmail: String): Flow<List<MentorshipEntity>>

    @Query("UPDATE mentorships SET consentGranted = :consent WHERE studentEmail = :studentEmail AND facultyEmail = :facultyEmail")
    suspend fun updateConsent(studentEmail: String, facultyEmail: String, consent: Boolean)

    // Support Requests
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupportRequest(request: SupportRequestEntity)

    @Query("SELECT * FROM support_requests WHERE facultyEmail = :facultyEmail AND facultyStatus != 'RESOLVED' ORDER BY requestedAt DESC")
    fun getActiveSupportRequests(facultyEmail: String): Flow<List<SupportRequestEntity>>

    @Query("UPDATE support_requests SET facultyStatus = :status, facultyNotes = :notes WHERE id = :requestId")
    suspend fun updateSupportRequestStatus(requestId: Int, status: SupportFacultyStatus, notes: String)

    // Chat / Messages
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Query("SELECT * FROM messages WHERE (senderEmail = :user1 AND receiverEmail = :user2) OR (senderEmail = :user2 AND receiverEmail = :user1) ORDER BY timestamp ASC")
    fun getChatHistory(user1: String, user2: String): Flow<List<MessageEntity>>

    @Query("UPDATE messages SET isRead = 1 WHERE receiverEmail = :receiverEmail AND senderEmail = :senderEmail")
    suspend fun markMessagesAsRead(receiverEmail: String, senderEmail: String)

    // Specific Aggregated Queries for Faculty (Privacy Preserving)
    @Query("""
        SELECT AVG(rating) FROM moods 
        WHERE userId = :studentEmail AND timestamp >= :since 
        AND (SELECT consentGranted FROM mentorships WHERE studentEmail = :studentEmail AND facultyEmail = :facultyEmail) = 1
    """)
    suspend fun getStudentAverageMood(studentEmail: String, facultyEmail: String, since: Long): Float?

    @Query("""
        SELECT AVG(stressPercentage) FROM stress_records 
        WHERE userId = :studentEmail AND timestamp >= :since 
        AND (SELECT consentGranted FROM mentorships WHERE studentEmail = :studentEmail AND facultyEmail = :facultyEmail) = 1
    """)
    suspend fun getStudentAverageStress(studentEmail: String, facultyEmail: String, since: Long): Float?
}
