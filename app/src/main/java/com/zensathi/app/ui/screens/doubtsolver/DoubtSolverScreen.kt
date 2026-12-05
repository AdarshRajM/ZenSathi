package com.example.studyzen.ui.screens.doubtsolver

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studyzen.ui.components.ZenSathiCard
import com.example.studyzen.ui.components.ZenSathiElevatedCard
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiTextField
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoubtSolverScreen(
    viewModel: DoubtSolverViewModel,
    onNavigateToDetail: (Int) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val dateFormatter = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())

    val fileLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val fileName = it.lastPathSegment ?: "doubt_scan.pdf"
            viewModel.simulateAttachment(fileName)
        }
    }

    LaunchedEffect(uiState.newlySolvedDoubtId) {
        if (uiState.newlySolvedDoubtId != null) {
            val id = uiState.newlySolvedDoubtId!!
            viewModel.resetNewlySolvedId()
            onNavigateToDetail(id)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Smart Doubt Solver 💡", fontWeight = FontWeight.Bold) },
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
            // Input Mode Selector Chips
            item {
                Text("Select Input Mode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val modes = listOf("TEXT" to "📝 Text", "IMAGE" to "📷 Image Scan", "PDF" to "📄 PDF Page", "VOICE" to "🎙️ Voice", "CODE" to "💻 Code Editor")
                    items(modes) { (modeKey, modeLabel) ->
                        FilterChip(
                            selected = uiState.inputMode == modeKey,
                            onClick = { viewModel.setInputMode(modeKey) },
                            label = { Text(modeLabel) }
                        )
                    }
                }
            }

            // Options Row: Language, Level, Syllabus Grounding
            item {
                ZenSathiCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Language", style = MaterialTheme.typography.labelMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("English", "Hindi", "Hinglish").forEach { lang ->
                                    FilterChip(
                                        selected = uiState.selectedLanguage == lang,
                                        onClick = { viewModel.setLanguage(lang) },
                                        label = { Text(lang, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Learning Level", style = MaterialTheme.typography.labelMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("Beginner", "Intermediate", "Advanced").forEach { lvl ->
                                    FilterChip(
                                        selected = uiState.selectedLevel == lvl,
                                        onClick = { viewModel.setLevel(lvl) },
                                        label = { Text(lvl, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Ground in Uploaded Syllabus", style = MaterialTheme.typography.labelMedium)
                            Switch(
                                checked = uiState.useSyllabusGrounding,
                                onCheckedChange = { viewModel.setSyllabusGrounding(it) }
                            )
                        }
                    }
                }
            }

            // Input Form Box
            item {
                ZenSathiElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        when (uiState.inputMode) {
                            "TEXT" -> {
                                ZenSathiTextField(
                                    value = uiState.questionText,
                                    onValueChange = { viewModel.setQuestionText(it) },
                                    label = "Type your academic or math question..."
                                )
                            }
                            "IMAGE", "PDF" -> {
                                Text("Attach Document or Question Image from Device", fontWeight = FontWeight.Bold)
                                Button(onClick = { fileLauncher.launch("*/*") }) {
                                    Text("📂 Browse Local File Manager (PDF / Image)")
                                }
                                if (uiState.attachmentName != null) {
                                    Text("Attached: ${uiState.attachmentName}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                            }
                            "VOICE" -> {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                    Text("Speak Your Doubt", fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = { viewModel.toggleVoiceRecording() },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (uiState.isVoiceRecording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                        )
                                    ) {
                                        Text(if (uiState.isVoiceRecording) "🎙️ Listening... Tap to Stop" else "🎙️ Tap to Speak")
                                    }
                                    if (uiState.questionText.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Transcribed: ${uiState.questionText}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            "CODE" -> {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Paste Code Snippet for AI Debugging", fontWeight = FontWeight.Bold)
                                    OutlinedTextField(
                                        value = uiState.codeSnippet,
                                        onValueChange = { viewModel.setCodeSnippet(it) },
                                        label = { Text("Code Editor / Snippet") },
                                        modifier = Modifier.fillMaxWidth().height(140.dp)
                                    )
                                    Text("🔒 Note: Code is analyzed statically and never executed directly.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        ZenSathiPrimaryButton(
                            text = if (uiState.isSolving) "Solving Problem with AI..." else "Solve My Doubt 💡",
                            enabled = !uiState.isSolving,
                            onClick = { viewModel.solveDoubt() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Recent Solved Doubts History
            item {
                Text("Recent Solved Doubts (${uiState.solvedDoubts.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            if (uiState.solvedDoubts.isEmpty()) {
                item {
                    Text("No doubt solving history found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                items(uiState.solvedDoubts) { doubt ->
                    ZenSathiCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToDetail(doubt.id) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(doubt.question, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Badge { Text(doubt.language) }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(doubt.solutionOverview, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(dateFormatter.format(Date(doubt.timestamp)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
