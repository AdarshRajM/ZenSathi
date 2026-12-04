package com.example.studyzen.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.MentorshipEntity
import com.example.studyzen.data.model.SupportStatus
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class MentorshipUiState(
    val studentEmail: String = "",
    val activeMentorship: MentorshipEntity? = null,
    val isLoading: Boolean = true,
    val requestStatusMessage: String? = null
)

class MentorshipViewModel(
    private val repository: ZenSathiRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MentorshipUiState())
    val uiState: StateFlow<MentorshipUiState> = _uiState.asStateFlow()

    init {
        loadMentorshipData()
    }

    private fun loadMentorshipData() {
        viewModelScope.launch {
            preferencesRepository.userEmail.collectLatest { email ->
                if (email != null) {
                    _uiState.value = _uiState.value.copy(studentEmail = email)
                    fetchMentorship(email)
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            }
        }
    }

    private suspend fun fetchMentorship(email: String) {
        val mentorship = repository.getMentorshipForStudent(email)
        _uiState.value = _uiState.value.copy(
            activeMentorship = mentorship,
            isLoading = false
        )
    }

    fun updateConsent(consent: Boolean) {
        viewModelScope.launch {
            val state = _uiState.value
            val mentorship = state.activeMentorship
            if (mentorship != null) {
                repository.updateConsent(state.studentEmail, mentorship.facultyEmail, consent)
                // Refresh local state immediately for UI response
                _uiState.value = state.copy(
                    activeMentorship = mentorship.copy(consentGranted = consent)
                )
            }
        }
    }



    fun clearMessage() {
        _uiState.value = _uiState.value.copy(requestStatusMessage = null)
    }
    
    // Debug method to mock an assignment locally if one doesn't exist
    fun debugAssignMockFaculty() {
        viewModelScope.launch {
            val email = _uiState.value.studentEmail
            if (email.isNotEmpty() && _uiState.value.activeMentorship == null) {
                repository.assignMentor(
                    MentorshipEntity(
                        studentEmail = email,
                        facultyEmail = "prof@zensathi.app",
                        consentGranted = false
                    )
                )
                fetchMentorship(email)
            }
        }
    }
}
