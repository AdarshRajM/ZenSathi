package com.example.studyzen.ui.screens.exams

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyzen.data.local.database.ZenSathiDatabase
import com.example.studyzen.data.local.entity.ExamEntity
import com.example.studyzen.data.repository.ZenSathiRepositoryImpl
import com.example.studyzen.ui.components.ExamCalendarView
import com.example.studyzen.ui.components.ExamCountdownCard
import com.example.studyzen.ui.components.ExamDetailCard
import com.example.studyzen.ui.components.ZenSathiCard
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiTextField
import com.example.studyzen.ui.theme.HighlightYellow
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.SecondaryMint
import com.example.studyzen.ui.theme.TextDark
import com.example.studyzen.ui.theme.ZenSathiTheme
import com.example.studyzen.ui.viewmodels.ExamViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Exam Planner & Countdown Screen with Audio Alert Tones, Live Urgency Banners, and AI Motivation Dialog.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamScreen(
    modifier: Modifier = Modifier,
    viewModel: ExamViewModel? = null
) {
    val context = LocalContext.current
    val effectiveViewModel = remember {
        viewModel ?: run {
            val db = ZenSathiDatabase.getInstance(context)
            val repo = ZenSathiRepositoryImpl(db)
            ExamViewModel(repo)
        }
    }

    val uiState by effectiveViewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Exam Countdown",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SecondaryMint)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "🔔 Live Alert",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextDark,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { effectiveViewModel.triggerExamAlertSound() }) {
                        Text(text = "🔔", fontSize = 20.sp)
                    }
                    IconButton(onClick = { effectiveViewModel.openAddDialog() }) {
                        Text(text = "➕", fontSize = 22.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Segmented Tab Switcher (Upcoming / Complete / Calendar)
            TabRow(
                selectedTabIndex = uiState.selectedTab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = PrimaryPurple,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[uiState.selectedTab]),
                        color = PrimaryPurple
                    )
                }
            ) {
                Tab(
                    selected = uiState.selectedTab == 0,
                    onClick = { effectiveViewModel.selectTab(0) },
                    text = { Text("Upcoming (${uiState.upcomingExams.size})", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = uiState.selectedTab == 1,
                    onClick = { effectiveViewModel.selectTab(1) },
                    text = { Text("Complete (${uiState.completedExams.size})", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = uiState.selectedTab == 2,
                    onClick = { effectiveViewModel.selectTab(2) },
                    text = { Text("Calendar", fontWeight = FontWeight.Bold) }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Live Exam Urgency & Motivation Alert Banner
                if (uiState.upcomingExams.isNotEmpty()) {
                    ExamUrgencyMotivationBanner(
                        nearestExam = uiState.upcomingExams.first(),
                        viewModel = effectiveViewModel
                    )
                }

                when (uiState.selectedTab) {
                    0 -> UpcomingExamsContent(uiState = uiState, viewModel = effectiveViewModel)
                    1 -> CompletedExamsContent(uiState = uiState, viewModel = effectiveViewModel)
                    2 -> ExamCalendarView(
                        exams = uiState.allExams,
                        onExamSelected = { exam -> effectiveViewModel.selectExam(exam) }
                    )
                }
            }
        }
    }

    // Add / Edit Exam Dialog
    if (uiState.isAddDialogOpen) {
        AddEditExamDialog(
            editingExam = uiState.editingExam,
            onDismiss = { effectiveViewModel.closeDialog() },
            onSave = { subject, topic, timestamp, dateStr, timeStr, prep, grade, notes, colorHex ->
                effectiveViewModel.saveExam(subject, topic, timestamp, dateStr, timeStr, prep, grade, notes, colorHex)
            }
        )
    }

    // Student Preparation Check & AI Motivation Dialog
    if (uiState.showPrepDialog && uiState.prepExam != null) {
        PrepCheckMotivationDialog(
            exam = uiState.prepExam!!,
            uiState = uiState,
            viewModel = effectiveViewModel,
            onDismiss = { effectiveViewModel.closePrepDialog() }
        )
    }
}

@Composable
private fun ExamUrgencyMotivationBanner(
    nearestExam: ExamEntity,
    viewModel: ExamViewModel
) {
    val remainingMs = (nearestExam.examDateTimestamp - System.currentTimeMillis()).coerceAtLeast(0L)
    val hoursLeft = remainingMs / (1000 * 60 * 60)

    val (bannerBg, alertBadge, alertMsg) = when {
        hoursLeft < 24 -> Triple(
            MaterialTheme.colorScheme.error,
            "🚨 CRITICAL EXAM ALERT (< 24 HRS)",
            "Exam is tomorrow! Put away distractions, start revising Unit 1 & high-yield MCQs NOW!"
        )
        hoursLeft < 72 -> Triple(
            HighlightYellow,
            "⚡ WARNING EXAM ALERT (< 3 DAYS)",
            "3 Days left for ${nearestExam.subject}! Solve 10-Mark predicted questions & practice flashcards now."
        )
        else -> Triple(
            PrimaryPurple,
            "📚 STUDY REMINDER & COUNTDOWN",
            "Keep up your study momentum for ${nearestExam.subject}! Target: Grade ${nearestExam.targetGrade}."
        )
    }

    val textColor = if (hoursLeft in 24..71) TextDark else Color.White

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bannerBg)
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = alertBadge,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = textColor)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.25f))
                        .clickable { viewModel.triggerExamAlertSound() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("🔔 Test Tone", style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.Bold))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = alertMsg,
                style = MaterialTheme.typography.bodyMedium.copy(color = textColor, fontWeight = FontWeight.Medium, lineHeight = 18.sp)
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(SecondaryMint)
                        .clickable { viewModel.openPrepCheckDialog(nearestExam) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "🎯 Check Prep & Get AI Motivation",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextDark, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun UpcomingExamsContent(
    uiState: com.example.studyzen.ui.viewmodels.ExamUiState,
    viewModel: ExamViewModel
) {
    if (uiState.upcomingExams.isEmpty()) {
        ZenSathiCard {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Text(text = "📅 No Upcoming Exams", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tap the '+' button at top right to schedule an upcoming exam and track live countdowns!",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        // Detailed Inspector View for Selected Exam
        uiState.selectedExam?.let { selected ->
            ExamDetailCard(
                exam = selected,
                onEdit = { viewModel.openEditDialog(selected) },
                onDelete = { viewModel.deleteExam(selected) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // List of Colorful Subject Cards
        uiState.upcomingExams.forEach { exam ->
            Column(modifier = Modifier.fillMaxWidth()) {
                ExamCountdownCard(
                    exam = exam,
                    onClick = { viewModel.selectExam(exam) }
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { viewModel.openPrepCheckDialog(exam) }) {
                        Text("🔔 Check Prep Alert & Motivation", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun CompletedExamsContent(
    uiState: com.example.studyzen.ui.viewmodels.ExamUiState,
    viewModel: ExamViewModel
) {
    if (uiState.completedExams.isEmpty()) {
        ZenSathiCard {
            Text(
                text = "No completed exams yet.",
                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }
    } else {
        uiState.completedExams.forEach { exam ->
            ZenSathiCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "✓ ${exam.subject}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text(text = "${exam.topic} • Completed on ${exam.examDateString}", style = MaterialTheme.typography.labelSmall)
                    }
                    TextButton(onClick = { viewModel.deleteExam(exam) }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun PrepCheckMotivationDialog(
    exam: ExamEntity,
    uiState: com.example.studyzen.ui.viewmodels.ExamUiState,
    viewModel: ExamViewModel,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🔔 Exam Alert & Prep Check", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Exam: ${exam.subject} (${exam.topic})\nDate: ${exam.examDateString} @ ${exam.timeString}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryPurple)
                )

                Text(
                    text = "How prepared are you right now?",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = { viewModel.submitPrepCheck("READY") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (uiState.selectedPrepStatus == "READY") SecondaryMint else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = TextDark
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("🟢 100% Ready", fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                    Button(
                        onClick = { viewModel.submitPrepCheck("REVISION") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (uiState.selectedPrepStatus == "REVISION") HighlightYellow else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = TextDark
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("🟡 Revision", fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                    Button(
                        onClick = { viewModel.submitPrepCheck("STRESSED") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (uiState.selectedPrepStatus == "STRESSED") MaterialTheme.colorScheme.error.copy(alpha = 0.8f) else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("🔴 Stressed", fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(PrimaryPurple.copy(alpha = 0.12f))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "🤖 CalmBot AI Motivation & Study Command:",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryPurple)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = uiState.motivationAdvice,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { viewModel.triggerExamAlertSound() }) {
                        Text("🔊 Play Alert Tone")
                    }
                }
            }
        },
        confirmButton = {
            ZenSathiPrimaryButton(
                text = "📚 Start Studying Now",
                onClick = onDismiss
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun AddEditExamDialog(
    editingExam: ExamEntity?,
    onDismiss: () -> Unit,
    onSave: (
        subject: String,
        topic: String,
        examDateTimestamp: Long,
        examDateString: String,
        timeString: String,
        prepProgressPercentage: Int,
        targetGrade: String,
        notes: String,
        accentColorHex: String
    ) -> Unit
) {
    var subject by remember { mutableStateOf(editingExam?.subject ?: "Mathematics") }
    var topic by remember { mutableStateOf(editingExam?.topic ?: "Algebra") }
    var daysFromNow by remember { mutableFloatStateOf(7f) }
    var prepProgress by remember { mutableFloatStateOf((editingExam?.prepProgressPercentage ?: 50).toFloat()) }
    var targetGrade by remember { mutableStateOf(editingExam?.targetGrade ?: "A*") }
    var notes by remember { mutableStateOf(editingExam?.notes ?: "") }

    val subjectColors = listOf("#E91E63", "#00C853", "#9C27B0", "#2979FF", "#FF9100", "#212121")
    var selectedColorHex by remember { mutableStateOf(editingExam?.accentColorHex ?: subjectColors[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (editingExam != null) "Edit Exam" else "Schedule New Exam",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ZenSathiTextField(value = subject, onValueChange = { subject = it }, label = "Subject Name", placeholder = "Mathematics")
                ZenSathiTextField(value = topic, onValueChange = { topic = it }, label = "Paper / Topic", placeholder = "Algebra / Paper 1")

                Text(text = "Exam Countdown: ${daysFromNow.toInt()} Days From Today", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                Slider(value = daysFromNow, onValueChange = { daysFromNow = it }, valueRange = 1f..180f, colors = SliderDefaults.colors(thumbColor = PrimaryPurple, activeTrackColor = PrimaryPurple))

                Text(text = "Preparation Progress: ${prepProgress.toInt()}%", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                Slider(value = prepProgress, onValueChange = { prepProgress = it }, valueRange = 0f..100f, colors = SliderDefaults.colors(thumbColor = SecondaryMint, activeTrackColor = SecondaryMint))

                ZenSathiTextField(value = targetGrade, onValueChange = { targetGrade = it }, label = "Target Grade", placeholder = "A*")
                ZenSathiTextField(value = notes, onValueChange = { notes = it }, label = "Notes / Topics to Cover", placeholder = "Formula sheet...")
            }
        },
        confirmButton = {
            ZenSathiPrimaryButton(
                text = if (editingExam != null) "Update" else "Save Exam",
                onClick = {
                    val cal = Calendar.getInstance()
                    cal.add(Calendar.DAY_OF_MONTH, daysFromNow.toInt())
                    val timestamp = cal.timeInMillis
                    val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(cal.time)

                    onSave(
                        subject,
                        topic,
                        timestamp,
                        dateStr,
                        "14:00",
                        prepProgress.toInt(),
                        targetGrade,
                        notes,
                        selectedColorHex
                    )
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun ExamScreenPreview() {
    ZenSathiTheme {
        ExamScreen()
    }
}
