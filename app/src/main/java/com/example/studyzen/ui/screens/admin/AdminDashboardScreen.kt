package com.example.studyzen.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studyzen.data.local.entity.UserEntity
import com.example.studyzen.ui.components.ZenSathiCard
import com.example.studyzen.ui.components.ZenSathiElevatedCard
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiTextField
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: AdminDashboardViewModel,
    onLogout: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    var rejectionReasonText by remember { mutableStateOf("") }

    if (uiState.rejectionReasonDialogUser != null) {
        val targetUser = uiState.rejectionReasonDialogUser!!
        AlertDialog(
            onDismissRequest = { viewModel.closeRejectionDialog() },
            title = { Text("Reject Registration") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Provide reason for rejecting ${targetUser.email}:")
                    ZenSathiTextField(
                        value = rejectionReasonText,
                        onValueChange = { rejectionReasonText = it },
                        label = "Rejection Reason"
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.rejectFaculty(targetUser.email, rejectionReasonText)
                        rejectionReasonText = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Reject")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.closeRejectionDialog() }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Console", fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text("Logout", color = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Tabs
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(AdminTab.entries) { tab ->
                    FilterChip(
                        selected = uiState.currentTab == tab,
                        onClick = { viewModel.setTab(tab) },
                        label = { Text(tab.name) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (uiState.currentTab) {
                AdminTab.OVERVIEW -> OverviewTab(uiState.analytics)
                AdminTab.USERS -> UsersTab(uiState, viewModel)
                AdminTab.ACADEMICS -> AcademicsTab()
                AdminTab.MATERIALS -> MaterialsTab()
                AdminTab.ANALYTICS -> PrivacyAnalyticsTab(uiState.analytics)
                AdminTab.AUDIT_LOGS -> AuditLogsTab(uiState)
            }
        }
    }
}

@Composable
private fun OverviewTab(stats: SystemAnalytics) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("System Overview", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Students", "${stats.studentCount}", "👨‍🎓", Modifier.weight(1f))
            StatCard("Faculty", "${stats.facultyCount}", "👨‍🏫", Modifier.weight(1f))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Pending Approvals", "${stats.pendingFacultyCount}", "⏳", Modifier.weight(1f))
            StatCard("Departments", "${stats.totalDepartments}", "🏛️", Modifier.weight(1f))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Courses", "${stats.totalCourses}", "📚", Modifier.weight(1f))
            StatCard("Active Mentorships", "${stats.activeMentorships}", "🤝", Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, icon: String, modifier: Modifier = Modifier) {
    ZenSathiCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun UsersTab(uiState: AdminDashboardUiState, viewModel: AdminDashboardViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Pending Faculty Approvals", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        if (uiState.pendingFaculty.isEmpty()) {
            item { Text("No pending faculty registrations.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            items(uiState.pendingFaculty) { faculty ->
                ZenSathiElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("👤", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(faculty.name, fontWeight = FontWeight.Bold)
                            Text(faculty.email, style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { viewModel.openRejectionDialog(faculty) }) {
                                Text("Reject", color = MaterialTheme.colorScheme.error)
                            }
                            Button(onClick = { viewModel.approveFaculty(faculty.email) }) {
                                Text("Approve")
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Registered Students (${uiState.students.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(uiState.students) { student ->
            ZenSathiCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("🎓", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(student.name, fontWeight = FontWeight.Bold)
                        Text(student.email, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun AcademicsTab() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Academic Structure Management", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        
        ZenSathiElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Institution: ZenSathi University", fontWeight = FontWeight.Bold)
                Text("Departments: Computer Science, Electronics, Mechanical", style = MaterialTheme.typography.bodyMedium)
                Text("Active Semesters: Semester 1 - Semester 8", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun MaterialsTab() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Study Material Moderation", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Reported Content: 0 items", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Unauthorized Uploads: 0 items", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Duplicate Materials: 0 items", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PrivacyAnalyticsTab(stats: SystemAnalytics) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Privacy-Preserving Aggregate Analytics", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("🔒 Student journals and private AI conversations are strictly excluded.", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)

        ZenSathiCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Course Participation", fontWeight = FontWeight.Bold)
                Text("Active Enrollment: ${stats.studentCount} Students", style = MaterialTheme.typography.bodyMedium)
            }
        }

        ZenSathiCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Study Material Usage", fontWeight = FontWeight.Bold)
                Text("Total Downloads: 142", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun AuditLogsTab(uiState: AdminDashboardUiState) {
    val dateFormatter = SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("System Audit Logs", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.auditLogs.isEmpty()) {
            Text("No audit log records found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(uiState.auditLogs) { log ->
                    ZenSathiCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(log.action, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(dateFormatter.format(Date(log.timestamp)), style = MaterialTheme.typography.labelSmall)
                            }
                            Text("Actor: ${log.actorEmail}", style = MaterialTheme.typography.bodySmall)
                            Text("Details: ${log.details}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
