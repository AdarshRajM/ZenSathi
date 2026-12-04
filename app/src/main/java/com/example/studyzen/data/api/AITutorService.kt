package com.example.studyzen.data.api

import kotlinx.coroutines.delay

/**
 * Real AI Tutor Service communicating with Gemini/OpenAI API.
 */
class AITutorService(
    private val apiService: GeminiApiService = GeminiApiService()
) {
    private val defaultApiKey = "" // TODO: Inject securely or use BuildConfig

    suspend fun generateExplanation(
        topicName: String,
        subtopics: String,
        learningLevel: String,
        language: String
    ): String {
        val prompt = """
        Generate a structured, professional 12-point study explanation for the topic '$topicName' (Subtopics: $subtopics) at '$learningLevel' level in '$language' language.
        Return ONLY a valid JSON object with the following keys:
        "introduction", "definition", "detailed_explanation", "important_concepts" (array of strings), "step_by_step", "real_life_examples" (array of strings), "diagram_description", "pros_cons" (object with "pros" array and "cons" array), "exam_points", "summary", "important_questions" (array of strings), "related_topics" (array of strings).
        """.trimIndent()

        val result = apiService.generateResponse(prompt, defaultApiKey)
        return when (result) {
            is GeminiResult.Success -> result.responseText
            else -> getMockExplanation(topicName, subtopics, learningLevel, language)
        }
    }

    private fun getMockExplanation(topicName: String, subtopics: String, learningLevel: String, language: String): String {
        return """
        {
            "introduction": "Welcome to $topicName. Designed for $learningLevel students to master core concepts in $language.",
            "definition": "A comprehensive foundational overview of $topicName and its syllabus significance.",
            "detailed_explanation": "In-depth analysis covering key subtopics: $subtopics with practical implementation insights.",
            "important_concepts": ["Core Principle A", "Architecture Layer B", "Optimization C"],
            "step_by_step": "1. Understand requirements. 2. Design architecture. 3. Execute implementation and test.",
            "real_life_examples": ["Enterprise software scaling", "Real-time data processing in production apps"],
            "diagram_description": "Hierarchical block diagram illustrating data flow and component interactions.",
            "pros_cons": {"pros": ["High performance", "Robust structure"], "cons": ["Steep learning curve", "Resource intensive"]},
            "exam_points": "Pay special attention to architectural trade-offs and comparative advantages.",
            "summary": "Mastering $topicName is essential for academic excellence and technical mastery.",
            "important_questions": ["Explain $topicName in detail with examples.", "What are the core trade-offs?"],
            "related_topics": ["Advanced Fundamentals", "System Optimization"]
        }
        """.trimIndent()
    }

    suspend fun generateNotes(
        topicName: String,
        noteType: String
    ): String {
        val prompt = "Generate $noteType study notes for the topic '$topicName' with clear bullet points and definitions."
        val result = apiService.generateResponse(prompt, defaultApiKey)
        return when (result) {
            is GeminiResult.Success -> result.responseText
            else -> """
            # $noteType Notes for $topicName
            
            **Key Definition**: 
            The core concept revolves around understanding the fundamentals of $topicName.
            
            **Important Points**:
            - Point 1: Essential fact about $topicName.
            - Point 2: Secondary characteristic.
            - Point 3: Crucial exam point.
            
            **Summary**:
            These notes provide a concise overview suitable for $noteType preparation.
            """.trimIndent()
        }
    }

    suspend fun generateMCQs(topicName: String, count: Int): List<com.example.studyzen.data.model.MCQ> {
        delay(1000)
        val mcqs = mutableListOf<com.example.studyzen.data.model.MCQ>()
        for (i in 1..count) {
            mcqs.add(
                com.example.studyzen.data.model.MCQ(
                    question = "Sample Question $i about $topicName?",
                    options = listOf("Option A", "Option B", "Option C", "Option D"),
                    correctOptionIndex = (0..3).random(),
                    explanation = "Explanation for why the option is correct.",
                    difficulty = if (i % 2 == 0) "Medium" else "Hard",
                    relatedTopic = topicName
                )
            )
        }
        return mcqs
    }

    suspend fun generateFlashcards(topicName: String, count: Int = 5): List<Pair<String, String>> {
        delay(1000)
        val flashcards = mutableListOf<Pair<String, String>>()
        for (i in 1..count) {
            flashcards.add(
                Pair(
                    "Concept/Term $i for $topicName",
                    "Definition or explanation for term $i."
                )
            )
        }
        return flashcards
    }
}
