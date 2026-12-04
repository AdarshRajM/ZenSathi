package com.example.studyzen.ui.screens.faculty

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StudentDetailUiState(
    val studentEmail: String = "",
    val hasConsent: Boolean = false,
    val averageMood: Float? = null,
    val averageStress: Float? = null,
    val isLoading: Boolean = true
)

class FacultyStudentDetailViewModel(
    private val repository: ZenSathiRepository,
    private val studentEmail: String,
    private val facultyEmail: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudentDetailUiState(studentEmail = studentEmail))
    val uiState: StateFlow<StudentDetailUiState> = _uiState.asStateFlow()

    init {
        fetchStudentDetails()
    }

    private fun fetchStudentDetails() {
        viewModelScope.launch {
            val mentorship = repository.getMentorshipForStudent(studentEmail)
            if (mentorship != null && mentorship.facultyEmail == facultyEmail && mentorship.consentGranted) {
                // Fetch actual aggregated 30-day analytics
                val thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
                val avgMood = repository.getStudentAverageMood(studentEmail, facultyEmail, thirtyDaysAgo)
                val avgStress = repository.getStudentAverageStress(studentEmail, facultyEmail, thirtyDaysAgo)

                _uiState.value = _uiState.value.copy(
                    hasConsent = true,
                    averageMood = avgMood,
                    averageStress = avgStress,
                    isLoading = false
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    hasConsent = false,
                    isLoading = false
                )
            }
        }
    }
}
