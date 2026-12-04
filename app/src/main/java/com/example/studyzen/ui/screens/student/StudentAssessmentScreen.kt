package com.example.studyzen.ui.screens.student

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
import com.example.studyzen.data.model.AssessmentType
import com.example.studyzen.data.model.SubmissionStatus
import com.example.studyzen.ui.components.ZenSathiCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentAssessmentScreen(
    viewModel: StudentAssessmentViewModel,
    onNavigateToSubmit: (Int, String) -> Unit, // pass assignmentId and Type ("FILE" or "MCQ")
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Assignments & Tests") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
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
                val submission = uiState.submissions[assignment.id]
                val isSubmitted = submission != null && submission.status != SubmissionStatus.PENDING

                ZenSathiCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(assignment.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Badge(containerColor = if (isSubmitted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error) {
                                Text(if (isSubmitted) "Submitted" else "Pending")
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(assignment.subject, style = MaterialTheme.typography.bodyMedium)
                        Text("Due: ${dateFormatter.format(Date(assignment.dueDate))}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        
                        if (isSubmitted) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Status: ${submission?.status?.name}", style = MaterialTheme.typography.labelMedium)
                            if (submission?.marksObtained != null) {
                                Text("Score: ${submission.marksObtained} / ${assignment.totalMarks}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                if (!submission.feedback.isNullOrEmpty()) {
                                    Text("Feedback: ${submission.feedback}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = { 
                                val typeStr = if (assignment.type == AssessmentType.MCQ_TEST) "MCQ" else "FILE"
                                onNavigateToSubmit(assignment.id, typeStr) 
                            }) {
                                Text(if (assignment.type == AssessmentType.MCQ_TEST) "Take Test" else "Upload Submission")
                            }
                        }
                    }
                }
            }

            if (uiState.assignments.isEmpty()) {
                item {
                    Text("No pending assignments or tests.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
