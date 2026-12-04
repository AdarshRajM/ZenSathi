package com.example.studyzen.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.MeditationHistoryEntity
import com.example.studyzen.data.local.entity.MoodEntity
import com.example.studyzen.data.local.entity.SleepEntity
import com.example.studyzen.data.local.entity.StressEntity
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class WellnessUiState(
    val moodList: List<MoodEntity> = emptyList(),
    val stressList: List<StressEntity> = emptyList(),
    val sleepList: List<SleepEntity> = emptyList(),
    val meditationList: List<MeditationHistoryEntity> = emptyList(),
    val latestMood: MoodEntity? = null,
    val latestStress: StressEntity? = null,
    val latestSleep: SleepEntity? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class WellnessViewModel(
    private val repository: ZenSathiRepository,
    private val userId: String = "current_user"
) : ViewModel() {

    private val _uiState = MutableStateFlow(WellnessUiState())
    val uiState: StateFlow<WellnessUiState> = combine(
        repository.getMoodsByUser(userId),
        repository.getStressRecordsByUser(userId),
        repository.getSleepRecordsByUser(userId),
        repository.getMeditationHistoryByUser(userId)
    ) { moods, stress, sleep, meditation ->
        WellnessUiState(
            moodList = moods,
            stressList = stress,
            sleepList = sleep,
            meditationList = meditation,
            latestMood = moods.firstOrNull(),
            latestStress = stress.firstOrNull(),
            latestSleep = sleep.firstOrNull()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WellnessUiState()
    )

    fun logMood(moodType: String, rating: Int, note: String = "") {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateString = dateFormat.format(Date())

        val mood = MoodEntity(
            userId = userId,
            moodType = moodType,
            rating = rating,
            note = note,
            dateString = dateString
        )

        viewModelScope.launch {
            try {
                repository.insertMood(mood)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage) }
            }
        }
    }

    fun logStress(stressPercentage: Int, status: String, triggers: String = "") {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateString = dateFormat.format(Date())

        val stress = StressEntity(
            userId = userId,
            stressPercentage = stressPercentage,
            status = status,
            triggers = triggers,
            dateString = dateString
        )

        viewModelScope.launch {
            try {
                repository.insertStress(stress)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage) }
            }
        }
    }

    fun logSleep(hoursSlept: Float, qualityRating: Int, notes: String = "") {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateString = dateFormat.format(Date())

        val sleep = SleepEntity(
            userId = userId,
            hoursSlept = hoursSlept,
            qualityRating = qualityRating,
            notes = notes,
            dateString = dateString
        )

        viewModelScope.launch {
            try {
                repository.insertSleep(sleep)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage) }
            }
        }
    }

    fun logMeditation(sessionTitle: String, durationMinutes: Int, type: String = "Mindfulness") {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateString = dateFormat.format(Date())

        val meditation = MeditationHistoryEntity(
            userId = userId,
            sessionTitle = sessionTitle,
            durationMinutes = durationMinutes,
            type = type,
            dateString = dateString
        )

        viewModelScope.launch {
            try {
                repository.insertMeditationHistory(meditation)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage) }
            }
        }
    }

    fun deleteMood(mood: MoodEntity) {
        viewModelScope.launch {
            try {
                repository.deleteMood(mood)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage) }
            }
        }
    }
}
