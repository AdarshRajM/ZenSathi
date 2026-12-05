package com.example.studyzen.ui.screens.privacy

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyzen.data.local.database.ZenSathiDatabase
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.ui.components.ZenSathiCard
import com.example.studyzen.ui.components.ZenSathiElevatedCard
import com.example.studyzen.ui.components.ZenSathiOutlinedButton
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.screens.onboarding.BackArrowIcon
import com.example.studyzen.ui.theme.HighlightYellow
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.SecondaryMint
import com.example.studyzen.ui.theme.ZenSathiTheme
import com.example.studyzen.ui.theme.TextDark
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Phase 13 Privacy Policy & Data Control Center Screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val preferencesRepository = remember { UserPreferencesRepository(context) }
    val database = remember { ZenSathiDatabase.getInstance(context) }

    var showClearDataDialog by remember { mutableStateOf(false) }
    var dataClearedSuccess by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Privacy & Data Control",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        BackArrowIcon()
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Privacy Commitment Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(PrimaryPurple.copy(alpha = 0.12f))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🛡️ ", fontSize = 24.sp)
                    Text(
                        text = "Your Privacy is Our Highest Priority. ZenSathi is built with a local-first architecture to protect student data.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = PrimaryPurple,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            // Data Transparency Disclosures
            Text(
                text = "Data Transparency Disclosures",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )

            ZenSathiElevatedCard {
                Text(
                    text = "🔒 Local-First Journal & Mood Storage",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "All personal journals, reflections, mood check-ins, and exam countdowns are stored securely in your device's local Room Database and are never sold or uploaded without your consent.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            ZenSathiElevatedCard {
                Text(
                    text = "🤖 CalmBot AI Safety & Privacy",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "CalmBot AI queries are transmitted over encrypted HTTPS to Google Gemini. Sensitive personal journals or exam records are never sent to AI models.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            // Data & Account Controls
            Text(
                text = "Data Controls & Erasure",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )

            if (dataClearedSuccess) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SecondaryMint.copy(alpha = 0.2f))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "✓ All local database records cleared successfully.",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = SecondaryMint,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            ZenSathiCard {
                Text(
                    text = "Clear Local Application Data",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Wipes all local Room database entries (moods, stress records, exam planner, and personal journals).",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))

                ZenSathiOutlinedButton(
                    text = "Clear All Local Data",
                    onClick = { showClearDataDialog = true },
                    borderColor = MaterialTheme.colorScheme.error
                )
            }

            ZenSathiCard {
                Text(
                    text = "Delete Account & Reset Preferences",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Clears user session, resets preferences, and returns to onboarding.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))

                ZenSathiPrimaryButton(
                    text = "Reset & Delete Session",
                    onClick = {
                        coroutineScope.launch {
                            preferencesRepository.resetPreferences()
                            database.clearAllTables()
                            onBack()
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = Color.White
                )
            }
        }
    }

    // Clear Data Confirmation Dialog
    if (showClearDataDialog) {
        AlertDialog(
            onDismissRequest = { showClearDataDialog = false },
            title = {
                Text(
                    text = "Clear All Local Data?",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = "This action will permanently delete all local mood entries, stress records, exams, and personal journals. This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                ZenSathiPrimaryButton(
                    text = "Yes, Clear Data",
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = Color.White,
                    onClick = {
                        coroutineScope.launch(Dispatchers.IO) {
                            database.clearAllTables()
                        }
                        dataClearedSuccess = true
                        showClearDataDialog = false
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showClearDataDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PrivacyPolicyScreenPreview() {
    ZenSathiTheme {
        PrivacyPolicyScreen(onBack = {})
    }
}
