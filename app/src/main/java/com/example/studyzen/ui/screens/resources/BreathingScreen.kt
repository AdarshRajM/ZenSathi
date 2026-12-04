package com.example.studyzen.ui.screens.resources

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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.example.studyzen.data.model.BreathingExercise
import com.example.studyzen.data.model.BreathingPhase
import com.example.studyzen.data.model.defaultBreathingExercises
import com.example.studyzen.data.repository.ZenSathiRepositoryImpl
import com.example.studyzen.ui.components.BreathingCircle
import com.example.studyzen.ui.components.ZenSathiCard
import com.example.studyzen.ui.components.ZenSathiElevatedCard
import com.example.studyzen.ui.components.ZenSathiGradientCard
import com.example.studyzen.ui.components.ZenSathiOutlinedButton
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.theme.HighlightYellow
import com.example.studyzen.ui.theme.Lavender
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.SecondaryMint
import com.example.studyzen.ui.theme.ZenSathiTheme
import com.example.studyzen.ui.theme.TextDark
import com.example.studyzen.ui.viewmodels.BreathingViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Complete Phase 7 Breathing & Relaxation Screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreathingScreen(
    modifier: Modifier = Modifier,
    viewModel: BreathingViewModel? = null
) {
    val context = LocalContext.current
    val effectiveViewModel = remember {
        viewModel ?: run {
            val db = ZenSathiDatabase.getInstance(context)
            val repo = ZenSathiRepositoryImpl(db)
            BreathingViewModel(repo, soundPlayer = com.example.studyzen.ui.components.SystemSoundPlayer())
        }
    }

    val uiState by effectiveViewModel.uiState.collectAsState()
    val historyList by effectiveViewModel.historyState.collectAsState()

    val durationOptions = listOf(1, 2, 3, 5, 10)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Mindful Relaxation",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                actions = {
                    // Audio Chime Mute/Unmute Toggle
                    IconButton(onClick = { effectiveViewModel.toggleAudio() }) {
                        Text(
                            text = if (uiState.isAudioMuted) "🔇" else "🔔",
                            fontSize = 20.sp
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Comfort & Safety Notice
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(HighlightYellow.copy(alpha = 0.35f))
                    .padding(12.dp)
            ) {
                Text(
                    text = "🌿 Comfort Guidance: Breathe naturally. If you experience any lightheadedness, pause the exercise and return to comfortable breathing.",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextDark,
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            // MAIN PLAYER VIEW / BREATHING ANIMATION
            ZenSathiElevatedCard {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.selectedExercise.title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple
                        )
                    )
                    Text(
                        text = uiState.selectedExercise.recommendedFor,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Animated Breathing Circle
                    BreathingCircle(
                        phase = uiState.currentPhase,
                        progress = uiState.progress,
                        timeRemainingSeconds = uiState.totalSecondsRemaining,
                        size = 250.dp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Instruction Text
                    Text(
                        text = uiState.currentPhase.instruction,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // CONTROLS (Start, Pause, Resume, Stop)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!uiState.isRunning) {
                            ZenSathiPrimaryButton(
                                text = "Start Session (${uiState.selectedDurationMinutes} Min)",
                                onClick = { effectiveViewModel.startSession() },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            if (uiState.isPaused) {
                                ZenSathiPrimaryButton(
                                    text = "Resume",
                                    onClick = { effectiveViewModel.resumeSession() },
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                ZenSathiOutlinedButton(
                                    text = "Pause",
                                    onClick = { effectiveViewModel.pauseSession() },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            ZenSathiOutlinedButton(
                                text = "Stop",
                                onClick = { effectiveViewModel.stopSession() },
                                borderColor = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Completion Banner
            if (uiState.isCompleted) {
                ZenSathiGradientCard {
                    Text(
                        text = "Session Completed! 🎉",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "You completed ${uiState.selectedDurationMinutes} minutes of ${uiState.selectedExercise.title}. Saved to history!",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White.copy(alpha = 0.95f)
                        )
                    )
                }
            }

            // Duration Selector Chips
            if (!uiState.isRunning) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Select Duration:",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        durationOptions.forEach { mins ->
                            val isSelected = uiState.selectedDurationMinutes == mins
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) PrimaryPurple else MaterialTheme.colorScheme.surface)
                                    .clickable { effectiveViewModel.selectDuration(mins) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = "$mins Min",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                        }
                    }
                }

                // Exercise Selection Cards Grid
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Choose Relaxation Exercise",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    defaultBreathingExercises.forEach { exercise ->
                        val isSelected = uiState.selectedExercise.id == exercise.id
                        ZenSathiCard(
                            containerColor = if (isSelected) PrimaryPurple.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                            onClick = { effectiveViewModel.selectExercise(exercise) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = exercise.icon, fontSize = 32.sp)
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = exercise.title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) PrimaryPurple else MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                    Text(
                                        text = exercise.description,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }

            // Meditation History Section
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Recent Meditation History 📜",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (historyList.isEmpty()) {
                    ZenSathiCard {
                        Text(
                            text = "No completed meditation sessions yet. Complete your first session above!",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                } else {
                    historyList.take(5).forEach { item ->
                        ZenSathiCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = item.sessionTitle,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = "${item.dateString} • ${item.durationMinutes} Minutes",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SecondaryMint.copy(alpha = 0.2f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Completed 🌸",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = SecondaryMint,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BreathingScreenPreview() {
    ZenSathiTheme {
        BreathingScreen()
    }
}
