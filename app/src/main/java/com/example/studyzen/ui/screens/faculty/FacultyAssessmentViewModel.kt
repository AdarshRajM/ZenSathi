package com.example.studyzen.ui.screens.faculty

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.AssignmentEntity
import com.example.studyzen.data.model.AssessmentType
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar

data class FacultyAssessmentUiState(
    val facultyEmail: String = "",
    val assignments: List<AssignmentEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false
)

class FacultyAssessmentViewModel(
    private val repository: ZenSathiRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FacultyAssessmentUiState())
    val uiState: StateFlow<FacultyAssessmentUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.userEmail.collectLatest { email ->
                if (email != null) {
                    _uiState.value = _uiState.value.copy(facultyEmail = email)
                    loadAssignments(email)
                }
            }
        }
    }

    private fun loadAssignments(email: String) {
        viewModelScope.launch {
            repository.getAssignmentsByFaculty(email)
                .catch { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message, isLoading = false) }
                .collectLatest { list ->
                    _uiState.value = _uiState.value.copy(assignments = list, isLoading = false)
                }
        }
    }

    fun createAssignment(
        title: String,
        description: String,
        subject: String,
        unit: String,
        course: String,
        semester: String,
        daysToComplete: Int,
        totalMarks: Int,
        type: AssessmentType
    ) {
        _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
        viewModelScope.launch {
            try {
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_YEAR, daysToComplete)

                val newAssignment = AssignmentEntity(
                    title = title.trim(),
                    description = description.trim(),
                    subject = subject.trim(),
                    unit = unit.trim(),
                    course = course.trim(),
                    semester = semester.trim(),
                    dueDate = cal.timeInMillis,
                    totalMarks = totalMarks,
                    type = type,
                    facultyEmail = _uiState.value.facultyEmail
                )
                repository.saveAssignment(newAssignment)
                _uiState.value = _uiState.value.copy(isSaving = false, saveSuccess = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = e.message)
            }
        }
    }

    fun resetSaveState() {
        _uiState.value = _uiState.value.copy(saveSuccess = false, errorMessage = null)
    }
}
