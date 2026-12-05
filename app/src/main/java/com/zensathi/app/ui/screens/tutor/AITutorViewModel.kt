package com.example.studyzen.ui.screens.tutor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.api.AITutorService
import com.example.studyzen.data.local.entity.SyllabusTopicEntity
import com.example.studyzen.data.local.entity.TopicExplanationEntity
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class AITutorUiState(
    val currentSyllabusId: Int = -1,
    val topics: List<SyllabusTopicEntity> = emptyList(),
    val activeTopic: SyllabusTopicEntity? = null,
    val activeExplanation: TopicExplanationEntity? = null,
    val selectedLanguage: String = "English",
    val selectedLevel: String = "Intermediate",
    val isGenerating: Boolean = false,
    val errorMessage: String? = null
)

class AITutorViewModel(
    private val repository: ZenSathiRepository,
    private val syllabusId: Int,
    private val tutorService: AITutorService = AITutorService()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AITutorUiState(currentSyllabusId = syllabusId))
    val uiState: StateFlow<AITutorUiState> = _uiState.asStateFlow()

    init {
        loadTopics(syllabusId)
    }

    private fun loadTopics(id: Int) {
        viewModelScope.launch {
            repository.getTopicsForSyllabus(id).collectLatest { list ->
                _uiState.value = _uiState.value.copy(topics = list)
            }
        }
    }

    fun selectTopic(topic: SyllabusTopicEntity) {
        _uiState.value = _uiState.value.copy(activeTopic = topic, activeExplanation = null, errorMessage = null)
        generateExplanationIfNeeded()
    }

    fun setLanguage(language: String) {
        if (_uiState.value.selectedLanguage != language) {
            _uiState.value = _uiState.value.copy(selectedLanguage = language, activeExplanation = null)
            generateExplanationIfNeeded()
        }
    }

    fun setLevel(level: String) {
        if (_uiState.value.selectedLevel != level) {
            _uiState.value = _uiState.value.copy(selectedLevel = level, activeExplanation = null)
            generateExplanationIfNeeded()
        }
    }

    fun generateExplanationIfNeeded() {
        val state = _uiState.value
        val topic = state.activeTopic ?: return

        _uiState.value = state.copy(isGenerating = true, errorMessage = null)

        viewModelScope.launch {
            try {
                // First check if we have a saved offline explanation
                val cached = repository.getSavedExplanation(topic.id, state.selectedLanguage, state.selectedLevel)
                if (cached != null) {
                    _uiState.value = _uiState.value.copy(activeExplanation = cached, isGenerating = false)
                } else {
                    // Ask AI backend
                    val responseJson = tutorService.generateExplanation(
                        topicName = topic.topicName,
                        subtopics = topic.subtopics,
                        learningLevel = state.selectedLevel,
                        language = state.selectedLanguage
                    )

                    val newExplanation = TopicExplanationEntity(
                        topicId = topic.id,
                        language = state.selectedLanguage,
                        learningLevel = state.selectedLevel,
                        contentJson = responseJson
                    )
                    
                    repository.saveExplanation(newExplanation)
                    _uiState.value = _uiState.value.copy(activeExplanation = newExplanation, isGenerating = false)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isGenerating = false, errorMessage = "Failed to generate explanation: ${e.message}")
            }
        }
    }
}
