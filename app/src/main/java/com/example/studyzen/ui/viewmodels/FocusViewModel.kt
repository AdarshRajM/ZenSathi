package com.example.studyzen.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.StudySessionEntity
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class FocusMode(val label: String, val defaultMinutes: Int, val description: String) {
    FOCUS("Start Focus", 25, "Deep work session"),
    SHORT_BREAK("Short Break", 5, "Rest and stretch"),
    LONG_BREAK("Long Break", 15, "Recharge and refresh"),
    CUSTOM("Custom", 45, "Custom study session")
}

val defaultSubjects = listOf("General Study", "Mathematics", "Physics", "Computer Science", "Literature")
val defaultSoundscapes = listOf("None", "Lofi Beats 🎧", "Calming Rain 🌧️", "Forest Stream 🌲", "White Noise 🌊")

data class FocusUiState(
    val selectedMode: FocusMode = FocusMode.FOCUS,
    val selectedSubject: String = defaultSubjects[0],
    val selectedSoundscape: String = defaultSoundscapes[0],
    val durationMinutes: Int = 25,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val isCompleted: Boolean = false,
    val streakCount: Int = 1
)

class FocusViewModel(
    private val repository: ZenSathiRepository,
    private val userId: String = "current_user"
) : ViewModel() {

    private val _uiState = MutableStateFlow(FocusUiState())
    val uiState: StateFlow<FocusUiState> = _uiState.asStateFlow()

    val studySessionsState: StateFlow<List<StudySessionEntity>> = repository
        .getStudySessionsByUser(userId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var timerJob: Job? = null
    private var targetEndTimestamp: Long = 0L

    fun selectMode(mode: FocusMode) {
        if (_uiState.value.isRunning) return
        _uiState.update {
            it.copy(
                selectedMode = mode,
                durationMinutes = mode.defaultMinutes,
                remainingSeconds = mode.defaultMinutes * 60,
                isCompleted = false
            )
        }
    }

    fun selectSubject(subject: String) {
        _uiState.update { it.copy(selectedSubject = subject) }
    }

    fun selectSoundscape(soundscape: String) {
        _uiState.update { it.copy(selectedSoundscape = soundscape) }
    }

    fun selectCustomDuration(minutes: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update {
            it.copy(
                selectedMode = FocusMode.CUSTOM,
                durationMinutes = minutes,
                remainingSeconds = minutes * 60
            )
        }
    }

    fun startTimer() {
        val totalSecs = _uiState.value.remainingSeconds
        targetEndTimestamp = System.currentTimeMillis() + (totalSecs * 1000L)

        _uiState.update {
            it.copy(
                isRunning = true,
                isPaused = false,
                isCompleted = false
            )
        }

        startTimerLoop()
    }

    fun pauseTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(isPaused = true) }
    }

    fun resumeTimer() {
        val remaining = _uiState.value.remainingSeconds
        targetEndTimestamp = System.currentTimeMillis() + (remaining * 1000L)
        _uiState.update { it.copy(isPaused = false) }
        startTimerLoop()
    }

    fun resetTimer() {
        timerJob?.cancel()
        val defaultSecs = _uiState.value.durationMinutes * 60
        _uiState.update {
            it.copy(
                isRunning = false,
                isPaused = false,
                isCompleted = false,
                remainingSeconds = defaultSecs
            )
        }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.isRunning && !_uiState.value.isPaused) {
                delay(200)

                val now = System.currentTimeMillis()
                val diffMillis = targetEndTimestamp - now
                val secondsLeft = (diffMillis / 1000L).coerceAtLeast(0L).toInt()

                if (secondsLeft <= 0) {
                    completeFocusSession()
                    break
                }

                _uiState.update { it.copy(remainingSeconds = secondsLeft) }
            }
        }
    }

    private fun completeFocusSession() {
        timerJob?.cancel()
        val state = _uiState.value

        _uiState.update {
            it.copy(
                isRunning = false,
                isPaused = false,
                isCompleted = true,
                remainingSeconds = 0,
                streakCount = it.streakCount + 1
            )
        }

        // Only record FOCUS or CUSTOM sessions into Room Database (Break time is not counted)
        if (state.selectedMode == FocusMode.FOCUS || state.selectedMode == FocusMode.CUSTOM) {
            viewModelScope.launch {
                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val dateString = dateFormat.format(Date())

                val session = StudySessionEntity(
                    userId = userId,
                    subjectName = state.selectedSubject,
                    durationMinutes = state.durationMinutes,
                    techniqueUsed = "Pomodoro (${state.selectedMode.label})",
                    dateString = dateString
                )

                try {
                    repository.insertStudySession(session)
                } catch (_: Throwable) {}
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
