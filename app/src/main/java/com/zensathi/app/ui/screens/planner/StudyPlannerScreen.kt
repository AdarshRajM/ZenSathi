package com.example.studyzen.ui.screens.planner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyzen.data.local.entity.StudyTaskEntity
import com.example.studyzen.ui.components.ZenSathiElevatedCard
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiTextField
import com.example.studyzen.ui.theme.HighlightYellow
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.SecondaryMint
import com.example.studyzen.ui.theme.TextDark
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyPlannerScreen(
    viewModel: StudyPlannerViewModel,
    onNavigateToSetup: () -> Unit,
    onNavigateToPomodoro: () -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val dateFormatter = SimpleDateFormat("EEEE, MMM dd", Locale.getDefault())

    var aiModificationPrompt by remember { mutableStateOf("") }
    val todayMs = getStartOfDay()
    val oneDayMs = 24 * 60 * 60 * 1000L

    var activePomodoroTask by remember { mutableStateOf<StudyTaskEntity?>(null) }
    var showCalmDownBar by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Study Planner 📅") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } },
                actions = {
                    IconButton(onClick = { viewModel.openAddTaskDialog() }) {
                        Text("➕", fontSize = 20.sp)
                    }
                    TextButton(onClick = onNavigateToSetup) {
                        Text("New Plan", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // 7-Day Date Selector Bar (-2 to +5)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items((-2..5).toList()) { offset ->
                    val dateMs = todayMs + (offset * oneDayMs)
                    val isSelected = uiState.selectedDate == dateMs
                    val dayName = when (offset) {
                        0 -> "Today"
                        -1 -> "Yesterday"
                        1 -> "Tomorrow"
                        else -> SimpleDateFormat("E, dd", Locale.getDefault()).format(Date(dateMs))
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) PrimaryPurple else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { viewModel.selectDate(dateMs) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = dayName,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Pre-Exam Mindful Calm Down & Focus Bar
            PreExamMindfulCalmBar(
                isExpanded = showCalmDownBar,
                onToggle = { showCalmDownBar = !showCalmDownBar }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = dateFormatter.format(Date(uiState.selectedDate)),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Status Banner Notification
            uiState.statusNotification?.let { notification ->
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SecondaryMint)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = notification,
                            style = MaterialTheme.typography.labelMedium.copy(color = TextDark, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "✕",
                            modifier = Modifier.clickable { viewModel.clearNotification() }.padding(4.dp),
                            style = MaterialTheme.typography.labelMedium.copy(color = TextDark, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ✨ "Modify Plan with AI" Prompt Input Bar
            if (uiState.activePlan != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(PrimaryPurple.copy(alpha = 0.1f))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "✨ Re-adjust Study Schedule with AI Assistant",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryPurple)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ZenSathiTextField(
                                value = aiModificationPrompt,
                                onValueChange = { aiModificationPrompt = it },
                                label = "",
                                placeholder = "e.g., 'Swap Math to evening', 'I have test tomorrow, focus on Physics'",
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))

                            Button(
                                onClick = {
                                    if (aiModificationPrompt.isNotBlank()) {
                                        viewModel.modifyPlanWithAi(aiModificationPrompt)
                                        aiModificationPrompt = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = HighlightYellow,
                                    contentColor = TextDark
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Text("✨ Ask AI", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (uiState.isGenerating) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("✨ AI is re-adjusting your timetable...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else if (uiState.activePlan == null) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No active AI study plan found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(16.dp))
                        ZenSathiPrimaryButton(text = "✨ Create AI Exam Plan", onClick = onNavigateToSetup)
                    }
                }
            } else if (uiState.todayTasks.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No tasks scheduled for this day.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(12.dp))
                        ZenSathiPrimaryButton(text = "➕ Add Custom Task", onClick = { viewModel.openAddTaskDialog() })
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.todayTasks) { task ->
                        ZenSathiElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = task.isCompleted,
                                    onCheckedChange = { viewModel.toggleTaskCompletion(task.id, it) }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null
                                    )
                                    Text(
                                        text = "${task.subjectName} • ${task.topicName}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.primary)
                                    )
                                    Text(
                                        text = "${task.startTime} - ${task.endTime} (${task.durationMinutes} mins)",
                                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    )
                                    if (task.difficulty == "Hard") {
                                        Text("🔥 Priority Focus Required", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { viewModel.openEditTaskDialog(task) }) {
                                        Text("✏️", fontSize = 16.sp)
                                    }
                                    IconButton(onClick = { viewModel.deleteTask(task) }) {
                                        Text("🗑️", fontSize = 16.sp)
                                    }
                                    if (!task.isCompleted) {
                                        Button(
                                            onClick = { activePomodoroTask = task },
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple, contentColor = Color.White),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text("Start", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Live Task Session & Pomodoro Dialog
    activePomodoroTask?.let { task ->
        LiveTaskPomodoroDialog(
            task = task,
            onDismiss = { activePomodoroTask = null },
            onComplete = {
                viewModel.toggleTaskCompletion(task.id, true)
                activePomodoroTask = null
            }
        )
    }

    // Edit Task Dialog
    if (uiState.isEditDialogOpen && uiState.editingTask != null) {
        EditTaskDialog(
            task = uiState.editingTask!!,
            onDismiss = { viewModel.closeDialogs() },
            onSave = { updated -> viewModel.updateTask(updated) }
        )
    }

    // Add Custom Task Dialog
    if (uiState.isAddTaskDialogOpen) {
        AddTaskDialog(
            onDismiss = { viewModel.closeDialogs() },
            onSave = { title, subject, topic, start, end, duration, difficulty ->
                viewModel.addNewTask(title, subject, topic, start, end, duration, difficulty)
            }
        )
    }
}

/**
 * Pre-Exam Mindful Calm Down & Focus Bar.
 */
@Composable
fun PreExamMindfulCalmBar(
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PrimaryPurple)
            .padding(12.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🧘 ", fontSize = 18.sp)
                    Text(
                        text = "Pre-Exam Mindful Calm Down",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(HighlightYellow)
                        .clickable(onClick = onToggle)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isExpanded) "Hide ▲" else "Start Calm Session ▼",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = TextDark)
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(
                                text = "🧠 Positive Exam Mindset Affirmation:",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = SecondaryMint)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "\"I am well-prepared, focused, and calm. I will solve questions step-by-step and perform at my best!\"",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.White)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "💡 Take 3 deep breaths before starting any study session to lower stress and increase memory retention by 25%.",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.9f))
                    )
                }
            }
        }
    }
}

/**
 * Live Task Session & Pomodoro Dialog with 25-minute countdown timer & 4-7-8 Breathing Guide.
 */
@Composable
fun LiveTaskPomodoroDialog(
    task: StudyTaskEntity,
    onDismiss: () -> Unit,
    onComplete: () -> Unit
) {
    var secondsLeft by remember { mutableIntStateOf(task.durationMinutes * 60) }
    var isTimerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isTimerRunning, secondsLeft) {
        if (isTimerRunning && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    val mins = secondsLeft / 60
    val secs = secondsLeft % 60
    val timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", mins, secs)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("⏱️ Live Study Session", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                Text("${task.subjectName} • ${task.topicName}", style = MaterialTheme.typography.labelSmall.copy(color = PrimaryPurple))
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Pre-Exam Mindset Booster
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(PrimaryPurple.copy(alpha = 0.1f))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "🧘 Pre-Exam Focus: Take 3 deep breaths before studying.",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryPurple),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Giant Digital Timer Display
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(PrimaryPurple)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = timeFormatted,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 42.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isTimerRunning) "🔥 Session Active" else "⏸️ Paused",
                            style = MaterialTheme.typography.labelSmall.copy(color = HighlightYellow)
                        )
                    }
                }

                // Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = { isTimerRunning = !isTimerRunning },
                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryMint, contentColor = TextDark)
                    ) {
                        Text(if (isTimerRunning) "Pause ⏸️" else "Start Session ▶️", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            isTimerRunning = false
                            secondsLeft = task.durationMinutes * 60
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface)
                    ) {
                        Text("Reset 🔄")
                    }
                }
            }
        },
        confirmButton = {
            ZenSathiPrimaryButton(
                text = "✓ Mark Task Complete",
                onClick = onComplete
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun EditTaskDialog(
    task: StudyTaskEntity,
    onDismiss: () -> Unit,
    onSave: (StudyTaskEntity) -> Unit
) {
    var title by remember { mutableStateOf(task.title) }
    var subject by remember { mutableStateOf(task.subjectName) }
    var topic by remember { mutableStateOf(task.topicName) }
    var startTime by remember { mutableStateOf(task.startTime) }
    var endTime by remember { mutableStateOf(task.endTime) }
    var duration by remember { mutableStateOf(task.durationMinutes.toString()) }
    var difficulty by remember { mutableStateOf(task.difficulty) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Study Task", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ZenSathiTextField(value = title, onValueChange = { title = it }, label = "Task Title")
                ZenSathiTextField(value = subject, onValueChange = { subject = it }, label = "Subject Name")
                ZenSathiTextField(value = topic, onValueChange = { topic = it }, label = "Topic / Chapter")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ZenSathiTextField(value = startTime, onValueChange = { startTime = it }, label = "Start Time", modifier = Modifier.weight(1f))
                    ZenSathiTextField(value = endTime, onValueChange = { endTime = it }, label = "End Time", modifier = Modifier.weight(1f))
                }
                ZenSathiTextField(value = duration, onValueChange = { duration = it }, label = "Duration (Minutes)")
            }
        },
        confirmButton = {
            ZenSathiPrimaryButton(
                text = "Save Changes",
                onClick = {
                    onSave(
                        task.copy(
                            title = title,
                            subjectName = subject,
                            topicName = topic,
                            startTime = startTime,
                            endTime = endTime,
                            durationMinutes = duration.toIntOrNull() ?: 90,
                            difficulty = difficulty
                        )
                    )
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, subject: String, topic: String, startTime: String, endTime: String, duration: Int, difficulty: String) -> Unit
) {
    var title by remember { mutableStateOf("Custom Study Session") }
    var subject by remember { mutableStateOf("Physics") }
    var topic by remember { mutableStateOf("Formula Revision") }
    var startTime by remember { mutableStateOf("04:00 PM") }
    var endTime by remember { mutableStateOf("05:30 PM") }
    var duration by remember { mutableStateOf("90") }
    var difficulty by remember { mutableStateOf("Normal") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("➕ Add Custom Study Task", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ZenSathiTextField(value = title, onValueChange = { title = it }, label = "Task Title")
                ZenSathiTextField(value = subject, onValueChange = { subject = it }, label = "Subject Name")
                ZenSathiTextField(value = topic, onValueChange = { topic = it }, label = "Topic / Chapter")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ZenSathiTextField(value = startTime, onValueChange = { startTime = it }, label = "Start Time", modifier = Modifier.weight(1f))
                    ZenSathiTextField(value = endTime, onValueChange = { endTime = it }, label = "End Time", modifier = Modifier.weight(1f))
                }
                ZenSathiTextField(value = duration, onValueChange = { duration = it }, label = "Duration (Minutes)")
            }
        },
        confirmButton = {
            ZenSathiPrimaryButton(
                text = "Add Task",
                onClick = {
                    onSave(title, subject, topic, startTime, endTime, duration.toIntOrNull() ?: 90, difficulty)
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
