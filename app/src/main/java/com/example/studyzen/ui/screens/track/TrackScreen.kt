package com.example.studyzen.ui.screens.track

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.studyzen.data.local.entity.MoodEntity
import com.example.studyzen.data.local.entity.StressEntity
import com.example.studyzen.data.repository.ZenSathiRepositoryImpl
import com.example.studyzen.ui.components.EnergyLevelsChart
import com.example.studyzen.ui.components.MoodTrendChart
import com.example.studyzen.ui.components.StressTrendChart
import com.example.studyzen.ui.components.ZenSathiCard
import com.example.studyzen.ui.components.ZenSathiElevatedCard
import com.example.studyzen.ui.components.ZenSathiGradientCard
import com.example.studyzen.ui.components.ZenSathiOutlinedButton
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiTextField
import com.example.studyzen.ui.theme.HighlightYellow
import com.example.studyzen.ui.theme.Lavender
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.SecondaryMint
import com.example.studyzen.ui.theme.ZenSathiTheme
import com.example.studyzen.ui.theme.TextDark
import com.example.studyzen.ui.viewmodels.WellnessViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MoodOption(val name: String, val emoji: String, val rating: Int)

val moodOptions = listOf(
    MoodOption("Happy", "😊", 5),
    MoodOption("Good", "🙂", 4),
    MoodOption("Neutral", "😐", 3),
    MoodOption("Anxious", "😰", 2),
    MoodOption("Sad", "😔", 2),
    MoodOption("Overwhelmed", "😫", 1)
)

val moodReasons = listOf("Exams", "Homework", "Sleep", "Relationships", "Personal", "Health")

