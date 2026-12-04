package com.example.studyzen.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.ExamEntity
import com.example.studyzen.data.local.entity.MoodEntity
import com.example.studyzen.data.local.entity.StressEntity
import com.example.studyzen.data.local.entity.StudySessionEntity
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ExamData(
    val id: String,
    val subject: String,
    val dateString: String,
    val daysRemaining: Int
)

data class DashboardUiState(
    val userName: String = "Student",
    val currentDate: String = "",
    val todayMood: String? = null,
    val stressPercentage: Int = 70, // 70% Calm / Low Stress
    val stressStatus: String = "Low Stress",
    val goalProgressPercentage: Int = 65,
    val focusMinutesToday: Int = 42,
    val meditationMinutesToday: Int = 10,
    val breathingSessionsToday: Int = 1,
    val upcomingExams: List<ExamData> = emptyList(), // Empty for new users per spec
    val motivationalQuote: String = "Peace comes from within. Do not seek it without.",
    val quoteAuthor: String = "Zen Insight",
    val suggestedBreathingName: String = "4-7-8 Deep Calm Breathing",
    val suggestedBreathingDuration: String = "5 mins",
    val wellnessReminder: String = "Take a 5-minute mindful break after every 45 minutes of studying. Stay hydrated! 💧"
)

class HomeDashboardViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    private val ZenSathiRepository: ZenSathiRepository? = null,
    private val userId: String = "current_user"
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadUserData()
        observeDatabase()
    }

    private fun loadUserData() {
        val dateFormat = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
        val formattedDate = dateFormat.format(Date())

        _uiState.update { it.copy(currentDate = formattedDate) }

        viewModelScope.launch {
            preferencesRepository.userName.collect { name ->
                if (!name.isNullOrEmpty()) {
                    _uiState.update { it.copy(userName = name) }
                }
            }
        }
    }

    private fun observeDatabase() {
        if (ZenSathiRepository == null) return

        viewModelScope.launch {
            combine(
                ZenSathiRepository.getMoodsByUser(userId),
                ZenSathiRepository.getStressRecordsByUser(userId),
                ZenSathiRepository.getUpcomingExamsByUser(userId),
                ZenSathiRepository.getStudySessionsByUser(userId)
            ) { moods, stressList, exams, sessions ->
                val latestMood = moods.firstOrNull()?.moodType
                val latestStress = stressList.firstOrNull()

                val examDataList = exams.map { exam ->
                    val days = ((exam.examDateTimestamp - System.currentTimeMillis()) / (1000 * 60 * 60 * 24)).coerceAtLeast(0).toInt()
                    ExamData(
                        id = exam.id.toString(),
                        subject = exam.subject,
                        dateString = exam.examDateString,
                        daysRemaining = days
                    )
                }

                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val todayString = dateFormat.format(Date())
                val todayFocusMins = sessions.filter { it.dateString == todayString }.sumOf { it.durationMinutes }

                _uiState.update { state ->
                    state.copy(
                        todayMood = latestMood ?: state.todayMood,
                        stressPercentage = latestStress?.stressPercentage ?: state.stressPercentage,
                        stressStatus = latestStress?.status ?: state.stressStatus,
                        upcomingExams = examDataList,
                        focusMinutesToday = if (todayFocusMins > 0) todayFocusMins else state.focusMinutesToday
                    )
                }
            }.collect {}
        }
    }

    fun recordMood(mood: String) {
        _uiState.update { it.copy(todayMood = mood) }

        if (ZenSathiRepository != null) {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val dateString = dateFormat.format(Date())
            val moodEntity = MoodEntity(
                userId = userId,
                moodType = mood,
                rating = 4,
                dateString = dateString
            )
            viewModelScope.launch {
                try {
                    ZenSathiRepository.insertMood(moodEntity)
                } catch (_: Exception) {}
            }
        }
    }

    fun addExam(subject: String, dateString: String, daysRemaining: Int) {
        val targetTimestamp = System.currentTimeMillis() + (daysRemaining.toLong() * 24 * 60 * 60 * 1000)

        if (ZenSathiRepository != null) {
            val examEntity = ExamEntity(
                userId = userId,
                subject = subject,
                examDateTimestamp = targetTimestamp,
                examDateString = dateString,
                isCompleted = false
            )
            viewModelScope.launch {
                try {
                    ZenSathiRepository.insertExam(examEntity)
                } catch (_: Exception) {}
            }
        } else {
            val newExam = ExamData(
                id = System.currentTimeMillis().toString(),
                subject = subject,
                dateString = dateString,
                daysRemaining = daysRemaining
            )
            _uiState.update { state ->
                state.copy(upcomingExams = state.upcomingExams + newExam)
            }
        }
    }
}
