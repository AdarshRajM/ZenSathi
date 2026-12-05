package com.example.studyzen.ui.screens.resources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.StudyMaterialEntity
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class StudentLibraryUiState(
    val materials: List<StudyMaterialEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val searchQuery: String = ""
)

class StudentLibraryViewModel(
    private val repository: ZenSathiRepository,
    private val course: String = "B.Tech", // Ideally fetched from StudentProfileEntity
    private val semester: String = "Semester 5"
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudentLibraryUiState())
    val uiState: StateFlow<StudentLibraryUiState> = _uiState.asStateFlow()

    init {
        loadCourseMaterials()
    }

    fun loadCourseMaterials() {
        _uiState.value = _uiState.value.copy(isLoading = true, searchQuery = "")
        viewModelScope.launch {
            repository.getPublishedMaterialsForStudent(course, semester)
                .catch { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message, isLoading = false) }
                .collectLatest { list ->
                    _uiState.value = _uiState.value.copy(materials = list, isLoading = false)
                }
        }
    }

    fun searchMaterials(query: String) {
        if (query.isBlank()) {
            loadCourseMaterials()
            return
        }
        _uiState.value = _uiState.value.copy(isLoading = true, searchQuery = query)
        viewModelScope.launch {
            repository.searchPublishedMaterials(query)
                .catch { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message, isLoading = false) }
                .collectLatest { list ->
                    _uiState.value = _uiState.value.copy(materials = list, isLoading = false)
                }
        }
    }

    fun trackDownload(materialId: Int) {
        viewModelScope.launch {
            repository.incrementDownloadCount(materialId)
        }
    }
}
