package com.example.studyzen.ui.screens.support

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studyzen.ui.components.ZenSathiElevatedCard
import com.example.studyzen.ui.screens.faculty.FacultySupportViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportListScreen(
    viewModel: FacultySupportViewModel,
    onBack: () -> Unit,
    onNavigateToChat: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    var showResolveDialog by remember { mutableStateOf(false) }
    var selectedRequestId by remember { mutableStateOf<Int?>(null) }
    var facultyNotes by remember { mutableStateOf("") }
    var resolveStatus by remember { mutableStateOf(com.example.studyzen.data.model.SupportFacultyStatus.RESOLVED) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Support Requests") },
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
            items(uiState.activeRequests) { request ->
                ZenSathiElevatedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(request.studentEmail, fontWeight = FontWeight.Bold)
                        Text(request.category.name, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(request.requestMessage, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onNavigateToChat(request.studentEmail) }) {
                                Text("Open Chat")
                            }
                            OutlinedButton(onClick = { 
                                selectedRequestId = request.id
                                showResolveDialog = true
                            }) {
                                Text("Update Status")
                            }
                        }
                    }
                }
            }
            if (uiState.activeRequests.isEmpty()) {
                item {
                    Text("No active requests.", modifier = Modifier.padding(16.dp))
                }
            }
        }
        
        if (showResolveDialog && selectedRequestId != null) {
            AlertDialog(
                onDismissRequest = { showResolveDialog = false },
                title = { Text("Update Request Status") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Add optional notes for the student:")
                        OutlinedTextField(
                            value = facultyNotes,
                            onValueChange = { facultyNotes = it },
                            modifier = Modifier.fillMaxWidth().height(100.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Action:")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            RadioButton(
                                selected = resolveStatus == com.example.studyzen.data.model.SupportFacultyStatus.RESOLVED,
                                onClick = { resolveStatus = com.example.studyzen.data.model.SupportFacultyStatus.RESOLVED }
                            )
                            Text("Resolve")
                            
                            RadioButton(
                                selected = resolveStatus == com.example.studyzen.data.model.SupportFacultyStatus.DECLINED,
                                onClick = { resolveStatus = com.example.studyzen.data.model.SupportFacultyStatus.DECLINED }
                            )
                            Text("Decline")
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        viewModel.updateRequestStatus(selectedRequestId!!, resolveStatus, facultyNotes)
                        showResolveDialog = false
                        facultyNotes = ""
                        resolveStatus = com.example.studyzen.data.model.SupportFacultyStatus.RESOLVED
                    }) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResolveDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
