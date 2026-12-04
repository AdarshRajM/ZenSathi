package com.example.studyzen.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.MeditationHistoryEntity
import com.example.studyzen.data.model.BreathingExercise
import com.example.studyzen.data.model.BreathingPhase
import com.example.studyzen.data.model.defaultBreathingExercises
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

interface SoundPlayer {
    fun playChime()
    fun release()
}

class DummySoundPlayer : SoundPlayer {
    override fun playChime() {}
    override fun release() {}
}

data class BreathingUiState(
    val selectedExercise: BreathingExercise = defaultBreathingExercises[0],
    val selectedDurationMinutes: Int = 2,
    val currentPhase: BreathingPhase = BreathingPhase.IDLE,
    val phaseSecondsRemaining: Int = 0,
    val totalSecondsRemaining: Int = 120,
    val progress: Float = 0.5f,
    val isPaused: Boolean = false,
    val isRunning: Boolean = false,
    val isAudioMuted: Boolean = false,
    val isCompleted: Boolean = false,
    val meditationHistory: List<MeditationHistoryEntity> = emptyList()
)

class BreathingViewModel(
    private val repository: ZenSathiRepository,
    private val userId: String = "current_user",
    private val soundPlayer: SoundPlayer = DummySoundPlayer()
) : ViewModel() {

    private val _uiState = MutableStateFlow(BreathingUiState())
    val uiState: StateFlow<BreathingUiState> = _uiState.asStateFlow()

    val historyState: StateFlow<List<MeditationHistoryEntity>> = repository
        .getMeditationHistoryByUser(userId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var timerJob: Job? = null

    fun selectExercise(exercise: BreathingExercise) {
        if (_uiState.value.isRunning) return
        _uiState.update {
            it.copy(
                selectedExercise = exercise,
                currentPhase = BreathingPhase.IDLE,
                progress = 0.5f
            )
        }
    }

    fun selectDuration(minutes: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update {
            it.copy(
                selectedDurationMinutes = minutes,
                totalSecondsRemaining = minutes * 60
            )
        }
    }

    fun toggleAudio() {
        _uiState.update { it.copy(isAudioMuted = !it.isAudioMuted) }
    }

    fun startSession() {
        val currentState = _uiState.value
        val totalSecs = currentState.selectedDurationMinutes * 60

        _uiState.update {
            it.copy(
                isRunning = true,
                isPaused = false,
                isCompleted = false,
                totalSecondsRemaining = totalSecs,
                currentPhase = BreathingPhase.INHALE,
                phaseSecondsRemaining = currentState.selectedExercise.inhaleSeconds,
                progress = 0.2f
            )
        }

        playToneIfEnabled()
        startTimerLoop()
    }

    fun pauseSession() {
        _uiState.update { it.copy(isPaused = true) }
        timerJob?.cancel()
    }

    fun resumeSession() {
        _uiState.update { it.copy(isPaused = false) }
        startTimerLoop()
    }

    fun stopSession() {
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                isRunning = false,
                isPaused = false,
                currentPhase = BreathingPhase.IDLE,
                totalSecondsRemaining = it.selectedDurationMinutes * 60,
                progress = 0.5f
            )
        }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.isRunning && !_uiState.value.isPaused && _uiState.value.totalSecondsRemaining > 0) {
                delay(100)

                val state = _uiState.value
                val exercise = state.selectedExercise
                var phaseSecs = state.phaseSecondsRemaining
                var totalSecs = state.totalSecondsRemaining
                var phase = state.currentPhase
                var currentProgress = state.progress

                when (phase) {
                    BreathingPhase.INHALE -> {
                        val targetStep = 0.8f / (exercise.inhaleSeconds * 10f)
                        currentProgress = (currentProgress + targetStep).coerceAtMost(1.0f)
                    }
                    BreathingPhase.HOLD_IN -> {
                        currentProgress = 1.0f
                    }
                    BreathingPhase.EXHALE -> {
                        val targetStep = 0.8f / (exercise.exhaleSeconds * 10f)
                        currentProgress = (currentProgress - targetStep).coerceAtLeast(0.2f)
                    }
                    BreathingPhase.HOLD_OUT -> {
                        currentProgress = 0.2f
                    }
                    else -> {}
                }

                if (System.currentTimeMillis() % 1000 < 110) {
                    phaseSecs -= 1
                    totalSecs -= 1

                    if (phaseSecs <= 0) {
                        when (phase) {
                            BreathingPhase.INHALE -> {
                                if (exercise.holdInSeconds > 0) {
                                    phase = BreathingPhase.HOLD_IN
                                    phaseSecs = exercise.holdInSeconds
                                } else {
                                    phase = BreathingPhase.EXHALE
                                    phaseSecs = exercise.exhaleSeconds
                                }
                            }
                            BreathingPhase.HOLD_IN -> {
                                phase = BreathingPhase.EXHALE
                                phaseSecs = exercise.exhaleSeconds
                            }
                            BreathingPhase.EXHALE -> {
                                if (exercise.holdOutSeconds > 0) {
                                    phase = BreathingPhase.HOLD_OUT
                                    phaseSecs = exercise.holdOutSeconds
                                } else {
                                    phase = BreathingPhase.INHALE
                                    phaseSecs = exercise.inhaleSeconds
                                }
                            }
                            BreathingPhase.HOLD_OUT -> {
                                phase = BreathingPhase.INHALE
                                phaseSecs = exercise.inhaleSeconds
                            }
                            else -> {}
                        }
                        playToneIfEnabled()
                    }
                }

                if (totalSecs <= 0) {
                    completeSession()
                    break
                }

                _uiState.update {
                    it.copy(
                        currentPhase = phase,
                        phaseSecondsRemaining = phaseSecs,
                        totalSecondsRemaining = totalSecs,
                        progress = currentProgress
                    )
                }
            }
        }
    }

    private fun completeSession() {
        timerJob?.cancel()
        val completedExercise = _uiState.value.selectedExercise
        val completedDuration = _uiState.value.selectedDurationMinutes

        _uiState.update {
            it.copy(
                isRunning = false,
                isPaused = false,
                isCompleted = true,
                currentPhase = BreathingPhase.COMPLETED,
                progress = 1.0f
            )
        }

        viewModelScope.launch {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val dateString = dateFormat.format(Date())

            val history = MeditationHistoryEntity(
                userId = userId,
                sessionTitle = completedExercise.title,
                durationMinutes = completedDuration,
                type = "Breathing",
                dateString = dateString
            )
            try {
                repository.insertMeditationHistory(history)
            } catch (_: Throwable) {}
        }
    }

    private fun playToneIfEnabled() {
        if (!_uiState.value.isAudioMuted) {
            try {
                soundPlayer.playChime()
            } catch (_: Throwable) {}
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        try {
            soundPlayer.release()
        } catch (_: Throwable) {}
    }
}
