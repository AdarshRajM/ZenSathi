package com.example.studyzen.ui.screens.profile

import androidx.compose.foundation.background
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.ui.components.StudentAvatar
import com.example.studyzen.ui.components.ZenSathiCard
import com.example.studyzen.ui.components.ZenSathiOutlinedButton
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.theme.HighlightYellow
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.SecondaryMint
import com.example.studyzen.ui.theme.TextDark
import com.example.studyzen.util.ZenSathiNotificationManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    onNavigateToPrivacy: () -> Unit = {},
    onNavigateToMentorship: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val preferencesRepository = remember { UserPreferencesRepository(context) }
    val notificationManager = remember { ZenSathiNotificationManager(context) }
    val coroutineScope = rememberCoroutineScope()

    val userName by preferencesRepository.userName.collectAsState(initial = "Student")
    val userEmail by preferencesRepository.userEmail.collectAsState(initial = "student@zensathi.app")
    val isGuestMode by preferencesRepository.isGuestMode.collectAsState(initial = false)
    val userRole by preferencesRepository.userRole.collectAsState(initial = "STUDENT")

    var dailyRemindersEnabled by remember { mutableStateOf(true) }
    var examAlertsEnabled by remember { mutableStateOf(true) }
    var breakRemindersEnabled by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val titleText = when (userRole) {
                        "ADMIN" -> "Admin Profile"
                        "FACULTY" -> "Faculty Profile"
                        else -> "Student Profile"
                    }
                    Text(
                        text = titleText,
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
            // Profile Card
            ZenSathiCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StudentAvatar(
                        name = userName ?: "Student",
                        size = 60.dp
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = userName ?: "Student",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = userEmail ?: "student@zensathi.app",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isGuestMode) HighlightYellow else SecondaryMint.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            val displayStatus = when {
                                isGuestMode -> "Guest Mode"
                                userRole == "ADMIN" -> "System Administrator"
                                userRole == "FACULTY" -> "Faculty Member"
                                else -> "Registered Student"
                            }
                            Text(
                                text = displayStatus,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isGuestMode) TextDark else SecondaryMint
                                )
                            )
                        }
                    }
                }
            }

            if (userRole == "STUDENT" || userRole == null) {
                // Notification Reminders Preferences Card (Only visible for students right now)
                ZenSathiCard {
                    Text(
                        text = "Notification Reminders 🔔",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Daily Mood Check-in", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(text = "Gentle daily check-in prompt", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    }
                    Switch(
                        checked = dailyRemindersEnabled,
                        onCheckedChange = {
                            dailyRemindersEnabled = it
                            if (it) notificationManager.sendDailyMoodReminder()
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = PrimaryPurple, checkedTrackColor = SecondaryMint)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Upcoming Exam Alerts", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(text = "Exam countdown notifications", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    }
                    Switch(
                        checked = examAlertsEnabled,
                        onCheckedChange = { examAlertsEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = PrimaryPurple, checkedTrackColor = SecondaryMint)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Mindful Study Breaks", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(text = "Breathing & posture break alerts", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    }
                    Switch(
                        checked = breakRemindersEnabled,
                        onCheckedChange = { breakRemindersEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = PrimaryPurple, checkedTrackColor = SecondaryMint)
                    )
                }
            }

            // Privacy & Data Control Button
            ZenSathiOutlinedButton(
                text = "🛡️ Privacy Policy & Data Control",
                onClick = onNavigateToPrivacy,
                borderColor = PrimaryPurple
            )
            
            if (userRole == "STUDENT" || userRole == null) {
                ZenSathiOutlinedButton(
                    text = "👨‍🏫 Faculty Mentorship",
                    onClick = onNavigateToMentorship,
                    borderColor = SecondaryMint
                )
            }

            // Reset & Logout Actions
            ZenSathiOutlinedButton(
                text = "Reset Preferences (Show Onboarding)",
                onClick = {
                    coroutineScope.launch {
                        preferencesRepository.resetPreferences()
                        onLogout()
                    }
                },
                borderColor = PrimaryPurple
            )

            ZenSathiPrimaryButton(
                text = "Log Out",
                onClick = {
                    coroutineScope.launch {
                        preferencesRepository.clearUserSession()
                        onLogout()
                    }
                },
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = Color.White
            )
        }
        }
    }
}
