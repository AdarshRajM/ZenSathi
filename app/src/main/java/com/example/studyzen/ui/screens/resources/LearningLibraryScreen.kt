package com.example.studyzen.ui.screens.resources

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studyzen.ui.components.ZenSathiCard
import com.example.studyzen.ui.components.ZenSathiTextField
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningLibraryScreen(
    viewModel: StudentLibraryViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    var activeDownloadId by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Learning Library") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ZenSathiTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.searchMaterials(it) },
                label = "Search by Topic or Title"
            )

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        Text("Materials for B.Tech Semester 5", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    items(uiState.materials) { material ->
                        ZenSathiCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(material.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Badge { Text(material.fileType) }
                                }
                                Text("${material.subject} - ${material.unit}", style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(material.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                if (activeDownloadId == material.id) {
                                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                } else {
                                    Button(
                                        onClick = {
                                            scope.launch {
                                                activeDownloadId = material.id
                                                delay(1000) // Simulating download
                                                viewModel.trackDownload(material.id)
                                                activeDownloadId = null
                                            }
                                        }
                                    ) {
                                        Text("Download & View")
                                    }
                                }
                            }
                        }
                    }
                    
                    if (uiState.materials.isEmpty()) {
                        item { Text("No materials found.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
            }
        }
    }
}
