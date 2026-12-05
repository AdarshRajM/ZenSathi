package com.example.studyzen.ui.screens.tutor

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
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorDashboardScreen(
    viewModel: SyllabusUploadViewModel,
    onNavigateToUpload: () -> Unit,
    onNavigateToLearning: (Int) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ZenSathi AI Tutor") },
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
            ZenSathiPrimaryButton(
                text = "Upload New Syllabus",
                onClick = onNavigateToUpload,
                modifier = Modifier.fillMaxWidth()
            )

            Text("My Uploaded Syllabuses", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(uiState.syllabuses) { syllabus ->
                    ZenSathiElevatedCard(
                        modifier = Modifier.fillMaxWidth().clickable { onNavigateToLearning(syllabus.id) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(syllabus.subjectName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("${syllabus.course} - ${syllabus.branch} (${syllabus.semester})", style = MaterialTheme.typography.bodyMedium)
                            Text("Uploaded: ${dateFormatter.format(Date(syllabus.uploadedAt))}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                
                if (uiState.syllabuses.isEmpty()) {
                    item {
                        Text("You haven't uploaded any syllabuses yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
