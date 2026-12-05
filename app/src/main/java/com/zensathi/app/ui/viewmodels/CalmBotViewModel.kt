package com.example.studyzen.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.api.GeminiApiService
import com.example.studyzen.data.api.GeminiResult
import com.example.studyzen.data.api.SyllabusProcessingService
import com.example.studyzen.data.local.entity.FlashcardEntity
import com.example.studyzen.data.local.entity.StudyPlanEntity
import com.example.studyzen.data.local.entity.StudyTaskEntity
import com.example.studyzen.data.local.entity.SyllabusEntity
import com.example.studyzen.data.local.entity.SyllabusTopicEntity
import com.example.studyzen.data.model.FlashcardStatus
import com.example.studyzen.data.model.SyllabusAnalysisData
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MessageSender {
    STUDENT, CALMBOT, SYSTEM
}

data class ChatMessage(
    val id: String = System.currentTimeMillis().toString(),
    val sender: MessageSender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isError: Boolean = false,
    val attachedFileName: String? = null,
    val attachmentType: String? = null,
    val syllabusAnalysis: SyllabusAnalysisData? = null,
    val activeTab: Int = 0, // 0: Explanation, 1: MCQs, 2: Flashcards, 3: Advance Tools
    val currentMcqIndex: Int = 0,
    val selectedMcqAnswer: Int? = null,
    val showMcqExplanation: Boolean = false,
    val mcqScore: Int = 0,
    val mcqAnsweredCount: Int = 0,
    val currentFlashcardIndex: Int = 0,
    val isFlashcardFlipped: Boolean = false,
    val isPlayingPodcast: Boolean = false
)

data class CalmBotUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            sender = MessageSender.CALMBOT,
            text = "Hello! I'm CalmBot 🤖✨, your AI study wellness assistant. You can ask me doubts, attach PDFs, upload question images, or provide your syllabus for instant unit explanations, custom MCQ quizzes, and interactive revision flashcards!"
        )
    ),
    val isGenerating: Boolean = false,
    val apiKey: String = "",
    val isApiKeyConfigured: Boolean = false,
    val showApiKeyDialog: Boolean = false,
    val attachedFileName: String? = null,
    val attachmentType: String? = null,
    val errorMessage: String? = null,
    val userEmail: String = "student@zensathi.edu",
    val snackbarMessage: String? = null
)

