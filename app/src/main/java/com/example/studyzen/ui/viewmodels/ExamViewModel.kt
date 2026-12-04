package com.example.studyzen.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.ExamEntity
import com.example.studyzen.data.repository.ZenSathiRepository
import com.example.studyzen.ui.components.SystemSoundPlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExamUiState(
    val upcomingExams: List<ExamEntity> = emptyList(),
    val completedExams: List<ExamEntity> = emptyList(),
    val allExams: List<ExamEntity> = emptyList(),
    val selectedExam: ExamEntity? = null,
    val selectedTab: Int = 0, // 0: Upcoming, 1: Complete, 2: Calendar
    val isAddDialogOpen: Boolean = false,
    val editingExam: ExamEntity? = null,
    val tickerTrigger: Long = System.currentTimeMillis(),
    val showPrepDialog: Boolean = false,
    val prepExam: ExamEntity? = null,
    val selectedPrepStatus: String = "REVISION",
    val motivationAdvice: String = "",
    val isAlertPlaying: Boolean = false
)

class ExamViewModel(
    private val repository: ZenSathiRepository,
    private val userId: String = "current_user",
    private val soundPlayer: SystemSoundPlayer = SystemSoundPlayer()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExamUiState())
    private var tickerJob: Job? = null

    val uiState: StateFlow<ExamUiState> = combine(
        _uiState.asStateFlow(),
        repository.getExamsByUser(userId)
    ) { localState, examsFromDb ->
        val upcoming = examsFromDb.filter { !it.isCompleted }
        val completed = examsFromDb.filter { it.isCompleted }

        val currentSelected = localState.selectedExam?.let { sel ->
            examsFromDb.find { it.id == sel.id }
        } ?: upcoming.firstOrNull()

        localState.copy(
            upcomingExams = upcoming,
            completedExams = completed,
            allExams = examsFromDb,
            selectedExam = currentSelected
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ExamUiState()
    )

    init {
        startLiveCountdownTicker()
    }

    private fun startLiveCountdownTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (true) {
                delay(1000) // 1-second live countdown ticker
                _uiState.update { it.copy(tickerTrigger = System.currentTimeMillis()) }
            }
        }
    }

    fun triggerExamAlertSound() {
        soundPlayer.playExamAlertTone()
        _uiState.update { it.copy(isAlertPlaying = true) }
        viewModelScope.launch {
            delay(1500)
            _uiState.update { it.copy(isAlertPlaying = false) }
        }
    }

    fun openPrepCheckDialog(exam: ExamEntity) {
        soundPlayer.playExamAlertTone()
        val defaultAdvice = generateMotivationAdvice("REVISION", exam.subject)
        _uiState.update {
            it.copy(
                showPrepDialog = true,
                prepExam = exam,
                selectedPrepStatus = "REVISION",
                motivationAdvice = defaultAdvice
            )
        }
    }

    fun submitPrepCheck(status: String) {
        val exam = _uiState.value.prepExam ?: return
        val advice = generateMotivationAdvice(status, exam.subject)
        _uiState.update {
            it.copy(
                selectedPrepStatus = status,
                motivationAdvice = advice
            )
        }
    }

    fun closePrepDialog() {
        _uiState.update { it.copy(showPrepDialog = false, prepExam = null) }
    }

    private fun generateMotivationAdvice(status: String, subject: String): String {
        return when (status) {
            "READY" -> "🔥 Amazing confidence! You are 100% ready for $subject. Stay calm, get good sleep tonight, and review key formulas for 10 minutes before the exam!"
            "REVISION" -> "⚡ Great momentum! Time is ticking down for $subject. Spend 45 minutes reviewing Unit 1 & Unit 2 MCQs and high-yield 10-mark questions in CalmBot now!"
            else -> "💖 Don't panic! You still have time to score great in $subject. Take 3 deep breaths, open CalmBot AI Tutor, and focus ONLY on the top 3 high-yield topics right now!"
        }
    }

    fun selectTab(tabIndex: Int) {
        _uiState.update { it.copy(selectedTab = tabIndex) }
    }

    fun selectExam(exam: ExamEntity?) {
        _uiState.update { it.copy(selectedExam = exam) }
    }

    fun openAddDialog() {
        _uiState.update { it.copy(isAddDialogOpen = true, editingExam = null) }
    }

    fun openEditDialog(exam: ExamEntity) {
        _uiState.update { it.copy(isAddDialogOpen = true, editingExam = exam) }
    }

    fun closeDialog() {
        _uiState.update { it.copy(isAddDialogOpen = false, editingExam = null) }
    }

    fun saveExam(
        subject: String,
        topic: String,
        examDateTimestamp: Long,
        examDateString: String,
        timeString: String,
        prepProgressPercentage: Int,
        targetGrade: String,
        notes: String,
        accentColorHex: String
    ) {
        val existing = _uiState.value.editingExam

        val exam = ExamEntity(
            id = existing?.id ?: 0,
            userId = userId,
            subject = subject,
            topic = topic,
            examDateTimestamp = examDateTimestamp,
            examDateString = examDateString,
            timeString = timeString,
            prepProgressPercentage = prepProgressPercentage,
            targetGrade = targetGrade,
            notes = notes,
            accentColorHex = accentColorHex,
            isCompleted = existing?.isCompleted ?: false
        )

        viewModelScope.launch {
            try {
                if (existing != null) {
                    repository.updateExam(exam)
                } else {
                    repository.insertExam(exam)
                }
                closeDialog()
            } catch (_: Throwable) {}
        }
    }

    fun toggleExamCompleted(exam: ExamEntity) {
        val updated = exam.copy(isCompleted = !exam.isCompleted)
        viewModelScope.launch {
            try {
                repository.updateExam(updated)
            } catch (_: Throwable) {}
        }
    }

    fun deleteExam(exam: ExamEntity) {
        viewModelScope.launch {
            try {
                repository.deleteExam(exam)
                if (_uiState.value.selectedExam?.id == exam.id) {
                    _uiState.update { it.copy(selectedExam = null) }
                }
            } catch (_: Throwable) {}
        }
    }

    override fun onCleared() {
        super.onCleared()
        tickerJob?.cancel()
        soundPlayer.release()
    }
}
