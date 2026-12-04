package com.example.studyzen.ui.screens.faculty

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.SubmissionEntity
import com.example.studyzen.data.model.SubmissionStatus
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class FacultySubmissionsUiState(
    val submissions: List<SubmissionEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class FacultySubmissionsViewModel(
    private val repository: ZenSathiRepository,
    private val assignmentId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(FacultySubmissionsUiState())
    val uiState: StateFlow<FacultySubmissionsUiState> = _uiState.asStateFlow()

    init {
        loadSubmissions()
    }

    private fun loadSubmissions() {
        viewModelScope.launch {
            repository.getSubmissionsForAssignment(assignmentId)
                .catch { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message, isLoading = false) }
                .collectLatest { list ->
                    _uiState.value = _uiState.value.copy(submissions = list, isLoading = false)
                }
        }
    }

    fun gradeSubmission(submission: SubmissionEntity, marks: Int, feedback: String) {
        viewModelScope.launch {
            val graded = submission.copy(
                marksObtained = marks,
                feedback = feedback,
                status = SubmissionStatus.GRADED
            )
            repository.saveSubmission(graded)
        }
    }
}
