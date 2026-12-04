package com.example.studyzen.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.ExamEntity
import com.example.studyzen.data.local.entity.StudySessionEntity
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class StudyUiState(
    val studySessions: List<StudySessionEntity> = emptyList(),
    val upcomingExams: List<ExamEntity> = emptyList(),
    val allExams: List<ExamEntity> = emptyList(),
    val totalFocusMinutesToday: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class StudyViewModel(
    private val repository: ZenSathiRepository,
    private val userId: String = "current_user"
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudyUiState())

    val uiState: StateFlow<StudyUiState> = combine(
        repository.getStudySessionsByUser(userId),
        repository.getUpcomingExamsByUser(userId),
        repository.getExamsByUser(userId)
    ) { sessions, upcoming, all ->
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayString = dateFormat.format(Date())
        val todayFocusMinutes = sessions
            .filter { it.dateString == todayString }
            .sumOf { it.durationMinutes }

        StudyUiState(
            studySessions = sessions,
            upcomingExams = upcoming,
            allExams = all,
            totalFocusMinutesToday = todayFocusMinutes
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StudyUiState()
    )

    fun logStudySession(subjectName: String, durationMinutes: Int, techniqueUsed: String = "Pomodoro", notes: String = "") {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateString = dateFormat.format(Date())

        val session = StudySessionEntity(
            userId = userId,
            subjectName = subjectName,
            durationMinutes = durationMinutes,
            techniqueUsed = techniqueUsed,
            notes = notes,
            dateString = dateString
        )

        viewModelScope.launch {
            try {
                repository.insertStudySession(session)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage) }
            }
        }
    }

    fun addExam(subject: String, examDateTimestamp: Long, examDateString: String, targetGrade: String = "A", notes: String = "") {
        val exam = ExamEntity(
            userId = userId,
            subject = subject,
            examDateTimestamp = examDateTimestamp,
            examDateString = examDateString,
            targetGrade = targetGrade,
            notes = notes,
            isCompleted = false
        )

        viewModelScope.launch {
            try {
                repository.insertExam(exam)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage) }
            }
        }
    }

    fun toggleExamCompleted(exam: ExamEntity) {
        val updatedExam = exam.copy(isCompleted = !exam.isCompleted)
        viewModelScope.launch {
            try {
                repository.updateExam(updatedExam)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage) }
            }
        }
    }

    fun deleteExam(exam: ExamEntity) {
        viewModelScope.launch {
            try {
                repository.deleteExam(exam)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage) }
            }
        }
    }
}
