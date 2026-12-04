package com.example.studyzen.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studyzen.data.local.database.ZenSathiDatabase
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.data.repository.ZenSathiRepositoryImpl
import com.example.studyzen.ui.screens.dashboard.HomeDashboardViewModel
import com.example.studyzen.ui.screens.dashboard.HomeScreen
import com.example.studyzen.ui.screens.focus.FocusScreen
import com.example.studyzen.ui.screens.privacy.PrivacyPolicyScreen
import com.example.studyzen.ui.screens.profile.ProfileScreen
import com.example.studyzen.ui.screens.track.TrackScreen
import com.example.studyzen.ui.theme.HighlightYellow
import com.example.studyzen.ui.theme.Lavender
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.TextDark
import com.example.studyzen.util.NetworkObserver

sealed class BottomTab(val route: String, val title: String, val icon: String) {
    object Home : BottomTab("home", "Home", "🏠")
    object Track : BottomTab("track", "Track", "🌸")
    object Focus : BottomTab("focus", "Focus", "⏱️")
    object CalmBot : BottomTab("calmbot", "CalmBot", "🤖")
    object Resources : BottomTab("resources", "Library", "📚")
    object Profile : BottomTab("profile", "Profile", "👤")
}

val bottomNavTabs = listOf(
    BottomTab.Home,
    BottomTab.Track,
    BottomTab.Focus,
    BottomTab.CalmBot,
    BottomTab.Resources,
    BottomTab.Profile
)

/**
 * Main Application Container Screen with Material 3 Bottom Navigation Bar and Offline Observer.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainerScreen(
    onLogout: () -> Unit,
    onNavigateToMentorship: () -> Unit,
    onNavigateToLibrary: () -> Unit,
    onNavigateToTutor: () -> Unit,
    onNavigateToPlanner: () -> Unit,
    onNavigateToAssessments: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToAchievements: () -> Unit = {},
    onNavigateToDoubtSolver: () -> Unit = {},
    onNavigateToBreathing: () -> Unit = {},
    onNavigateToExams: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf<BottomTab>(BottomTab.Home) }
    var showPrivacyPolicy by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val database = remember { ZenSathiDatabase.getInstance(context) }
    val ZenSathiRepository = remember { ZenSathiRepositoryImpl(database) }
    val preferencesRepository = remember { UserPreferencesRepository(context) }
    val homeViewModel = remember { HomeDashboardViewModel(preferencesRepository, ZenSathiRepository) }

    val networkObserver = remember { NetworkObserver(context) }
    val isOnline by networkObserver.isOnline.collectAsState(initial = true)

    val calmBotViewModel = remember {
        com.example.studyzen.ui.viewmodels.CalmBotViewModel(
            preferencesRepository = preferencesRepository,
            repository = ZenSathiRepository
        )
    }

    if (showPrivacyPolicy) {
        PrivacyPolicyScreen(onBack = { showPrivacyPolicy = false })
        return
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("ZenSathi", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                    actions = {
                        IconButton(onClick = onNavigateToNotifications) {
                            Text("🔔", style = MaterialTheme.typography.titleLarge)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
                if (!isOnline) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                            .background(HighlightYellow.copy(alpha = 0.5f))
                            .padding(vertical = 6.dp, horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "📶 Offline Mode — Core features working 100% locally",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextDark,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                bottomNavTabs.forEach { tab ->
                    val isSelected = selectedTab.route == tab.route

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTab = tab },
                        icon = {
                            Text(text = tab.icon)
                        },
                        label = {
                            Text(text = tab.title)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryPurple,
                            selectedTextColor = PrimaryPurple,
                            indicatorColor = Lavender.copy(alpha = 0.4f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        val tabModifier = Modifier.padding(innerPadding)

        when (selectedTab) {
            is BottomTab.Home -> HomeScreen(
                viewModel = homeViewModel,
                onNavigateToTab = { route ->
                    when (route) {
                        "track" -> selectedTab = BottomTab.Track
                        "focus" -> selectedTab = BottomTab.Focus
                        "calmbot" -> selectedTab = BottomTab.CalmBot
                        "resources" -> selectedTab = BottomTab.Resources
                        "profile" -> selectedTab = BottomTab.Profile
                        "planner" -> onNavigateToPlanner()
                        "assessments" -> onNavigateToAssessments()
                        "achievements" -> onNavigateToAchievements()
                        "doubts" -> onNavigateToDoubtSolver()
                        "breathing" -> onNavigateToBreathing()
                        "exams" -> onNavigateToExams()
                    }
                },
                onNavigateToExams = onNavigateToExams,
                modifier = tabModifier
            )
            is BottomTab.Track -> TrackScreen(modifier = tabModifier)
            is BottomTab.Focus -> FocusScreen(modifier = tabModifier)
            is BottomTab.CalmBot -> com.example.studyzen.ui.screens.calmbot.CalmBotScreen(
                viewModel = calmBotViewModel,
                modifier = tabModifier
            )
            is BottomTab.Resources -> {
                onNavigateToLibrary()
                selectedTab = BottomTab.Home
            }
            is BottomTab.Profile -> ProfileScreen(
                onLogout = onLogout,
                onNavigateToPrivacy = { showPrivacyPolicy = true },
                onNavigateToMentorship = onNavigateToMentorship,
                modifier = tabModifier
            )
        }
    }
}
