package com.example.studyzen.ui.screens.faculty

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.studyzen.data.local.entity.StudyMaterialEntity
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiTextField
import com.example.studyzen.util.FileSecurityUtil
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadMaterialScreen(
    viewModel: FacultyMaterialViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("B.Tech") }
    var department by remember { mutableStateOf("Computer Science") }
    var semester by remember { mutableStateOf("Semester 5") }
    var subject by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("Unit 1") }
    var topic by remember { mutableStateOf("") }
    var fileType by remember { mutableStateOf("PDF") }
    var fileNameInput by remember { mutableStateOf("lecture_notes.pdf") }
    var fileSizeInput by remember { mutableStateOf("2.5") } // MB
    var fileValidationError by remember { mutableStateOf<String?>(null) }
    
    var showProgress by remember { mutableStateOf(false) }

    val facultyFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val fileName = it.lastPathSegment ?: "lecture_notes.pdf"
            fileNameInput = fileName
            if (title.isBlank()) {
                title = fileName.substringBeforeLast('.')
            }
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
                title = { Text("Upload Material") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ZenSathiTextField(value = title, onValueChange = { title = it }, label = "Document Title")
            ZenSathiTextField(value = description, onValueChange = { description = it }, label = "Short Description")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ZenSathiTextField(value = subject, onValueChange = { subject = it }, label = "Subject", modifier = Modifier.weight(1f))
                ZenSathiTextField(value = unit, onValueChange = { unit = it }, label = "Unit", modifier = Modifier.weight(1f))
            }
            ZenSathiTextField(value = topic, onValueChange = { topic = it }, label = "Specific Topic")
            
            Text("Target Audience", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ZenSathiTextField(value = course, onValueChange = { course = it }, label = "Course", modifier = Modifier.weight(1f))
                ZenSathiTextField(value = semester, onValueChange = { semester = it }, label = "Semester", modifier = Modifier.weight(1f))
            }
            ZenSathiTextField(value = department, onValueChange = { department = it }, label = "Department")
            
            Text("File Type", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("PDF", "PPTX", "DOCX", "VIDEO LINK").forEach { type ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = fileType == type, onClick = { fileType = type })
                        Text(type, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Text("Select Document / PDF from Local Device", style = MaterialTheme.typography.titleSmall)
            ZenSathiPrimaryButton(
                text = "📂 Browse Local File Manager (PDF / Image)",
                onClick = { facultyFileLauncher.launch("*/*") },
                containerColor = MaterialTheme.colorScheme.secondary
            )

            Text("File Security & Limits Check", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ZenSathiTextField(value = fileNameInput, onValueChange = { fileNameInput = it }, label = "File Name", modifier = Modifier.weight(1f))
                ZenSathiTextField(value = fileSizeInput, onValueChange = { fileSizeInput = it }, label = "Size (MB)", modifier = Modifier.weight(1f))
            }

            if (fileValidationError != null) {
                Text(fileValidationError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (showProgress) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text("Scanning & Uploading File Encrypted...", style = MaterialTheme.typography.labelSmall)
            } else {
                ZenSathiPrimaryButton(
                    text = "Upload to Cloud & Save",
                    onClick = {
                        val sizeMb = fileSizeInput.toDoubleOrNull() ?: 1.0
                        val sizeBytes = (sizeMb * 1024 * 1024).toLong()
                        val validation = FileSecurityUtil.validateFile(fileNameInput, sizeBytes)

                        if (validation is FileSecurityUtil.ValidationResult.Invalid) {
                            fileValidationError = validation.reason
                        } else {
                            fileValidationError = null
                            scope.launch {
                                showProgress = true
                                delay(1200) // Simulate network upload & security scanning
                                val entity = StudyMaterialEntity(
                                    title = title,
                                    description = description,
                                    course = course,
                                    department = department,
                                    semester = semester,
                                    subject = subject,
                                    unit = unit,
                                    topic = topic,
                                    academicYear = "2026-2027",
                                    facultyEmail = uiState.facultyEmail,
                                    fileType = fileType,
                                    fileUrl = "https://mock-storage.zensathi.app/files/${System.currentTimeMillis()}.$fileType",
                                    isPublished = false
                                )
                                viewModel.uploadMaterial(entity)
                                showProgress = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
