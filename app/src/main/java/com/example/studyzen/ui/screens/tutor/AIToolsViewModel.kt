package com.example.studyzen.ui.screens.tutor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.api.AITutorService
import com.example.studyzen.data.local.entity.FlashcardEntity
import com.example.studyzen.data.local.entity.QuizResultEntity
import com.example.studyzen.data.model.FlashcardStatus
import com.example.studyzen.data.model.MCQ
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class AIToolsUiState(
    val topicName: String = "",
    val generatedNotes: String? = null,
    val mcqs: List<MCQ> = emptyList(),
    val currentMcqIndex: Int = 0,
    val score: Int = 0,
    val isQuizFinished: Boolean = false,
    val flashcards: List<FlashcardEntity> = emptyList(),
    val currentFlashcardIndex: Int = 0,
    val isGenerating: Boolean = false,
    val errorMessage: String? = null
)

class AIToolsViewModel(
    private val repository: ZenSathiRepository,
    private val topicId: Int,
    private val syllabusId: Int,
    private val topicName: String,
    private val tutorService: AITutorService = AITutorService()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AIToolsUiState(topicName = topicName))
    val uiState: StateFlow<AIToolsUiState> = _uiState.asStateFlow()

    init {
        loadFlashcards()
    }

    private fun loadFlashcards() {
        viewModelScope.launch {
            repository.getFlashcards(topicId).collectLatest { list ->
                if (list.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(flashcards = list)
                }
            }
        }
    }

    fun generateNotes(noteType: String) {
        _uiState.value = _uiState.value.copy(isGenerating = true, generatedNotes = null, errorMessage = null)
        viewModelScope.launch {
            try {
                val notes = tutorService.generateNotes(topicName, noteType)
                _uiState.value = _uiState.value.copy(isGenerating = false, generatedNotes = notes)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isGenerating = false, errorMessage = "Failed to generate notes")
            }
        }
    }

    fun startQuiz(count: Int) {
        _uiState.value = _uiState.value.copy(isGenerating = true, isQuizFinished = false, score = 0, currentMcqIndex = 0, mcqs = emptyList(), errorMessage = null)
        viewModelScope.launch {
            try {
                val generatedMcqs = tutorService.generateMCQs(topicName, count)
                _uiState.value = _uiState.value.copy(isGenerating = false, mcqs = generatedMcqs)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isGenerating = false, errorMessage = "Failed to generate quiz")
            }
        }
    }

    fun answerQuiz(isCorrect: Boolean) {
        val state = _uiState.value
        val newScore = if (isCorrect) state.score + 1 else state.score
        val nextIndex = state.currentMcqIndex + 1

        if (nextIndex < state.mcqs.size) {
            _uiState.value = state.copy(score = newScore, currentMcqIndex = nextIndex)
        } else {
            _uiState.value = state.copy(score = newScore, isQuizFinished = true)
            // Save Quiz Result
            viewModelScope.launch {
                repository.saveQuizResult(
                    QuizResultEntity(
                        topicId = topicId,
                        syllabusId = syllabusId,
                        score = newScore,
                        totalQuestions = state.mcqs.size
                    )
                )
            }
        }
    }

    fun generateFlashcards() {
        _uiState.value = _uiState.value.copy(isGenerating = true, errorMessage = null)
        viewModelScope.launch {
            try {
                val mockFlashcards = tutorService.generateFlashcards(topicName, 5)
                val entities = mockFlashcards.map {
                    FlashcardEntity(
                        topicId = topicId,
                        frontText = it.first,
                        backText = it.second,
                        status = FlashcardStatus.NEW
                    )
                }
                repository.saveFlashcards(entities)
                _uiState.value = _uiState.value.copy(isGenerating = false) // Flow will update UI automatically
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isGenerating = false, errorMessage = "Failed to generate flashcards")
            }
        }
    }

    fun updateFlashcardStatus(flashcard: FlashcardEntity, status: FlashcardStatus) {
        viewModelScope.launch {
            repository.updateFlashcard(flashcard.copy(status = status))
            val state = _uiState.value
            val nextIndex = state.currentFlashcardIndex + 1
            if (nextIndex < state.flashcards.size) {
                _uiState.value = state.copy(currentFlashcardIndex = nextIndex)
            } else {
                _uiState.value = state.copy(currentFlashcardIndex = 0) // Loop back or show finished
            }
        }
    }
}
