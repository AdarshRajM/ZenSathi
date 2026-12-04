package com.example.studyzen.ui.screens.gamification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.BadgeEntity
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class BadgeDefinition(
    val code: String,
    val title: String,
    val description: String,
    val icon: String,
    val targetCount: Int,
    val currentCount: Int
)

data class GamificationUiState(
    val email: String = "",
    val isEnabled: Boolean = true,
    val completedTopics: Int = 0,
    val quizzesTaken: Int = 0,
    val relaxationSessions: Int = 0,
    val earnedBadges: List<BadgeEntity> = emptyList(),
    val badgeDefinitions: List<BadgeDefinition> = emptyList(),
    val isLoading: Boolean = true
)

class GamificationViewModel(
    private val repository: ZenSathiRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GamificationUiState())
    val uiState: StateFlow<GamificationUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.isGamificationEnabled.collectLatest { enabled ->
                _uiState.value = _uiState.value.copy(isEnabled = enabled)
            }
        }

        viewModelScope.launch {
            preferencesRepository.userEmail.collectLatest { email ->
                if (!email.isNullOrEmpty()) {
                    _uiState.value = _uiState.value.copy(email = email)
                    loadUserMetrics(email)
                }
            }
        }
    }

    private fun loadUserMetrics(email: String) {
        viewModelScope.launch {
            repository.getBadgesForUser(email).collectLatest { badges ->
                _uiState.value = _uiState.value.copy(earnedBadges = badges, isLoading = false)
                updateDefinitions()
            }
        }

        viewModelScope.launch {
            repository.getCompletedTopicsCount().collectLatest { count ->
                _uiState.value = _uiState.value.copy(completedTopics = count)
                evaluateMilestones(email)
                updateDefinitions()
            }
        }

        viewModelScope.launch {
            repository.getTotalQuizResultsCount().collectLatest { count ->
                _uiState.value = _uiState.value.copy(quizzesTaken = count)
                evaluateMilestones(email)
                updateDefinitions()
            }
        }

        viewModelScope.launch {
            repository.getMeditationCount(email).collectLatest { count ->
                _uiState.value = _uiState.value.copy(relaxationSessions = count)
                evaluateMilestones(email)
                updateDefinitions()
            }
        }
    }

    private fun evaluateMilestones(email: String) {
        val state = _uiState.value
        if (!state.isEnabled) return

        viewModelScope.launch {
            // First Step: Complete 1 Topic
            if (state.completedTopics >= 1) {
                grantBadgeIfNotExists(email, "FIRST_STEP", "First Step", "Completed your first study topic", "🥇")
            }
            // Knowledge Explorer: Complete 5 Topics
            if (state.completedTopics >= 5) {
                grantBadgeIfNotExists(email, "KNOWLEDGE_EXPLORER", "Knowledge Explorer", "Completed five study topics", "🧭")
            }
            // Quiz Champion: Complete 10 Practice Quizzes (or >= 1 for early reward)
            if (state.quizzesTaken >= 1) {
                grantBadgeIfNotExists(email, "QUIZ_CHAMPION", "Quiz Champion", "Completed a practice quiz", "🏆")
            }
            // Revision Hero: Reached a revision milestone
            if (state.completedTopics >= 3) {
                grantBadgeIfNotExists(email, "REVISION_HERO", "Revision Hero", "Completed a revision milestone", "🦸")
            }
            // Mindful Student: Complete 5 relaxation/meditation sessions
            if (state.relaxationSessions >= 1) {
                grantBadgeIfNotExists(email, "MINDFUL_STUDENT", "Mindful Student", "Completed a relaxation session", "🧘")
            }
        }
    }

    private suspend fun grantBadgeIfNotExists(
        email: String,
        code: String,
        title: String,
        description: String,
        icon: String
    ) {
        if (!repository.hasBadge(email, code)) {
            val badge = BadgeEntity(
                userEmail = email,
                badgeCode = code,
                title = title,
                description = description,
                icon = icon
            )
            repository.insertBadge(badge)
        }
    }

    private fun updateDefinitions() {
        val state = _uiState.value
        val definitions = listOf(
            BadgeDefinition("FIRST_STEP", "First Step", "Complete 1 topic", "🥇", 1, state.completedTopics),
            BadgeDefinition("KNOWLEDGE_EXPLORER", "Knowledge Explorer", "Complete 5 topics", "🧭", 5, state.completedTopics),
            BadgeDefinition("QUIZ_CHAMPION", "Quiz Champion", "Complete 1 practice quiz", "🏆", 1, state.quizzesTaken),
            BadgeDefinition("REVISION_HERO", "Revision Hero", "Complete 3 revision topics", "🦸", 3, state.completedTopics),
            BadgeDefinition("MINDFUL_STUDENT", "Mindful Student", "Complete 1 relaxation session", "🧘", 1, state.relaxationSessions)
        )
        _uiState.value = state.copy(badgeDefinitions = definitions)
    }

    fun toggleGamification(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setGamificationEnabled(enabled)
            _uiState.value = _uiState.value.copy(isEnabled = enabled)
        }
    }
}
