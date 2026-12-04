package com.example.studyzen.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.studyzen.data.local.entity.SyllabusEntity
import com.example.studyzen.data.local.entity.SyllabusTopicEntity
import com.example.studyzen.data.local.entity.TopicExplanationEntity
import com.example.studyzen.data.local.entity.FlashcardEntity
import com.example.studyzen.data.local.entity.QuizResultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AITutorDao {
    // Syllabus
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyllabus(syllabus: SyllabusEntity): Long

    @Query("SELECT * FROM syllabuses WHERE studentEmail = :email ORDER BY uploadedAt DESC")
    fun getSyllabusesByStudent(email: String): Flow<List<SyllabusEntity>>

    // Topics
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(topics: List<SyllabusTopicEntity>)

    @Query("SELECT * FROM syllabus_topics WHERE syllabusId = :syllabusId ORDER BY unitNumber ASC, id ASC")
    fun getTopicsForSyllabus(syllabusId: Int): Flow<List<SyllabusTopicEntity>>
    
    @Update
    suspend fun updateTopic(topic: SyllabusTopicEntity)

    // Explanations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExplanation(explanation: TopicExplanationEntity)

    @Query("SELECT * FROM topic_explanations WHERE topicId = :topicId AND language = :language AND learningLevel = :level ORDER BY generatedAt DESC LIMIT 1")
    suspend fun getSavedExplanation(topicId: Int, language: String, level: String): TopicExplanationEntity?
    
    // Flashcards
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcards(flashcards: List<FlashcardEntity>)

    @Query("SELECT * FROM flashcards WHERE topicId = :topicId")
    fun getFlashcardsForTopic(topicId: Int): Flow<List<FlashcardEntity>>

    @Update
    suspend fun updateFlashcard(flashcard: FlashcardEntity)

    // Quiz Results
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizResult(result: QuizResultEntity)
    
    @Query("SELECT * FROM quiz_results WHERE syllabusId = :syllabusId ORDER BY timestamp DESC")
    fun getQuizResultsForSyllabus(syllabusId: Int): Flow<List<QuizResultEntity>>

    @Query("SELECT COUNT(*) FROM syllabus_topics WHERE isCompleted = 1")
    fun getCompletedTopicsCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM quiz_results")
    fun getTotalQuizResultsCount(): Flow<Int>
}
