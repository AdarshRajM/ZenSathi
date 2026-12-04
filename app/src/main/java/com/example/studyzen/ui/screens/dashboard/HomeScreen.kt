package com.example.studyzen.ui.screens.dashboard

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.ui.components.MindfulBrainGraphic
import com.example.studyzen.ui.components.StudentAvatar
import com.example.studyzen.ui.components.ZenSathiCard
import com.example.studyzen.ui.components.ZenSathiElevatedCard
import com.example.studyzen.ui.components.ZenSathiGradientCard
import com.example.studyzen.ui.components.ZenSathiLogo
import com.example.studyzen.ui.theme.HighlightYellow
import com.example.studyzen.ui.theme.Lavender
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.SecondaryMint
import com.example.studyzen.ui.theme.ZenSathiTheme
import com.example.studyzen.ui.theme.TextDark
import kotlinx.coroutines.launch

/**
 * Main ZenSathi Home Dashboard matching design specification and 12-item requirements.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeDashboardViewModel,
    onNavigateToTab: (String) -> Unit = {},
    onNavigateToExams: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val moods = listOf("😄 Calm", "😊 Happy", "😐 Neutral", "😔 Stressed", "😴 Tired")

    fun showNotice(message: String) {
        coroutineScope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ZenSathiLogo(
                                logoSize = 36.dp,
                                showText = false,
                                showTagline = false
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "ZenSathi",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                )
                                Text(
                                    text = uiState.currentDate, // Item 2: Current Date
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }

                        // Item 3: Student Profile Avatar
                        StudentAvatar(
                            name = uiState.userName,
                            size = 40.dp
                        )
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Item 1: Personalized Greeting Banner
            Column {
                Text(
                    text = "Hello, ${uiState.userName} 👋",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 28.sp
                    )
                )
                Text(
                    text = "How are you feeling today?",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            // Item 4: Today's Mood Check-in Card
            ZenSathiElevatedCard {
                Text(
                    text = "Today's Mood Check-in 🌸",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (uiState.todayMood == null) {
                    Text(
                        text = "No mood recorded today. Tap below to check in:",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                } else {
                    Text(
                        text = "Recorded Mood: ${uiState.todayMood}",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    moods.forEach { mood ->
                        val isSelected = uiState.todayMood == mood
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) PrimaryPurple else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { viewModel.recordMood(mood) }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mood.split(" ")[0],
                                fontSize = 20.sp
                            )
                        }
                    }
                }
            }

            // Items 5 & 7: Mindful Brain & Status Summary Section (Matching Design Image)
            ZenSathiGradientCard(
                gradient = androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(
                        PrimaryPurple,
                        Lavender,
                        SecondaryMint.copy(alpha = 0.8f)
                    )
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mindful Focus & State",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Item 5: Current Stress Summary
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Stress Level",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White)
                                )
                                Text(
                                    text = "Status: ${uiState.stressStatus} (${uiState.stressPercentage}%)",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Item 7: Daily Study Progress
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Goal Progress",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White)
                                )
                                Text(
                                    text = "Status: ${uiState.goalProgressPercentage}% (${uiState.focusMinutesToday} mins Focus)",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                            }
                        }
                    }

                    MindfulBrainGraphic(size = 110.dp)
                }
            }

            // Item 6: Upcoming Exam Countdown Card (Empty State for New Users per spec)
            ZenSathiCard(
                modifier = Modifier.clickable { onNavigateToExams() }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Upcoming Exams 📅",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(PrimaryPurple.copy(alpha = 0.15f))
                            .clickable { onNavigateToExams() }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "+ Add Exam",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = PrimaryPurple,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (uiState.upcomingExams.isEmpty()) {
                    Text(
                        text = "No upcoming exams set yet. Tap '+ Add Exam' to set your study countdowns!",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                } else {
                    uiState.upcomingExams.forEach { exam ->
                        Text(
                            text = "📚 ${exam.subject} — ${exam.daysRemaining} days remaining (${exam.dateString})",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }

            // Item 8: Wellness Activity Summary
            ZenSathiElevatedCard {
                Text(
                    text = "Today's Wellness Activity",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🧘 Meditation", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = "${uiState.meditationMinutesToday} mins",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = PrimaryPurple
                            )
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "⏱️ Focus Time", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = "${uiState.focusMinutesToday} mins",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = SecondaryMint
                            )
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🫁 Breathing", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = "${uiState.breathingSessionsToday} session",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Lavender
                            )
                        )
                    }
                }
            }

            // Item 9: Quick Action Cards (6 Actions specified)
            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionTile(
                        icon = "🌸",
                        title = "Check My Mood",
                        color = PrimaryPurple.copy(alpha = 0.15f),
                        onClick = { onNavigateToTab("track") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        icon = "🫁",
                        title = "Start Breathing",
                        color = SecondaryMint.copy(alpha = 0.15f),
                        onClick = { onNavigateToTab("breathing") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionTile(
                        icon = "⏱️",
                        title = "Start Focus Timer",
                        color = Lavender.copy(alpha = 0.25f),
                        onClick = { onNavigateToTab("focus") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        icon = "📅",
                        title = "View My Exams",
                        color = HighlightYellow.copy(alpha = 0.4f),
                        onClick = { onNavigateToExams() },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionTile(
                        icon = "📚",
                        title = "Learning Library",
                        color = PrimaryPurple.copy(alpha = 0.15f),
                        onClick = { onNavigateToTab("resources") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        icon = "🗓️",
                        title = "Study Planner",
                        color = HighlightYellow.copy(alpha = 0.4f),
                        onClick = { onNavigateToTab("planner") },
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionTile(
                        icon = "💡",
                        title = "AI Doubt Solver",
                        color = PrimaryPurple.copy(alpha = 0.2f),
                        onClick = { onNavigateToTab("doubts") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        icon = "🏅",
                        title = "Achievements",
                        color = SecondaryMint.copy(alpha = 0.25f),
                        onClick = { onNavigateToTab("achievements") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        icon = "📝",
                        title = "Assessments",
                        color = Lavender.copy(alpha = 0.25f),
                        onClick = { onNavigateToTab("assessments") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Item 10: Motivational Quote Card
            ZenSathiCard(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = "💡 Daily Mindfulness Insight",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = PrimaryPurple,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "\"${uiState.motivationalQuote}\"",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Text(
                    text = "— ${uiState.quoteAuthor}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.align(Alignment.End)
                )
            }

            // Item 11: Suggested Breathing Exercise
            ZenSathiElevatedCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Suggested Breathing Exercise 🫁",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${uiState.suggestedBreathingName} • ${uiState.suggestedBreathingDuration}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(SecondaryMint)
                            .clickable { onNavigateToTab("breathing") }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Start",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            // Item 12: Wellness Reminder Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(HighlightYellow.copy(alpha = 0.35f))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🔔 ", fontSize = 20.sp)
                    Text(
                        text = uiState.wellnessReminder,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextDark,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: String,
    title: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color)
            .clickable(onClick = onClick)
            .padding(16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = icon, fontSize = 22.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    val context = LocalContext.current
    val repository = remember { UserPreferencesRepository(context) }
    val viewModel = remember { HomeDashboardViewModel(repository) }
    ZenSathiTheme {
        HomeScreen(viewModel = viewModel)
    }
}
