package com.example.studyzen.ui.screens.faculty

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studyzen.ui.components.ZenSathiElevatedCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacultyStudentListScreen(
    viewModel: FacultyDashboardViewModel,
    onStudentClick: (String) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Assigned Students") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Back") }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.assignedStudents) { mentorship ->
                ZenSathiElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onStudentClick(mentorship.studentEmail) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(mentorship.studentEmail, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Consent Granted: ${if (mentorship.consentGranted) "Yes" else "No"}",
                            color = if (mentorship.consentGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            if (uiState.assignedStudents.isEmpty()) {
                item {
                    Text("No students assigned yet.", modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}
