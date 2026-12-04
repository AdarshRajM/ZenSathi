package com.example.studyzen.ui.screens.faculty

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.MentorshipEntity
import com.example.studyzen.data.local.entity.SupportRequestEntity
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class FacultyDashboardUiState(
    val facultyEmail: String = "",
    val facultyName: String = "",
    val assignedStudents: List<MentorshipEntity> = emptyList(),
    val pendingRequests: List<SupportRequestEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class FacultyDashboardViewModel(
    private val repository: ZenSathiRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FacultyDashboardUiState())
    val uiState: StateFlow<FacultyDashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            preferencesRepository.userEmail.collectLatest { email ->
                if (email != null) {
                    preferencesRepository.userName.collectLatest { name ->
                        _uiState.value = _uiState.value.copy(
                            facultyEmail = email,
                            facultyName = name ?: "Faculty Member"
                        )
                        fetchFacultyData(email)
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "User not logged in."
                    )
                }
            }
        }
    }

    private fun fetchFacultyData(email: String) {
        viewModelScope.launch {
            launch {
                repository.getMentorshipsForFaculty(email)
                    .catch { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
                    .collectLatest { students ->
                        _uiState.value = _uiState.value.copy(assignedStudents = students)
                    }
            }
            
            launch {
                repository.getActiveSupportRequests(email)
                    .catch { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
                    .collectLatest { requests ->
                        _uiState.value = _uiState.value.copy(
                            pendingRequests = requests,
                            isLoading = false
                        )
                    }
            }
        }
    }

    fun resolveRequest(requestId: Int) {
        viewModelScope.launch {
            repository.updateSupportRequestStatus(requestId, com.example.studyzen.data.model.SupportFacultyStatus.RESOLVED, "Resolved")
        }
    }
}
