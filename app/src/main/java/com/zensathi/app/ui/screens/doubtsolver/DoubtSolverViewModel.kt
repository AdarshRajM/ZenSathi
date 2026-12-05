package com.example.studyzen.ui.screens.doubtsolver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.DoubtEntity
import com.example.studyzen.data.local.entity.DoubtFollowupEntity
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.data.repository.ZenSathiRepository
import com.example.studyzen.util.AISecurityUtil
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class DoubtSolverUiState(
    val studentEmail: String = "",
    val questionText: String = "",
    val inputMode: String = "TEXT", // TEXT, IMAGE, PDF, VOICE, CODE
    val codeSnippet: String = "",
    val attachmentName: String? = null,
    val selectedLanguage: String = "English", // English, Hindi, Hinglish
    val selectedLevel: String = "Intermediate", // Beginner, Intermediate, Advanced
    val useSyllabusGrounding: Boolean = true,
    val solvedDoubts: List<DoubtEntity> = emptyList(),
    val selectedDoubt: DoubtEntity? = null,
    val followups: List<DoubtFollowupEntity> = emptyList(),
    val isSolving: Boolean = false,
    val newlySolvedDoubtId: Int? = null,
    val isVoiceRecording: Boolean = false
)

class DoubtSolverViewModel(
    private val repository: ZenSathiRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DoubtSolverUiState())
    val uiState: StateFlow<DoubtSolverUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.userEmail.collectLatest { email ->
                if (!email.isNullOrEmpty()) {
                    _uiState.value = _uiState.value.copy(studentEmail = email)
                    loadDoubts(email)
                }
            }
        }
    }

    private fun loadDoubts(email: String) {
        viewModelScope.launch {
            repository.getDoubtsForStudent(email).collectLatest { list ->
                _uiState.value = _uiState.value.copy(solvedDoubts = list)
            }
        }
    }

    fun setInputMode(mode: String) {
        _uiState.value = _uiState.value.copy(inputMode = mode)
    }

    fun setQuestionText(text: String) {
        _uiState.value = _uiState.value.copy(questionText = text)
    }

    fun setCodeSnippet(code: String) {
        _uiState.value = _uiState.value.copy(codeSnippet = code)
    }

    fun setLanguage(lang: String) {
        _uiState.value = _uiState.value.copy(selectedLanguage = lang)
    }

    fun setLevel(level: String) {
        _uiState.value = _uiState.value.copy(selectedLevel = level)
    }

    fun setSyllabusGrounding(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(useSyllabusGrounding = enabled)
    }

    fun simulateAttachment(fileName: String) {
        _uiState.value = _uiState.value.copy(attachmentName = fileName)
    }

    fun toggleVoiceRecording() {
        val current = _uiState.value.isVoiceRecording
        _uiState.value = _uiState.value.copy(isVoiceRecording = !current)
        if (!current) {
            viewModelScope.launch {
                delay(2000)
                _uiState.value = _uiState.value.copy(
                    isVoiceRecording = false,
                    questionText = "Can you explain the time complexity of QuickSort in worst case?"
                )
            }
        }
    }

    fun solveDoubt() {
        val state = _uiState.value
        val rawPrompt = if (state.inputMode == "CODE") state.codeSnippet else state.questionText
        if (rawPrompt.isBlank() && state.attachmentName == null) return

        _uiState.value = state.copy(isSolving = true)

        viewModelScope.launch {
            delay(1500) // Simulate AI processing & reasoning engine

            val sanitizedPrompt = AISecurityUtil.sanitizePrompt(rawPrompt)
            val langPrefix = when (state.selectedLanguage) {
                "Hindi" -> "[भाषा: हिंदी] "
                "Hinglish" -> "[Language: Hinglish] "
                else -> ""
            }

            val overview: String
            val stepByStep: String
            val similarQuestion: String

            if (state.inputMode == "CODE") {
                overview = "${langPrefix}Code Analysis & Debugging Solution (${state.selectedLevel} Level)"
                stepByStep = """
                    1. **Issue Identified**: IndexOutOfBoundsException in inner loop condition.
                    2. **Root Cause**: Loop termination bound was set to `i <= array.length` instead of `i < array.length`.
                    3. **Explanation**: Arrays in Java/Kotlin are zero-indexed. Accessing index `array.length` throws an exception.
                    4. **Corrected Logic**:
                       ```
                       for (i in 0 until array.size) {
                           // Safe element processing
                       }
                       ```
                    5. **Security Note**: Untrusted code is analyzed statically via AI and is never executed directly on device runtime.
                """.trimIndent()
                similarQuestion = "Fix a NullPointerException in a LinkedList traversal loop."
            } else if (state.inputMode == "IMAGE" || state.inputMode == "PDF") {
                overview = "${langPrefix}Scan Analysis: ${state.attachmentName ?: "Uploaded Diagram/Problem"}"
                stepByStep = """
                    1. **Extracted Content**: Mathematical Equation / Concept Diagram detected from input scan.
                    2. **Step 1 - Given Parameters**: Identified variables and initial conditions.
                    3. **Step 2 - Formula Selection**: Applied standard theorem from course unit.
                    4. **Step 3 - Step-by-Step Derivation**:
                       - Substitute values into primary equation.
                       - Simplify terms algebraically.
                    5. **Final Result**: Verified step-by-step reasoning completed.
                """.trimIndent()
                similarQuestion = "Solve a similar quadratic equation with different coefficients."
            } else {
                overview = "${langPrefix}Explanation for: ${sanitizedPrompt.take(60)}..."
                stepByStep = """
                    1. **Core Concept Overview**: Breaking down the key definitions for ${state.selectedLevel} level.
                    2. **Logical Steps**:
                       - Step A: Analyze primary variables and constraints.
                       - Step B: Apply foundational principles step by step.
                    3. **Concrete Example**: Illustrated with a practical computer science scenario.
                    4. **Conclusion & Key Takeaway**: Summary of the core concept.
                """.trimIndent()
                similarQuestion = "What is the space complexity comparison for this algorithm?"
            }

            val sourceRef = if (state.useSyllabusGrounding) "📌 Grounded in Syllabus: Unit 2 - Core Data Structures & Algorithms" else null

            val newDoubt = DoubtEntity(
                studentEmail = state.studentEmail,
                question = if (state.inputMode == "CODE") "Debug Code Snippet" else (sanitizedPrompt.ifBlank { "Scan Problem Question" }),
                inputMode = state.inputMode,
                attachmentUrl = state.attachmentName,
                codeSnippet = if (state.inputMode == "CODE") state.codeSnippet else null,
                language = state.selectedLanguage,
                level = state.selectedLevel,
                solutionOverview = overview,
                stepByStepExplanation = stepByStep,
                sourceReference = sourceRef,
                similarQuestion = similarQuestion
            )

            val id = repository.insertDoubt(newDoubt).toInt()
            _uiState.value = _uiState.value.copy(
                isSolving = false,
                newlySolvedDoubtId = id,
                questionText = "",
                codeSnippet = "",
                attachmentName = null
            )
        }
    }

    fun loadDoubtDetail(doubtId: Int) {
        viewModelScope.launch {
            val doubt = repository.getDoubtById(doubtId)
            _uiState.value = _uiState.value.copy(selectedDoubt = doubt)
            if (doubt != null) {
                repository.getFollowupsForDoubt(doubtId).collectLatest { list ->
                    _uiState.value = _uiState.value.copy(followups = list)
                }
            }
        }
    }

    fun sendFollowup(doubtId: Int, message: String) {
        if (message.isBlank()) return
        viewModelScope.launch {
            val studentMsg = DoubtFollowupEntity(doubtId = doubtId, sender = "STUDENT", message = message)
            repository.insertDoubtFollowup(studentMsg)

            delay(1000) // AI response

            val aiResponse = DoubtFollowupEntity(
                doubtId = doubtId,
                sender = "AI",
                message = "Great question! Building on the previous step: $message - here is the additional breakdown..."
            )
            repository.insertDoubtFollowup(aiResponse)
        }
    }

    fun resetNewlySolvedId() {
        _uiState.value = _uiState.value.copy(newlySolvedDoubtId = null)
    }
}
