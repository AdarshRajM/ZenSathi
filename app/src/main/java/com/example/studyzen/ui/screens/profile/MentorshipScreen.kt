package com.example.studyzen.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studyzen.data.model.SupportStatus
import com.example.studyzen.ui.components.ZenSathiCard
import com.example.studyzen.ui.components.ZenSathiElevatedCard
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiTextField
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.SecondaryMint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MentorshipScreen(
    viewModel: MentorshipViewModel,
    onBack: () -> Unit,
    onNavigateToCreateSupport: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var supportMessage by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Faculty Mentorship") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Back") }
                }
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.activeMentorship == null) {
                    ZenSathiCard {
                        Text(
                            "You do not have an assigned faculty mentor yet.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    TextButton(onClick = { viewModel.debugAssignMockFaculty() }) {
                        Text("Debug: Assign Mock Faculty Mentor")
                    }
                } else {
                    val mentorship = uiState.activeMentorship!!

                    ZenSathiElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Assigned Mentor", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(mentorship.facultyEmail, style = MaterialTheme.typography.bodyLarge)
                            Text("Assigned on: ${mentorship.assignedAt}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    ZenSathiCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Data Sharing Consent", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Allow your mentor to view your 30-day aggregated mood and stress analytics. Private journal entries remain strictly confidential regardless of this setting.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Share Analytics", fontWeight = FontWeight.Bold)
                                Switch(
                                    checked = mentorship.consentGranted,
                                    onCheckedChange = { viewModel.updateConsent(it) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = PrimaryPurple, checkedTrackColor = SecondaryMint)
                                )
                            }
                        }
                    }

                    ZenSathiElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Request Support", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            ZenSathiTextField(
                                value = supportMessage,
                                onValueChange = { supportMessage = it },
                                label = "How can we help?"
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Button(
                                    onClick = onNavigateToCreateSupport,
                                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryMint)
                                ) {
                                    Text("Open Support Ticket")
                                }
                            }
                            if (uiState.requestStatusMessage != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(uiState.requestStatusMessage!!, color = PrimaryPurple, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
