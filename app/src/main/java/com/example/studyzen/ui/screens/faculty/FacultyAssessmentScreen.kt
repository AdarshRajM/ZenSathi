package com.example.studyzen.ui.screens.faculty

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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacultyAssessmentScreen(
    viewModel: FacultyAssessmentViewModel,
    onNavigateToCreate: () -> Unit,
    onNavigateToSubmissions: (Int) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Assessments") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToCreate) {
                Text("➕")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(uiState.assignments) { assignment ->
                ZenSathiElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(assignment.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text("${assignment.totalMarks} Marks", color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(assignment.subject, style = MaterialTheme.typography.bodyMedium)
                        Text("Due: ${dateFormatter.format(Date(assignment.dueDate))}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { onNavigateToSubmissions(assignment.id) }) {
                            Text("View Submissions")
                        }
                    }
                }
            }

            if (uiState.assignments.isEmpty()) {
                item {
                    Text("No assignments created yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
