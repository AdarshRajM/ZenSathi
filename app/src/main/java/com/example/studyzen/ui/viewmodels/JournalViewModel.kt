package com.example.studyzen.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.JournalEntity
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class JournalUiState(
    val journals: List<JournalEntity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class JournalViewModel(
    private val repository: ZenSathiRepository,
    private val userId: String = "current_user"
) : ViewModel() {

    private val _uiState = MutableStateFlow(JournalUiState())

    val uiState: StateFlow<JournalUiState> = repository.getJournalsByUser(userId)
        .map { JournalUiState(journals = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = JournalUiState()
        )

    fun addJournalEntry(title: String, content: String, moodTag: String = "Neutral") {
        if (title.isBlank() || content.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Title and content cannot be empty.") }
            return
        }

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val dateString = dateFormat.format(Date())

        val entry = JournalEntity(
            userId = userId,
            title = title,
            content = content,
            moodTag = moodTag,
            dateString = dateString
        )

        viewModelScope.launch {
            try {
                repository.insertJournal(entry)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage) }
            }
        }
    }

    fun updateJournalEntry(journal: JournalEntity) {
        viewModelScope.launch {
            try {
                repository.updateJournal(journal)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage) }
            }
        }
    }

    fun deleteJournalEntry(journal: JournalEntity) {
        viewModelScope.launch {
            try {
                repository.deleteJournal(journal)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage) }
            }
        }
    }
}
