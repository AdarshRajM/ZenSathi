package com.example.studyzen.ui.screens.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.studyzen.ui.components.ZenSathiCard
import com.example.studyzen.ui.components.ZenSathiElevatedCard
import com.example.studyzen.ui.components.ZenSathiOutlinedButton
import com.example.studyzen.ui.components.ZenSathiPrimaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuestDemoScreen(
    onSelectStudentDemo: () -> Unit,
    onSelectFacultyDemo: () -> Unit,
    onSelectAdminDemo: () -> Unit,
    onResetDemoData: () -> Unit,
    onSignInToTransfer: () -> Unit,
    onBack: () -> Unit
) {
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Demo Environment?") },
            text = { Text("This will reset all guest demo records back to initial fictional sample values.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetDemoData()
                        showResetDialog = false
                    }
                ) {
                    Text("Reset Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Guest Demo Hub 🧘", fontWeight = FontWeight.Bold) },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Demo Mode Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(16.dp)
            ) {
                Column {
                    Text("⚡ DEMO MODE — Isolated Sandbox", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "You are using a fictional demo environment. No real student, faculty, or administrative records are exposed or affected.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Text("Explore Role Dashboards", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            ZenSathiElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("👨‍🎓 Student Dashboard Demo", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Text("Explore Mood Tracking, Stress Test, AI Tutor, Study Planner, and Assignments.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(12.dp))
                    ZenSathiPrimaryButton(text = "Launch Student Demo", onClick = onSelectStudentDemo)
                }
            }

            ZenSathiElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("👨‍🏫 Faculty Dashboard Demo", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Text("Explore Study Material Uploads, Support Tickets, and Assignment Grading.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(12.dp))
                    ZenSathiPrimaryButton(text = "Launch Faculty Demo", onClick = onSelectFacultyDemo)
                }
            }

            ZenSathiElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("🛡️ Admin Dashboard Preview", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Text("Preview System Analytics, Faculty Verification, and Audit Logs.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(12.dp))
                    ZenSathiPrimaryButton(text = "Launch Admin Preview", onClick = onSelectAdminDemo)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            ZenSathiCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Demo Controls & Account Sign In", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    ZenSathiOutlinedButton(text = "🔄 Reset Demo Environment Data", onClick = { showResetDialog = true })
                    Spacer(modifier = Modifier.height(8.dp))
                    ZenSathiPrimaryButton(text = "🔑 Sign In with Google & Transfer Progress", onClick = onSignInToTransfer)
                }
            }
        }
    }
}
