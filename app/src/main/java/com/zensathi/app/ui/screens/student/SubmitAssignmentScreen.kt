package com.example.studyzen.ui.screens.student

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitAssignmentScreen(
    viewModel: StudentAssessmentViewModel,
    assignmentId: Int,
    type: String, // "FILE" or "MCQ"
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    var fileUrlInput by remember { mutableStateOf("") }
    
    // MCQ State
    var q1Answer by remember { mutableStateOf("") }
    var q2Answer by remember { mutableStateOf("") }
    var q3Answer by remember { mutableStateOf("") }

    LaunchedEffect(uiState.submitSuccess) {
        if (uiState.submitSuccess) {
            viewModel.resetSubmitState()
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (type == "MCQ") "Online Test" else "Upload Assignment") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (type == "MCQ") {
                Text("Answer the questions below:", fontWeight = FontWeight.Bold)

                Text("Q1: What is the primary data structure for LIFO operations?")
                ZenSathiTextField(value = q1Answer, onValueChange = { q1Answer = it }, label = "Your Answer (e.g., Stack)")

                Text("Q2: What is time complexity of Binary Search in a sorted array?")
                ZenSathiTextField(value = q2Answer, onValueChange = { q2Answer = it }, label = "Your Answer (e.g., O(log n))")

                Text("Q3: Which algorithm finds the shortest path in a weighted graph?")
                ZenSathiTextField(value = q3Answer, onValueChange = { q3Answer = it }, label = "Your Answer (e.g., Dijkstra)")
            } else {
                Text("Attach your assignment submission file URL/Name:", fontWeight = FontWeight.Bold)
                ZenSathiTextField(
                    value = fileUrlInput,
                    onValueChange = { fileUrlInput = it },
                    label = "File Link or Name (e.g., assignment1_john.pdf)"
                )
                Button(
                    onClick = { fileUrlInput = "submission_${System.currentTimeMillis()}.pdf" }
                ) {
                    Text("📎 Simulate Local File Selection")
                }
            }

            if (uiState.errorMessage != null) {
                Text(uiState.errorMessage!!, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.weight(1f))

            ZenSathiPrimaryButton(
                text = if (uiState.isSubmitting) "Submitting..." else "Submit Now",
                enabled = !uiState.isSubmitting && (type == "MCQ" || fileUrlInput.isNotBlank()),
                onClick = {
                    val answersJson = if (type == "MCQ") "{\"q1\":\"$q1Answer\",\"q2\":\"$q2Answer\",\"q3\":\"$q3Answer\"}" else null
                    val fileUrl = if (type != "MCQ") fileUrlInput else null
                    viewModel.submitAssignment(assignmentId, fileUrl, answersJson)
                }
            )
        }
    }
}
