package com.example.studyzen.ui.screens.faculty

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.StudyMaterialEntity
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class FacultyMaterialUiState(
    val facultyEmail: String = "",
    val materials: List<StudyMaterialEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val uploadSuccess: Boolean = false
)

class FacultyMaterialViewModel(
    private val repository: ZenSathiRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FacultyMaterialUiState())
    val uiState: StateFlow<FacultyMaterialUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.userEmail.collectLatest { email ->
                if (email != null) {
                    _uiState.value = _uiState.value.copy(facultyEmail = email)
                    loadMaterials(email)
                }
            }
        }
    }

    private fun loadMaterials(email: String) {
        viewModelScope.launch {
            repository.getStudyMaterialsByFaculty(email)
                .catch { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message, isLoading = false) }
                .collectLatest { list ->
                    _uiState.value = _uiState.value.copy(materials = list, isLoading = false)
                }
        }
    }

    fun uploadMaterial(material: StudyMaterialEntity) {
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            repository.insertStudyMaterial(material)
            _uiState.value = _uiState.value.copy(isLoading = false, uploadSuccess = true)
        }
    }
    
    fun togglePublishStatus(id: Int, isPublished: Boolean) {
        viewModelScope.launch {
            repository.updatePublishStatus(id, isPublished)
        }
    }
    
    fun deleteMaterial(id: Int) {
        viewModelScope.launch {
            repository.deleteStudyMaterialById(id)
        }
    }
    
    fun resetUploadState() {
        _uiState.value = _uiState.value.copy(uploadSuccess = false, errorMessage = null)
    }
}
