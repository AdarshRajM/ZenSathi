package com.example.studyzen.ui.screens.tutor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.api.SyllabusProcessingService
import com.example.studyzen.data.local.entity.SyllabusEntity
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class SyllabusUploadUiState(
    val studentEmail: String = "",
    val syllabuses: List<SyllabusEntity> = emptyList(),
    val isUploading: Boolean = false,
    val uploadProgress: Float = 0f,
    val uploadSuccess: Boolean = false,
    val errorMessage: String? = null
)

class SyllabusUploadViewModel(
    private val repository: ZenSathiRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val processingService: SyllabusProcessingService = SyllabusProcessingService()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SyllabusUploadUiState())
    val uiState: StateFlow<SyllabusUploadUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.userEmail.collectLatest { email ->
                if (email != null) {
                    _uiState.value = _uiState.value.copy(studentEmail = email)
                    loadSyllabuses(email)
                }
            }
        }
    }

    private fun loadSyllabuses(email: String) {
        viewModelScope.launch {
            repository.getSyllabusesByStudent(email).collectLatest { list ->
                _uiState.value = _uiState.value.copy(syllabuses = list)
            }
        }
    }

    fun uploadSyllabusFile(fileName: String, course: String, branch: String, semester: String, subjectName: String) {
        val email = _uiState.value.studentEmail
        if (email.isEmpty()) return

        _uiState.value = _uiState.value.copy(isUploading = true, uploadProgress = 0.2f, errorMessage = null)

        viewModelScope.launch {
            try {
                // Simulate OCR and Processing time
                _uiState.value = _uiState.value.copy(uploadProgress = 0.5f)
                val mockTopics = processingService.processSyllabusFile(fileName, 0)
                
                _uiState.value = _uiState.value.copy(uploadProgress = 0.8f)
                val syllabusEntity = SyllabusEntity(
                    studentEmail = email,
                    institution = "My University", // Usually parsed from PDF
                    course = course,
                    branch = branch,
                    semester = semester,
                    subjectName = subjectName,
                    fileName = fileName
                )
                
                repository.uploadSyllabus(syllabusEntity, mockTopics)
                _uiState.value = _uiState.value.copy(isUploading = false, uploadSuccess = true, uploadProgress = 1.0f)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isUploading = false, errorMessage = "Failed to process syllabus: ${e.message}")
            }
        }
    }
    
    fun resetUploadState() {
        _uiState.value = _uiState.value.copy(uploadSuccess = false, isUploading = false, uploadProgress = 0f, errorMessage = null)
    }
}