/**
 * Phase 6: Complete Mood Tracker, Stress Assessment, and Analytics Screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackScreen(
    modifier: Modifier = Modifier,
    viewModel: WellnessViewModel? = null
) {
    val context = LocalContext.current
    val effectiveViewModel = remember {
        viewModel ?: run {
            val db = ZenSathiDatabase.getInstance(context)
            val repo = ZenSathiRepositoryImpl(db)
            WellnessViewModel(repo)
        }
    }

    val uiState by effectiveViewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Mood, 1: Stress, 2: Analytics

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Mood & Stress Center",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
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
            // Section Tabs (Mood Tracker, Stress Assessment, Analytics)
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = PrimaryPurple,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = PrimaryPurple
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Mood Tracker", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Stress Self-Test", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Analytics", fontWeight = FontWeight.Bold) }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                when (selectedTab) {
                    0 -> MoodTrackerTabContent(uiState = uiState, viewModel = effectiveViewModel)
                    1 -> StressAssessmentTabContent(viewModel = effectiveViewModel)
                    2 -> AnalyticsTabContent(uiState = uiState)
                }
            }
        }
    }
}

// ----------------------------------------------------
// PART A: MOOD TRACKER TAB CONTENT
// ----------------------------------------------------
@Composable
private fun MoodTrackerTabContent(
    uiState: com.example.studyzen.ui.viewmodels.WellnessUiState,
    viewModel: WellnessViewModel
) {
    var selectedMoodOption by remember { mutableStateOf<MoodOption?>(null) }
    var stressLevel by remember { mutableFloatStateOf(5f) }
    var energyLevel by remember { mutableFloatStateOf(5f) }
    var selectedReason by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var timeframeFilter by remember { mutableStateOf("Weekly") } // Daily, Weekly, Monthly

    // Part A: Mood Options Grid
    ZenSathiCard {
        Text(
            text = "Record Daily Mood 🌸",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            moodOptions.forEach { option ->
                val isSelected = selectedMoodOption == option
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) PrimaryPurple else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { selectedMoodOption = option }
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = option.emoji, fontSize = 24.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = option.name,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Stress Level Slider (1 to 10)
        Text(
            text = "Stress Level: ${stressLevel.toInt()} / 10",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
        )
        Slider(
            value = stressLevel,
            onValueChange = { stressLevel = it },
            valueRange = 1f..10f,
            steps = 8,
            colors = SliderDefaults.colors(
                thumbColor = PrimaryPurple,
                activeTrackColor = PrimaryPurple
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Energy Level Slider (1 to 10)
        Text(
            text = "Energy Level: ${energyLevel.toInt()} / 10",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
        )
        Slider(
            value = energyLevel,
            onValueChange = { energyLevel = it },
            valueRange = 1f..10f,
            steps = 8,
            colors = SliderDefaults.colors(
                thumbColor = SecondaryMint,
                activeTrackColor = SecondaryMint
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Reason Selector Chips
        Text(
            text = "Reason for Mood:",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            moodReasons.take(3).forEach { reason ->
                val isSelected = selectedReason == reason
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) Lavender else MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { selectedReason = reason }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = reason,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) TextDark else MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Note Input
        ZenSathiTextField(
            value = note,
            onValueChange = { note = it },
            label = "Personal Note (Optional)",
            placeholder = "Add reflections..."
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Log Button with Duplicate Prevention Check
        ZenSathiPrimaryButton(
            text = "Log Mood Check-in",
            enabled = selectedMoodOption != null,
            onClick = {
                selectedMoodOption?.let { mood ->
                    viewModel.logMood(
                        moodType = mood.name,
                        rating = mood.rating,
                        note = if (selectedReason.isNotEmpty()) "[$selectedReason] $note" else note
                    )
                    selectedMoodOption = null
                    note = ""
                }
            }
        )
    }

    // Part A: Mood History Section (Daily, Weekly, Monthly Filter)
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mood History",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Daily", "Weekly", "Monthly").forEach { filter ->
                    val isSelected = timeframeFilter == filter
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) PrimaryPurple else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { timeframeFilter = filter }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = filter,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.moodList.isEmpty()) {
            ZenSathiCard {
                Text(
                    text = "No mood entries logged yet.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        } else {
            uiState.moodList.take(5).forEach { mood ->
                MoodEntryCard(mood = mood, onDelete = { viewModel.deleteMood(mood) })
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun MoodEntryCard(
    mood: MoodEntity,
    onDelete: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    val formattedTime = dateFormat.format(Date(mood.timestamp))

    val emoji = moodOptions.find { it.name == mood.moodType }?.emoji ?: "🌸"

    ZenSathiElevatedCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = emoji, fontSize = 28.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = mood.moodType,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    if (mood.note.isNotEmpty()) {
                        Text(
                            text = mood.note,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            // Privacy Delete Action
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f))
                    .clickable(onClick = onDelete)
                    .padding(8.dp)
            ) {
                Text(
                    text = "🗑️",
                    fontSize = 14.sp
                )
            }
        }
    }
}

// ----------------------------------------------------
// PART B: STRESS ASSESSMENT QUESTIONNAIRE & RANGES
// ----------------------------------------------------
@Composable
private fun StressAssessmentTabContent(
    viewModel: WellnessViewModel
) {
    var examAnxiety by remember { mutableFloatStateOf(1f) }
    var academicPressure by remember { mutableFloatStateOf(1f) }
    var concentration by remember { mutableFloatStateOf(1f) }
    var sleepQuality by remember { mutableFloatStateOf(1f) }
    var mentalExhaustion by remember { mutableFloatStateOf(1f) }
    var studyWorkload by remember { mutableFloatStateOf(1f) }
    var assessmentSubmitted by remember { mutableStateOf(false) }

    val totalScore = (examAnxiety + academicPressure + concentration + sleepQuality + mentalExhaustion + studyWorkload).toInt()

    val (rangeTitle, wellnessSuggestion) = when {
        totalScore <= 12 -> Pair(
            "Lower Stress Range 🌿",
            "Your stress levels are well balanced! Maintain your healthy study-life habits."
        )
        totalScore <= 21 -> Pair(
            "Moderate Stress Range ⚖️",
            "You are experiencing moderate academic pressure. Incorporate 10-minute breathing breaks into your study routine."
        )
        else -> Pair(
            "Higher Stress Range 🚨",
            "Your stress level is elevated. Consider taking a rest day, practicing deep relaxation, or speaking with a school counselor."
        )
    }

    // Medical Disclaimer Notice
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(HighlightYellow.copy(alpha = 0.4f))
            .padding(12.dp)
    ) {
        Text(
            text = "ℹ️ Notice: This self-reflection tool is for personal mindfulness self-awareness only and is not a medical diagnosis.",
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextDark,
                fontWeight = FontWeight.SemiBold
            )
        )
    }

    ZenSathiCard {
        Text(
            text = "Self-Reflection Stress Questionnaire",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(modifier = Modifier.height(14.dp))

        QuestionSlider("Exam Anxiety Level", examAnxiety) { examAnxiety = it }
        QuestionSlider("Academic Pressure", academicPressure) { academicPressure = it }
        QuestionSlider("Concentration Difficulty", concentration) { concentration = it }
        QuestionSlider("Sleep Quality Issues", sleepQuality) { sleepQuality = it }
        QuestionSlider("Mental Exhaustion", mentalExhaustion) { mentalExhaustion = it }
        QuestionSlider("Heavy Study Workload", studyWorkload) { studyWorkload = it }

        Spacer(modifier = Modifier.height(16.dp))

        ZenSathiPrimaryButton(
            text = "Calculate Indicative Stress Score",
            onClick = {
                assessmentSubmitted = true
                viewModel.logStress(
                    stressPercentage = ((30 - totalScore) / 24f * 100).toInt().coerceIn(10, 95),
                    status = rangeTitle,
                    triggers = "Self-Assessment (Score: $totalScore)"
                )
            }
        )
    }

    if (assessmentSubmitted) {
        ZenSathiGradientCard {
            Text(
                text = "Assessment Result: $totalScore / 30",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Status: $rangeTitle",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Wellness Suggestion:\n$wellnessSuggestion",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White.copy(alpha = 0.95f)
                )
            )
        }
    }
}

@Composable
private fun QuestionSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "${value.toInt()} / 5",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 1f..5f,
            steps = 3,
            colors = SliderDefaults.colors(
                thumbColor = PrimaryPurple,
                activeTrackColor = PrimaryPurple
            )
        )
    }
}

// ----------------------------------------------------
// PART C: ANALYTICS TAB CONTENT
// ----------------------------------------------------
@Composable
private fun AnalyticsTabContent(
    uiState: com.example.studyzen.ui.viewmodels.WellnessUiState
) {
    // Mood History Chart
    ZenSathiCard {
        MoodTrendChart(moodList = uiState.moodList)
    }

    // Stress Trend Wave Chart
    ZenSathiCard {
        StressTrendChart(stressList = uiState.stressList)
    }

    // Energy Levels Chart
    ZenSathiCard {
        EnergyLevelsChart(moodList = uiState.moodList)
    }

    // Weekly Comparison Stats Card
    ZenSathiElevatedCard {
        Text(
            text = "Weekly Wellness Summary",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "Total Logs", style = MaterialTheme.typography.labelMedium)
                Text(
                    text = "${uiState.moodList.size}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "Avg Mood", style = MaterialTheme.typography.labelMedium)
                val avgMood = if (uiState.moodList.isNotEmpty()) {
                    String.format(Locale.getDefault(), "%.1f", uiState.moodList.map { it.rating }.average())
                } else "N/A"
                Text(
                    text = "$avgMood / 5",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = SecondaryMint
                    )
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "Meditation", style = MaterialTheme.typography.labelMedium)
                val totalMeditation = uiState.meditationList.sumOf { it.durationMinutes }
                Text(
                    text = "$totalMeditation mins",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Lavender
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TrackScreenPreview() {
    ZenSathiTheme {
        TrackScreen()
    }
}
