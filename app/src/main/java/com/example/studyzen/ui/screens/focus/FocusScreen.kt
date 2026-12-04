package com.example.studyzen.ui.screens.focus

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
import com.example.studyzen.data.repository.ZenSathiRepositoryImpl
import com.example.studyzen.ui.components.PomodoroDialTimer
import com.example.studyzen.ui.components.ZenSathiCard
import com.example.studyzen.ui.components.ZenSathiElevatedCard
import com.example.studyzen.ui.components.ZenSathiGradientCard
import com.example.studyzen.ui.components.ZenSathiOutlinedButton
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.theme.Lavender
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.SecondaryMint
import com.example.studyzen.ui.theme.ZenSathiTheme
import com.example.studyzen.ui.viewmodels.FocusMode
import com.example.studyzen.ui.viewmodels.FocusViewModel
import com.example.studyzen.ui.viewmodels.defaultSoundscapes
import com.example.studyzen.ui.viewmodels.defaultSubjects

/**
 * Phase 8 Complete Study Focus and Pomodoro Screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusScreen(
    modifier: Modifier = Modifier,
    viewModel: FocusViewModel? = null
) {
    val context = LocalContext.current
    val effectiveViewModel = remember {
        viewModel ?: run {
            val db = ZenSathiDatabase.getInstance(context)
            val repo = ZenSathiRepositoryImpl(db)
            FocusViewModel(repo)
        }
    }

    val uiState by effectiveViewModel.uiState.collectAsState()
    val sessionsList by effectiveViewModel.studySessionsState.collectAsState()

    val durationPresets = listOf(15, 25, 45, 60)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Focus Mode",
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // MODE SEGMENT SWITCHER ("Start Focus" / "Short Break" / "Long Break")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val modes = listOf(FocusMode.FOCUS, FocusMode.SHORT_BREAK, FocusMode.LONG_BREAK)
                modes.forEach { mode ->
                    val isSelected = uiState.selectedMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) SecondaryMint else Color.Transparent)
                            .clickable { effectiveViewModel.selectMode(mode) }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }

            // TICKED DIAL CIRCULAR TIMER (Matching Reference Image)
            PomodoroDialTimer(
                totalSeconds = uiState.durationMinutes * 60,
                remainingSeconds = uiState.remainingSeconds,
                sessionLabel = uiState.selectedMode.description,
                activeColor = SecondaryMint,
                size = 260.dp
            )

            // TIMING CONTROLS (Start, Pause, Resume, Reset)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!uiState.isRunning) {
                    ZenSathiPrimaryButton(
                        text = "Start Focus (${uiState.durationMinutes} Min)",
                        onClick = { effectiveViewModel.startTimer() },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    if (uiState.isPaused) {
                        ZenSathiPrimaryButton(
                            text = "Resume",
                            onClick = { effectiveViewModel.resumeTimer() },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        ZenSathiOutlinedButton(
                            text = "Pause",
                            onClick = { effectiveViewModel.pauseTimer() },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    ZenSathiOutlinedButton(
                        text = "Reset",
                        onClick = { effectiveViewModel.resetTimer() },
                        borderColor = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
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
                        text = "Awesome focus session on '${uiState.selectedSubject}'. Saved to study records!",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White.copy(alpha = 0.95f)
                        )
                    )
                }
            }

            // SUBJECT & SOUNDSCAPE SELECTORS
            if (!uiState.isRunning) {
                // Subject Selector
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Select Study Subject",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        defaultSubjects.take(3).forEach { subject ->
                            val isSelected = uiState.selectedSubject == subject
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) PrimaryPurple else MaterialTheme.colorScheme.surface)
                                    .clickable { effectiveViewModel.selectSubject(subject) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = subject,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                        }
                    }
                }

                // Custom Duration Presets
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Duration Presets",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        durationPresets.forEach { mins ->
                            val isSelected = uiState.durationMinutes == mins
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) SecondaryMint else MaterialTheme.colorScheme.surface)
                                    .clickable { effectiveViewModel.selectCustomDuration(mins) }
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

                // Ambient Focus Soundscape Selector
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Focus Soundscape",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        defaultSoundscapes.take(3).forEach { sound ->
                            val isSelected = uiState.selectedSoundscape == sound
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Lavender else MaterialTheme.colorScheme.surface)
                                    .clickable { effectiveViewModel.selectSoundscape(sound) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = sound,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // PERSONALIZED LEARNING CARD (Matching Design Image)
            ZenSathiElevatedCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SecondaryMint)
                            .padding(12.dp)
                    ) {
                        Text(text = "✨", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Personalized Learning",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tailored study recommendations powered by AI analyze your focus sessions to create an optimal study rhythm.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }

            // DAILY STUDY HISTORY & ANALYTICS FROM ROOM DB
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Today's Completed Sessions 📚",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (sessionsList.isEmpty()) {
                    ZenSathiCard {
                        Text(
                            text = "No focus sessions logged today yet. Complete your first session above!",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                } else {
                    sessionsList.take(5).forEach { session ->
                        ZenSathiCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = session.subjectName,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = "${session.dateString} • ${session.durationMinutes} Minutes (${session.techniqueUsed})",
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
                                        text = "Saved 🎯",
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
fun FocusScreenPreview() {
    ZenSathiTheme {
        FocusScreen()
    }
}
