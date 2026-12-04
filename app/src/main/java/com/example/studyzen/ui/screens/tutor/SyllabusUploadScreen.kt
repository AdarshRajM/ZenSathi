package com.example.studyzen.ui.screens.tutor

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusUploadScreen(
    viewModel: SyllabusUploadViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    var fileName by remember { mutableStateOf("BTech_CS_Sem5_Syllabus.pdf") }
    var course by remember { mutableStateOf("B.Tech") }
    var branch by remember { mutableStateOf("Computer Science") }
    var semester by remember { mutableStateOf("Semester 5") }
    var subjectName by remember { mutableStateOf("Software Engineering") }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val name = it.lastPathSegment ?: "syllabus.pdf"
            fileName = name
        }
    }

    LaunchedEffect(uiState.uploadSuccess) {
        if (uiState.uploadSuccess) {
            viewModel.resetUploadState()
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Upload Syllabus") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Cancel") } }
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
            Text(
                text = "ZenSathi will extract the units and topics from your syllabus to generate a personalized learning roadmap.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ZenSathiPrimaryButton(
                text = "📂 Browse Local File Manager (Select PDF Syllabus)",
                onClick = { pdfLauncher.launch("application/pdf") },
                containerColor = MaterialTheme.colorScheme.secondary
            )

            ZenSathiTextField(value = fileName, onValueChange = { fileName = it }, label = "Selected File")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ZenSathiTextField(value = course, onValueChange = { course = it }, label = "Course", modifier = Modifier.weight(1f))
                ZenSathiTextField(value = branch, onValueChange = { branch = it }, label = "Branch", modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ZenSathiTextField(value = semester, onValueChange = { semester = it }, label = "Semester", modifier = Modifier.weight(1f))
                ZenSathiTextField(value = subjectName, onValueChange = { subjectName = it }, label = "Subject Name", modifier = Modifier.weight(1f))
            }

            AnimatedVisibility(visible = uiState.isUploading) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    CircularProgressIndicator(progress = { uiState.uploadProgress })
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when {
                            uiState.uploadProgress < 0.3f -> "Uploading securely..."
                            uiState.uploadProgress < 0.6f -> "Running OCR & Extracting Text..."
                            else -> "AI structuring Syllabus Tree..."
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            
            if (uiState.errorMessage != null) {
                Text(uiState.errorMessage!!, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }

            Spacer(modifier = Modifier.height(24.dp))
            if (!uiState.isUploading) {
                ZenSathiPrimaryButton(
                    text = "Process Syllabus",
                    onClick = {
                        viewModel.uploadSyllabusFile(fileName, course, branch, semester, subjectName)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
