package com.example.studyzen.ui.screens.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.api.AIStudyPlannerService
import com.example.studyzen.data.local.entity.StudyPlanEntity
import com.example.studyzen.data.local.entity.StudyTaskEntity
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar

data class StudyPlannerUiState(
    val userEmail: String = "",
    val activePlan: StudyPlanEntity? = null,
    val todayTasks: List<StudyTaskEntity> = emptyList(),
    val allPlanTasks: List<StudyTaskEntity> = emptyList(),
    val isGenerating: Boolean = false,
    val errorMessage: String? = null,
    val selectedDate: Long = getStartOfDay(),
    val apiKey: String = "", // TODO: Fetch from secure preferences
    val statusNotification: String? = null,
    val editingTask: StudyTaskEntity? = null,
    val isEditDialogOpen: Boolean = false,
    val isAddTaskDialogOpen: Boolean = false
)

fun getStartOfDay(): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

class StudyPlannerViewModel(
    private val repository: ZenSathiRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val plannerService: AIStudyPlannerService = AIStudyPlannerService()
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudyPlannerUiState())
    val uiState: StateFlow<StudyPlannerUiState> = _uiState.asStateFlow()

    private var tasksJob: Job? = null
    private var allTasksJob: Job? = null

    init {
        viewModelScope.launch {
            preferencesRepository.userEmail.collectLatest { email ->
                if (email != null) {
                    _uiState.value = _uiState.value.copy(userEmail = email)
                    loadActivePlan(email)
                }
            }
        }
    }

    private fun loadActivePlan(email: String) {
        viewModelScope.launch {
            repository.getActiveStudyPlan(email)
                .catch { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
                .collectLatest { plan ->
                    _uiState.value = _uiState.value.copy(activePlan = plan)
                    if (plan != null) {
                        loadTasksForDate(plan.id, _uiState.value.selectedDate)
                        loadAllPlanTasks(plan.id)
                    }
                }
        }
    }

    fun selectDate(dateMs: Long) {
        _uiState.value = _uiState.value.copy(selectedDate = dateMs)
        _uiState.value.activePlan?.let { plan ->
            loadTasksForDate(plan.id, dateMs)
        }
    }

    private fun loadTasksForDate(planId: Int, date: Long) {
        tasksJob?.cancel()
        tasksJob = viewModelScope.launch {
            repository.getStudyTasksForDate(planId, date)
                .catch { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
                .collectLatest { tasks ->
                    _uiState.value = _uiState.value.copy(todayTasks = tasks)
                }
        }
    }

    private fun loadAllPlanTasks(planId: Int) {
        allTasksJob?.cancel()
        allTasksJob = viewModelScope.launch {
            repository.getAllTasksForPlan(planId)
                .catch { e -> _uiState.value = _uiState.value.copy(errorMessage = e.message) }
                .collectLatest { tasks ->
                    _uiState.value = _uiState.value.copy(allPlanTasks = tasks)
                }
        }
    }

    fun generateNewPlan(
        subjects: List<String>,
        examDatesStr: String,
        dailyHours: Int,
        startTime: String,
        difficultTopics: List<String>,
        customPrompt: String
    ) {
        val email = _uiState.value.userEmail.ifBlank { "student@zensathi.edu" }

        _uiState.value = _uiState.value.copy(isGenerating = true, errorMessage = null)

        viewModelScope.launch {
            try {
                repository.deactivateAllStudyPlans(email)

                val plan = StudyPlanEntity(
                    userEmail = email,
                    weeklyGoalHours = dailyHours * 7,
                    preferencesJson = "Exams: $examDatesStr | Daily: $dailyHours hrs"
                )
                val planId = repository.saveStudyPlan(plan).toInt()

                val tasks = plannerService.generateStudyPlan(
                    planId = planId,
                    subjects = subjects,
                    examDatesStr = examDatesStr,
                    dailyHours = dailyHours,
                    preferredStartTime = startTime,
                    difficultTopics = difficultTopics,
                    customPrompt = customPrompt,
                    apiKey = _uiState.value.apiKey
                )

                repository.saveStudyTasks(tasks)

                _uiState.value = _uiState.value.copy(
                    isGenerating = false,
                    statusNotification = "✨ AI has generated your exam study plan with ${tasks.size} sessions!"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isGenerating = false, errorMessage = "Failed to generate plan: ${e.message}")
            }
        }
    }

    fun modifyPlanWithAi(studentModificationPrompt: String) {
        if (studentModificationPrompt.isBlank()) return

        _uiState.value = _uiState.value.copy(isGenerating = true, errorMessage = null)

        viewModelScope.launch {
            try {
                val email = _uiState.value.userEmail.ifBlank { "student@zensathi.edu" }
                var activePlan = _uiState.value.activePlan

                if (activePlan == null) {
                    val newPlan = StudyPlanEntity(userEmail = email, weeklyGoalHours = 20)
                    val planId = repository.saveStudyPlan(newPlan).toInt()
                    activePlan = newPlan.copy(id = planId)
                    _uiState.value = _uiState.value.copy(activePlan = activePlan)
                }

                val currentTasks = if (_uiState.value.allPlanTasks.isNotEmpty()) {
                    _uiState.value.allPlanTasks
                } else if (_uiState.value.todayTasks.isNotEmpty()) {
                    _uiState.value.todayTasks
                } else {
                    // Generate baseline tasks if none exist
                    plannerService.generateStudyPlan(
                        planId = activePlan.id,
                        subjects = listOf("Physics", "Mathematics", "Operating Systems"),
                        examDatesStr = "Upcoming Exams",
                        dailyHours = 4,
                        preferredStartTime = "09:00 AM",
                        difficultTopics = listOf("Mathematics"),
                        customPrompt = studentModificationPrompt,
                        apiKey = _uiState.value.apiKey
                    )
                }

                val updatedTasks = plannerService.modifyPlanWithAi(
                    planId = activePlan.id,
                    existingTasks = currentTasks,
                    studentPrompt = studentModificationPrompt,
                    apiKey = _uiState.value.apiKey
                )

                repository.saveStudyTasks(updatedTasks)

                _uiState.value = _uiState.value.copy(
                    isGenerating = false,
                    statusNotification = "✨ AI re-adjusted your study schedule according to: '$studentModificationPrompt'!"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isGenerating = false, errorMessage = "Failed to modify plan with AI: ${e.message}")
            }
        }
    }

    fun toggleTaskCompletion(taskId: Int, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateStudyTaskCompletion(taskId, isCompleted)
        }
    }

    fun openEditTaskDialog(task: StudyTaskEntity) {
        _uiState.value = _uiState.value.copy(editingTask = task, isEditDialogOpen = true)
    }

    fun openAddTaskDialog() {
        _uiState.value = _uiState.value.copy(isAddTaskDialogOpen = true)
    }

    fun closeDialogs() {
        _uiState.value = _uiState.value.copy(isEditDialogOpen = false, isAddTaskDialogOpen = false, editingTask = null)
    }

    fun updateTask(task: StudyTaskEntity) {
        viewModelScope.launch {
            repository.updateStudyTask(task)
            closeDialogs()
        }
    }

    fun addNewTask(title: String, subject: String, topic: String, startTime: String, endTime: String, duration: Int, difficulty: String) {
        val plan = _uiState.value.activePlan ?: return
        val task = StudyTaskEntity(
            planId = plan.id,
            title = title,
            subjectName = subject,
            topicName = topic,
            scheduledDate = _uiState.value.selectedDate,
            startTime = startTime,
            endTime = endTime,
            durationMinutes = duration,
            difficulty = difficulty
        )
        viewModelScope.launch {
            repository.insertSingleStudyTask(task)
            closeDialogs()
        }
    }

    fun deleteTask(task: StudyTaskEntity) {
        viewModelScope.launch {
            repository.deleteStudyTask(task)
        }
    }

    fun clearNotification() {
        _uiState.value = _uiState.value.copy(statusNotification = null)
    }

    override fun onCleared() {
        super.onCleared()
        tasksJob?.cancel()
        allTasksJob?.cancel()
    }
}
