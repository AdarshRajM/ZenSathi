package com.example.studyzen.ui.screens.support

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.SupportRequestEntity
import com.example.studyzen.data.model.SupportCategory
import com.example.studyzen.data.model.SupportStatus
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class SupportUiState(
    val studentEmail: String = "",
    val facultyEmail: String = "",
    val isSubmitting: Boolean = false,
    val submitSuccess: Boolean = false,
    val errorMessage: String? = null
)

class SupportRequestViewModel(
    private val repository: ZenSathiRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SupportUiState())
    val uiState: StateFlow<SupportUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.userEmail.collectLatest { email ->
                if (email != null) {
                    val mentorship = repository.getMentorshipForStudent(email)
                    _uiState.value = _uiState.value.copy(
                        studentEmail = email,
                        facultyEmail = mentorship?.facultyEmail ?: ""
                    )
                }
            }
        }
    }

    fun submitRequest(
        category: SupportCategory,
        status: SupportStatus,
        preferredCommunication: String,
        appointmentSlot: String,
        requestMessage: String
    ) {
        val state = _uiState.value
        if (state.facultyEmail.isEmpty()) {
            _uiState.value = state.copy(errorMessage = "No faculty mentor assigned.")
            return
        }

        _uiState.value = state.copy(isSubmitting = true, errorMessage = null)
        viewModelScope.launch {
            val request = SupportRequestEntity(
                studentEmail = state.studentEmail,
                facultyEmail = state.facultyEmail,
                status = status,
                category = category,
                preferredCommunication = preferredCommunication,
                appointmentSlot = appointmentSlot,
                requestMessage = requestMessage
            )
            repository.submitSupportRequest(request)
            _uiState.value = _uiState.value.copy(isSubmitting = false, submitSuccess = true)
        }
    }
    
    fun resetState() {
        _uiState.value = _uiState.value.copy(submitSuccess = false, errorMessage = null)
    }
}
