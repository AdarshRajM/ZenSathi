package com.example.studyzen.ui.screens.faculty

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studyzen.data.local.entity.SubmissionEntity
import com.example.studyzen.ui.components.ZenSathiElevatedCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacultySubmissionsScreen(
    viewModel: FacultySubmissionsViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val dateFormatter = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Student Submissions") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (uiState.submissions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("No student submissions received yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.submissions) { submission ->
                    SubmissionGradeItem(
                        submission = submission,
                        onGrade = { marks, feedback ->
                            viewModel.gradeSubmission(submission, marks, feedback)
                        },
                        dateFormatter = dateFormatter
                    )
                }
            }
        }
    }
}

@Composable
private fun SubmissionGradeItem(
    submission: SubmissionEntity,
    onGrade: (Int, String) -> Unit,
    dateFormatter: SimpleDateFormat
) {
    var marksInput by remember { mutableStateOf(submission.marksObtained?.toString() ?: "") }
    var feedbackInput by remember { mutableStateOf(submission.feedback ?: "") }
    var isEditing by remember { mutableStateOf(submission.marksObtained == null) }

    ZenSathiElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Student: ${submission.studentEmail}", fontWeight = FontWeight.Bold)
            Text("Submitted: ${dateFormatter.format(Date(submission.submittedAt ?: System.currentTimeMillis()))}", style = MaterialTheme.typography.bodySmall)

            if (!submission.fileUrl.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Attachment: ${submission.fileUrl}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
            }

            if (!submission.answersJson.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Answers: ${submission.answersJson}", style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isEditing) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = marksInput,
                        onValueChange = { marksInput = it },
                        label = { Text("Marks") },
                        modifier = Modifier.width(100.dp)
                    )
                    OutlinedTextField(
                        value = feedbackInput,
                        onValueChange = { feedbackInput = it },
                        label = { Text("Feedback") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val marks = marksInput.toIntOrNull() ?: 0
                        onGrade(marks, feedbackInput)
                        isEditing = false
                    }
                ) {
                    Text("Save Grade")
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Marks: ${submission.marksObtained}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        if (!submission.feedback.isNullOrEmpty()) {
                            Text("Feedback: ${submission.feedback}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    TextButton(onClick = { isEditing = true }) {
                        Text("Edit")
                    }
                }
            }
        }
    }
}