class CalmBotViewModel(
    private val apiService: GeminiApiService = GeminiApiService(),
    private val preferencesRepository: UserPreferencesRepository? = null,
    private val repository: ZenSathiRepository? = null,
    private val syllabusProcessingService: SyllabusProcessingService = SyllabusProcessingService()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalmBotUiState())
    val uiState: StateFlow<CalmBotUiState> = _uiState.asStateFlow()

    private var generateJob: Job? = null

    init {
        val providedApiKey = "" // TODO: Inject securely or use BuildConfig
        val defaultApiKey = try {
            val buildConfigClass = Class.forName("com.ZenSathi.app.BuildConfig")
            buildConfigClass.getField("GEMINI_API_KEY").get(null) as? String ?: providedApiKey
        } catch (_: Throwable) { providedApiKey }

        val activeKey = if (defaultApiKey.isNotBlank()) defaultApiKey else providedApiKey
        _uiState.update { it.copy(apiKey = activeKey, isApiKeyConfigured = true) }

        preferencesRepository?.userEmail?.let { flow ->
            viewModelScope.launch {
                flow.collectLatest { email ->
                    if (!email.isNullOrEmpty()) {
                        _uiState.update { state -> state.copy(userEmail = email) }
                    }
                }
            }
        }
    }

    fun attachFile(fileName: String, type: String) {
        _uiState.update { it.copy(attachedFileName = fileName, attachmentType = type) }
    }

    fun removeAttachment() {
        _uiState.update { it.copy(attachedFileName = null, attachmentType = null) }
    }

    fun attachAndSendMessage(fileName: String, type: String, promptText: String = "") {
        val userPrompt = promptText.ifBlank { "Please analyze this uploaded $type ($fileName), explain its contents unit-by-unit, and generate 5 custom practice MCQ questions." }

        val userMessage = ChatMessage(
            sender = MessageSender.STUDENT,
            text = "Uploaded $type ($fileName)",
            attachedFileName = fileName,
            attachmentType = type
        )

        _uiState.update { state ->
            state.copy(
                messages = state.messages + userMessage,
                isGenerating = true,
                errorMessage = null,
                attachedFileName = null,
                attachmentType = null
            )
        }

        generateJob?.cancel()
        generateJob = viewModelScope.launch {
            val analysisData = syllabusProcessingService.analyzeSyllabusWithAi(
                fileName = fileName,
                userPrompt = userPrompt,
                apiKey = _uiState.value.apiKey,
                apiService = apiService
            )

            val botMessage = ChatMessage(
                sender = MessageSender.CALMBOT,
                text = "📄 **AI Syllabus Deep Analysis Complete** for `${analysisData.subjectName}`!\n\n" +
                        "I have read your syllabus PDF ($fileName) and extracted **${analysisData.totalUnits} Units**, **${analysisData.mcqs.size} Custom Practice MCQs**, **${analysisData.flashcards.size} Revision Flashcards**, and an **Exam High-Yield Roadmap**.",
                syllabusAnalysis = analysisData
            )

            _uiState.update { state ->
                state.copy(
                    messages = state.messages + botMessage,
                    isGenerating = false
                )
            }
        }
    }

    fun sendMessage(prompt: String) {
        if (prompt.isBlank() && _uiState.value.attachedFileName == null) return

        val fileName = _uiState.value.attachedFileName
        val fileType = _uiState.value.attachmentType
        val isSyllabusOrPdf = fileType == "PDF" || fileType == "SYLLABUS" ||
                prompt.contains("syllabus", ignoreCase = true) || prompt.contains("pdf", ignoreCase = true)

        val fullPrompt = if (fileName != null) {
            "[Attached $fileType: $fileName]\nStudent Question/Context: ${prompt.trim().ifBlank { "Please analyze this attached $fileType thoroughly." }}"
        } else {
            prompt.trim()
        }

        val userMessage = ChatMessage(
            sender = MessageSender.STUDENT,
            text = prompt.trim().ifBlank { "Uploaded $fileType ($fileName)" },
            attachedFileName = fileName,
            attachmentType = fileType
        )

        _uiState.update { state ->
            state.copy(
                messages = state.messages + userMessage,
                isGenerating = true,
                errorMessage = null,
                attachedFileName = null,
                attachmentType = null
            )
        }

        generateJob?.cancel()
        generateJob = viewModelScope.launch {
            if (isSyllabusOrPdf && fileName != null) {
                // Perform full structured AI syllabus analysis
                val analysisData = syllabusProcessingService.analyzeSyllabusWithAi(
                    fileName = fileName,
                    userPrompt = prompt,
                    apiKey = _uiState.value.apiKey,
                    apiService = apiService
                )

                val botMessage = ChatMessage(
                    sender = MessageSender.CALMBOT,
                    text = "📄 **AI Syllabus Deep Analysis Complete** for `${analysisData.subjectName}`!\n\n" +
                            "I have read your syllabus PDF and extracted **${analysisData.totalUnits} Units**, **${analysisData.mcqs.size} Custom Practice MCQs**, **${analysisData.flashcards.size} Revision Flashcards**, and an **Exam High-Yield Roadmap**.",
                    syllabusAnalysis = analysisData
                )

                _uiState.update { state ->
                    state.copy(
                        messages = state.messages + botMessage,
                        isGenerating = false
                    )
                }
            } else {
                val result = apiService.generateResponse(fullPrompt, _uiState.value.apiKey)

                when (result) {
                    is GeminiResult.Success -> {
                        val botMessage = ChatMessage(
                            sender = MessageSender.CALMBOT,
                            text = result.responseText
                        )
                        _uiState.update { state ->
                            state.copy(
                                messages = state.messages + botMessage,
                                isGenerating = false
                            )
                        }
                    }
                    is GeminiResult.SafetyEmergency -> {
                        val emergencyMessage = ChatMessage(
                            sender = MessageSender.SYSTEM,
                            text = result.emergencyText,
                            isError = true
                        )
                        _uiState.update { state ->
                            state.copy(
                                messages = state.messages + emergencyMessage,
                                isGenerating = false
                            )
                        }
                    }
                    is GeminiResult.Error -> {
                        val fallbackText = getQuickPromptFallback(fullPrompt)
                        val errorMessage = ChatMessage(
                            sender = MessageSender.CALMBOT,
                            text = fallbackText ?: "⚠️ ${result.message}",
                            isError = fallbackText == null
                        )
                        _uiState.update { state ->
                            state.copy(
                                messages = state.messages + errorMessage,
                                isGenerating = false,
                                errorMessage = if (fallbackText == null) result.message else null
                            )
                        }
                    }
                }
            }
        }
    }

    // Card & Tab Controls for Chat Messages
    fun setCardActiveTab(messageId: String, tabIndex: Int) {
        _uiState.update { state ->
            val updated = state.messages.map { msg ->
                if (msg.id == messageId) msg.copy(activeTab = tabIndex) else msg
            }
            state.copy(messages = updated)
        }
    }

    fun selectMcqOption(messageId: String, optionIndex: Int) {
        _uiState.update { state ->
            val updated = state.messages.map { msg ->
                if (msg.id == messageId && msg.syllabusAnalysis != null) {
                    val currentQuestion = msg.syllabusAnalysis.mcqs.getOrNull(msg.currentMcqIndex)
                    val isCorrect = currentQuestion?.correctOptionIndex == optionIndex
                    val newScore = if (isCorrect && msg.selectedMcqAnswer == null) msg.mcqScore + 1 else msg.mcqScore

                    msg.copy(
                        selectedMcqAnswer = optionIndex,
                        showMcqExplanation = true,
                        mcqScore = newScore
                    )
                } else msg
            }
            state.copy(messages = updated)
        }
    }

    fun nextMcqQuestion(messageId: String) {
        _uiState.update { state ->
            val updated = state.messages.map { msg ->
                if (msg.id == messageId && msg.syllabusAnalysis != null) {
                    val totalMcqs = msg.syllabusAnalysis.mcqs.size
                    val nextIndex = (msg.currentMcqIndex + 1) % totalMcqs
                    msg.copy(
                        currentMcqIndex = nextIndex,
                        selectedMcqAnswer = null,
                        showMcqExplanation = false
                    )
                } else msg
            }
            state.copy(messages = updated)
        }
    }

    fun prevMcqQuestion(messageId: String) {
        _uiState.update { state ->
            val updated = state.messages.map { msg ->
                if (msg.id == messageId && msg.syllabusAnalysis != null) {
                    val totalMcqs = msg.syllabusAnalysis.mcqs.size
                    val prevIndex = if (msg.currentMcqIndex > 0) msg.currentMcqIndex - 1 else totalMcqs - 1
                    msg.copy(
                        currentMcqIndex = prevIndex,
                        selectedMcqAnswer = null,
                        showMcqExplanation = false
                    )
                } else msg
            }
            state.copy(messages = updated)
        }
    }

    fun flipFlashcard(messageId: String) {
        _uiState.update { state ->
            val updated = state.messages.map { msg ->
                if (msg.id == messageId) msg.copy(isFlashcardFlipped = !msg.isFlashcardFlipped) else msg
            }
            state.copy(messages = updated)
        }
    }

    fun nextFlashcard(messageId: String) {
        _uiState.update { state ->
            val updated = state.messages.map { msg ->
                if (msg.id == messageId && msg.syllabusAnalysis != null) {
                    val total = msg.syllabusAnalysis.flashcards.size
                    val nextIndex = (msg.currentFlashcardIndex + 1) % total
                    msg.copy(currentFlashcardIndex = nextIndex, isFlashcardFlipped = false)
                } else msg
            }
            state.copy(messages = updated)
        }
    }

    fun prevFlashcard(messageId: String) {
        _uiState.update { state ->
            val updated = state.messages.map { msg ->
                if (msg.id == messageId && msg.syllabusAnalysis != null) {
                    val total = msg.syllabusAnalysis.flashcards.size
                    val prevIndex = if (msg.currentFlashcardIndex > 0) msg.currentFlashcardIndex - 1 else total - 1
                    msg.copy(currentFlashcardIndex = prevIndex, isFlashcardFlipped = false)
                } else msg
            }
            state.copy(messages = updated)
        }
    }

    fun togglePodcastPlayer(messageId: String) {
        _uiState.update { state ->
            val updated = state.messages.map { msg ->
                if (msg.id == messageId) msg.copy(isPlayingPodcast = !msg.isPlayingPodcast) else msg
            }
            state.copy(messages = updated)
        }
    }

    // 1-Tap DB Persistence Integrations
    fun importSyllabusToDatabase(messageId: String) {
        val msg = _uiState.value.messages.find { it.id == messageId }
        val analysis = msg?.syllabusAnalysis ?: return
        val email = _uiState.value.userEmail

        viewModelScope.launch {
            try {
                if (repository != null) {
                    val syllabusEntity = SyllabusEntity(
                        studentEmail = email,
                        institution = "ZenSathi Academic Suite",
                        course = analysis.course,
                        branch = "Computer Science",
                        semester = analysis.semester,
                        subjectName = analysis.subjectName,
                        fileName = msg.attachedFileName ?: "${analysis.subjectName}_Syllabus.pdf"
                    )

                    val topicEntities = analysis.units.flatMap { unit ->
                        unit.keyTopics.map { topicTitle ->
                            SyllabusTopicEntity(
                                syllabusId = 0,
                                unitNumber = unit.unitNumber,
                                unitName = unit.unitName,
                                topicName = topicTitle,
                                subtopics = unit.summary
                            )
                        }
                    }

                    repository.uploadSyllabus(syllabusEntity, topicEntities)

                    // Also save flashcards to DB
                    val flashcardEntities = analysis.flashcards.map {
                        FlashcardEntity(
                            topicId = 1,
                            frontText = it.first,
                            backText = it.second,
                            status = FlashcardStatus.NEW
                        )
                    }
                    repository.saveFlashcards(flashcardEntities)
                }

                // Update UI state
                _uiState.update { state ->
                    val updatedMsgs = state.messages.map { m ->
                        if (m.id == messageId && m.syllabusAnalysis != null) {
                            m.copy(syllabusAnalysis = m.syllabusAnalysis.copy(isImportedToDb = true))
                        } else m
                    }
                    state.copy(
                        messages = updatedMsgs,
                        snackbarMessage = "✅ Successfully imported '${analysis.subjectName}' syllabus, topics, and flashcards to ZenSathi Database!"
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(snackbarMessage = "⚠️ Could not save syllabus to local database: ${e.message}") }
            }
        }
    }

    fun createStudyPlanFromSyllabus(messageId: String) {
        val msg = _uiState.value.messages.find { it.id == messageId }
        val analysis = msg?.syllabusAnalysis ?: return
        val email = _uiState.value.userEmail

        viewModelScope.launch {
            try {
                if (repository != null) {
                    val planEntity = StudyPlanEntity(
                        userEmail = email,
                        weeklyGoalHours = 15,
                        preferencesJson = "Syllabus Plan: ${analysis.subjectName}"
                    )
                    val planId = repository.saveStudyPlan(planEntity).toInt()

                    val now = System.currentTimeMillis()
                    val oneDayMs = 24 * 60 * 60 * 1000L

                    val tasks = analysis.studyRoadmapDays.mapIndexed { index, roadmap ->
                        StudyTaskEntity(
                            planId = planId,
                            title = roadmap.first,
                            subjectName = analysis.subjectName,
                            topicName = roadmap.second,
                            scheduledDate = now + (index * oneDayMs),
                            startTime = "09:00 AM",
                            endTime = "11:00 AM",
                            durationMinutes = 120,
                            difficulty = if (index % 2 == 0) "Hard" else "Normal"
                        )
                    }
                    repository.saveStudyTasks(tasks)
                }

                _uiState.update { state ->
                    val updatedMsgs = state.messages.map { m ->
                        if (m.id == messageId && m.syllabusAnalysis != null) {
                            m.copy(syllabusAnalysis = m.syllabusAnalysis.copy(isPlanCreated = true))
                        } else m
                    }
                    state.copy(
                        messages = updatedMsgs,
                        snackbarMessage = "📅 Created a 5-Day Study Schedule for '${analysis.subjectName}' in your Study Planner!"
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(snackbarMessage = "⚠️ Failed to create study plan: ${e.message}") }
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun cancelGeneration() {
        generateJob?.cancel()
        _uiState.update { state ->
            state.copy(
                isGenerating = false,
                messages = state.messages + ChatMessage(
                    sender = MessageSender.SYSTEM,
                    text = "⏹️ Response generation stopped by student."
                )
            )
        }
    }

    fun clearChatHistory() {
        generateJob?.cancel()
        _uiState.update { state ->
            state.copy(
                messages = listOf(
                    ChatMessage(
                        sender = MessageSender.CALMBOT,
                        text = "Chat history cleared. I'm CalmBot 🤖✨, how can I support your study wellness today?"
                    )
                ),
                isGenerating = false,
                errorMessage = null
            )
        }
    }

    fun saveApiKey(key: String) {
        val trimmed = key.trim()
        _uiState.update {
            it.copy(
                apiKey = trimmed,
                isApiKeyConfigured = trimmed.isNotBlank(),
                showApiKeyDialog = false
            )
        }
    }

    private fun getQuickPromptFallback(prompt: String): String? {
        val lower = prompt.lowercase()
        return when {
            lower.contains("breathing") || lower.contains("breath") -> """
            🧘 **5-Minute Mindful Box Breathing Guide**
            
            Follow this 4-step technique to instantly reduce exam stress and calm your mind:
            
            1. **Inhale (4s)**: Breathe in slowly through your nose.
            2. **Hold (4s)**: Keep air in your lungs calmly.
            3. **Exhale (4s)**: Gently breathe out through your mouth.
            4. **Pause (4s)**: Rest before the next breath.
            
            *Repeat 5 cycles. You can also open ZenSathi's Breathing Tool from the Library tab for an interactive visual timer!*
            """.trimIndent()

            lower.contains("worried") || lower.contains("exam") -> """
            💙 **Exam Anxiety Grounding Steps**
            
            It is completely normal to feel stressed before exams, but remember that you are capable and prepared!
            
            • **Rule of 3**: Focus on 3 key topics per subject instead of trying to read everything at once.
            • **Active Recall**: Use CalmBot's MCQ Quiz or Revision Flashcards to test your knowledge.
            • **Rest**: Take a 10-minute walk or a short nap to let your brain consolidate memories.
            
            *You are doing great! Take one topic at a time.*
            """.trimIndent()

            lower.contains("organize") || lower.contains("subject") -> """
            📅 **3-Step Study Organization Method**
            
            1. **Group by Urgency**: Prioritize subjects with upcoming exams in the next 3-5 days.
            2. **Block High-Yield Hours**: Allocate 2-hour focused blocks in the morning for difficult subjects.
            3. **Auto AI Schedule**: Go to ZenSathi's Study Planner tab to generate an automatic 5-day AI timetable!
            """.trimIndent()

            lower.contains("sleep") -> """
            🌙 **Pre-Exam Sleep & Brain Recovery Tips**
            
            • **No Screen 30m Before Bed**: Put away your phone and review printed notes.
            • **Cool Temperature**: Ensure your bedroom is cool and quiet.
            • **Mind Dump**: Write down remaining doubts on paper so your mind isn't racing.
            
            *Getting 7 hours of sleep improves exam recall by over 30%!*
            """.trimIndent()

            else -> null
        }
    }

    fun openApiKeyDialog() {
        _uiState.update { it.copy(showApiKeyDialog = true) }
    }

    fun closeApiKeyDialog() {
        _uiState.update { it.copy(showApiKeyDialog = false) }
    }
}
