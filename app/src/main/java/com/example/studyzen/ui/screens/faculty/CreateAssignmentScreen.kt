package com.example.studyzen.ui.screens.faculty

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studyzen.data.model.AssessmentType
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateAssignmentScreen(
    viewModel: FacultyAssessmentViewModel,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Data Structures") }
    var unit by remember { mutableStateOf("Unit 1") }
    var course by remember { mutableStateOf("B.Tech") }
    var semester by remember { mutableStateOf("Semester 5") }
    var daysToComplete by remember { mutableStateOf("7") }
    var totalMarks by remember { mutableStateOf("100") }
    var selectedType by remember { mutableStateOf(AssessmentType.FILE_UPLOAD) }

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            viewModel.resetSaveState()
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Assessment") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Assessment Details", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

            ZenSathiTextField(
                value = title,
                onValueChange = { title = it },
                label = "Title"
            )

            ZenSathiTextField(
                value = description,
                onValueChange = { description = it },
                label = "Description"
            )

            ZenSathiTextField(
                value = subject,
                onValueChange = { subject = it },
                label = "Subject"
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ZenSathiTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = "Unit",
                    modifier = Modifier.weight(1f)
                )
                ZenSathiTextField(
                    value = course,
                    onValueChange = { course = it },
                    label = "Course",
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ZenSathiTextField(
                    value = semester,
                    onValueChange = { semester = it },
                    label = "Semester",
                    modifier = Modifier.weight(1f)
                )
                ZenSathiTextField(
                    value = daysToComplete,
                    onValueChange = { daysToComplete = it },
                    label = "Days Allowed",
                    modifier = Modifier.weight(1f)
                )
            }

            ZenSathiTextField(
                value = totalMarks,
                onValueChange = { totalMarks = it },
                label = "Total Marks"
            )

            Text("Assessment Type:", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Row {
                    RadioButton(
                        selected = selectedType == AssessmentType.FILE_UPLOAD,
                        onClick = { selectedType = AssessmentType.FILE_UPLOAD }
                    )
                    Text("File Upload", modifier = Modifier.padding(top = 12.dp))
                }
                Row {
                    RadioButton(
                        selected = selectedType == AssessmentType.MCQ_TEST,
                        onClick = { selectedType = AssessmentType.MCQ_TEST }
                    )
                    Text("MCQ Test", modifier = Modifier.padding(top = 12.dp))
                }
            }

            if (uiState.errorMessage != null) {
                Text(uiState.errorMessage!!, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(16.dp))

            ZenSathiPrimaryButton(
                text = if (uiState.isSaving) "Saving..." else "Publish Assessment",
                enabled = title.isNotBlank() && !uiState.isSaving,
                onClick = {
                    viewModel.createAssignment(
                        title = title,
                        description = description,
                        subject = subject,
                        unit = unit,
                        course = course,
                        semester = semester,
                        daysToComplete = daysToComplete.toIntOrNull() ?: 7,
                        totalMarks = totalMarks.toIntOrNull() ?: 100,
                        type = selectedType
                    )
                }
            )
        }
    }
}
