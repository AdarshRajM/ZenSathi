package com.example.studyzen.data.model

enum class FlashcardStatus {
    NEW,
    KNOW,
    NEED_REVISION,
    REVIEW_AGAIN
}

data class MCQ(
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String,
    val difficulty: String,
    val relatedTopic: String
)

data class SyllabusUnitData(
    val unitNumber: Int,
    val unitName: String,
    val summary: String,
    val keyTopics: List<String>,
    val detailedExplanation: String,
    val examPoints: String,
    val predictedQuestions: List<String> = emptyList() // e.g., "10-Mark: Explain Architecture Flow", "2-Mark: Define Term X"
)

data class SyllabusAnalysisData(
    val subjectName: String,
    val course: String = "B.Tech",
    val semester: String = "Semester 5",
    val totalUnits: Int,
    val units: List<SyllabusUnitData>,
    val mcqs: List<MCQ>,
    val flashcards: List<Pair<String, String>>, // Front text, Back text
    val highYieldExamTopics: List<String> = emptyList(),
    val studyRoadmapDays: List<Pair<String, String>> = emptyList(), // Day 1 -> Topic X, etc.
    val podcastScript: String = "",
    val isImportedToDb: Boolean = false,
    val isPlanCreated: Boolean = false
)
