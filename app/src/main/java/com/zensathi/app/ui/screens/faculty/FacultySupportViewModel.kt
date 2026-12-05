package com.example.studyzen.ui.screens.faculty

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.SupportRequestEntity
import com.example.studyzen.data.model.SupportFacultyStatus
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class FacultySupportUiState(
    val facultyEmail: String = "",
    val activeRequests: List<SupportRequestEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class FacultySupportViewModel(
    private val repository: ZenSathiRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FacultySupportUiState())
    val uiState: StateFlow<FacultySupportUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.userEmail.collectLatest { email ->
                if (email != null) {
                    _uiState.value = _uiState.value.copy(facultyEmail = email)
                    loadRequests(email)
                }
            }
        }
    }

    private fun loadRequests(email: String) {
        viewModelScope.launch {
            repository.getActiveSupportRequests(email)
                .catch { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message, isLoading = false) }
                .collectLatest { requests ->
                    _uiState.value = _uiState.value.copy(
                        activeRequests = requests,
                        isLoading = false
                    )
                }
        }
    }

    fun updateRequestStatus(requestId: Int, status: SupportFacultyStatus, notes: String) {
        viewModelScope.launch {
            repository.updateSupportRequestStatus(requestId, status, notes)
        }
    }
}
