package com.example.studyzen.ui.screens.student

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.AssignmentEntity
import com.example.studyzen.data.local.entity.SubmissionEntity
import com.example.studyzen.data.model.SubmissionStatus
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class StudentAssessmentUiState(
    val studentEmail: String = "",
    val course: String = "B.Tech",
    val semester: String = "Semester 5",
    val assignments: List<AssignmentEntity> = emptyList(),
    val submissions: Map<Int, SubmissionEntity> = emptyMap(), // assignmentId -> submission
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isSubmitting: Boolean = false,
    val submitSuccess: Boolean = false
)

class StudentAssessmentViewModel(
    private val repository: ZenSathiRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudentAssessmentUiState())
    val uiState: StateFlow<StudentAssessmentUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.userEmail.collectLatest { email ->
                if (email != null) {
                    _uiState.value = _uiState.value.copy(studentEmail = email)
                    loadAssignments()
                }
            }
        }
    }

    private fun loadAssignments() {
        val state = _uiState.value
        viewModelScope.launch {
            repository.getAssignmentsForStudent(state.course, state.semester)
                .catch { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message, isLoading = false) }
                .collectLatest { list ->
                    _uiState.value = _uiState.value.copy(assignments = list, isLoading = false)
                    // Fetch submission status for each
                    fetchSubmissions(list)
                }
        }
    }

    private suspend fun fetchSubmissions(assignments: List<AssignmentEntity>) {
        val state = _uiState.value
        val subMap = mutableMapOf<Int, SubmissionEntity>()
        assignments.forEach { assignment ->
            val sub = repository.getStudentSubmissionOnce(assignment.id, state.studentEmail)
            if (sub != null) {
                subMap[assignment.id] = sub
            }
        }
        _uiState.value = _uiState.value.copy(submissions = subMap)
    }

    fun submitAssignment(assignmentId: Int, fileUrl: String?, answersJson: String?) {
        val state = _uiState.value
        _uiState.value = state.copy(isSubmitting = true)

        viewModelScope.launch {
            try {
                // Check if already submitted
                val existing = repository.getStudentSubmissionOnce(assignmentId, state.studentEmail)
                val newSubmission = SubmissionEntity(
                    id = existing?.id ?: 0,
                    assignmentId = assignmentId,
                    studentEmail = state.studentEmail,
                    submittedAt = System.currentTimeMillis(),
                    fileUrl = fileUrl,
                    answersJson = answersJson,
                    status = SubmissionStatus.SUBMITTED
                )
                repository.saveSubmission(newSubmission)
                _uiState.value = _uiState.value.copy(isSubmitting = false, submitSuccess = true)
                // Refresh list
                loadAssignments()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isSubmitting = false, errorMessage = e.message)
            }
        }
    }

    fun resetSubmitState() {
        _uiState.value = _uiState.value.copy(submitSuccess = false, errorMessage = null)
    }
}
