package com.example.studyzen.ui.screens.tutor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studyzen.data.local.entity.SyllabusTopicEntity
import com.example.studyzen.ui.components.ZenSathiOutlinedButton
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiElevatedCard
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.SecondaryMint
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicLearningScreen(
    viewModel: AITutorViewModel,
    onNavigateToQuiz: (Int, Int, String) -> Unit,
    onNavigateToFlashcards: (Int, Int, String) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    // A split-pane style layout or simple drawer could be used. For mobile, we'll use a tab approach or top-down.
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Tutor") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } },
                actions = {
                    // Language Selector
                    var expanded = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                    TextButton(onClick = { expanded.value = true }) {
                        Text(uiState.selectedLanguage)
                    }
                    DropdownMenu(expanded = expanded.value, onDismissRequest = { expanded.value = false }) {
                        listOf("English", "Hindi", "Hinglish").forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(lang) },
                                onClick = { viewModel.setLanguage(lang); expanded.value = false }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Level Selector Row
            ScrollableTabRow(
                selectedTabIndex = listOf("Beginner", "Intermediate", "Advanced").indexOf(uiState.selectedLevel),
                edgePadding = 8.dp
            ) {
                listOf("Beginner", "Intermediate", "Advanced").forEachIndexed { index, level ->
                    Tab(
                        selected = uiState.selectedLevel == level,
                        onClick = { viewModel.setLevel(level) },
                        text = { Text(level) }
                    )
                }
            }

            Row(modifier = Modifier.fillMaxSize()) {
                // Topic Selector Sidebar (Simplified for Mobile view - normally hidden in a drawer)
                LazyColumn(
                    modifier = Modifier
                        .weight(0.35f)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item { Text("Syllabus", fontWeight = FontWeight.Bold) }
                    items(uiState.topics) { topic ->
                        val isSelected = uiState.activeTopic?.id == topic.id
                        TextButton(
                            onClick = { viewModel.selectTopic(topic) },
                            colors = ButtonDefaults.textButtonColors(
                                containerColor = if (isSelected) PrimaryPurple.copy(alpha = 0.1f) else Color.Transparent,
                                contentColor = if (isSelected) PrimaryPurple else MaterialTheme.colorScheme.onSurface
                            ),
                            contentPadding = PaddingValues(4.dp)
                        ) {
                            Text(topic.topicName, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Divider(modifier = Modifier.fillMaxHeight().width(1.dp))

                // Learning Content Area
                Column(
                    modifier = Modifier
                        .weight(0.65f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    if (uiState.activeTopic == null) {
                        Text("Select a topic from the syllabus tree to begin learning.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Text(uiState.activeTopic!!.topicName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        if (uiState.isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("AI is extracting sources and generating a personalized explanation...", style = MaterialTheme.typography.bodySmall, modifier = Modifier.align(Alignment.CenterHorizontally))
                        } else if (uiState.errorMessage != null) {
                            Text(uiState.errorMessage!!, color = MaterialTheme.colorScheme.error)
                        } else if (uiState.activeExplanation != null) {
                            val content = uiState.activeExplanation!!.contentJson
                            val json = try { JSONObject(content) } catch (_: Exception) { JSONObject() }

                            val intro = json.optString("introduction", content)
                            val definition = json.optString("definition", "")
                            val detailed = json.optString("detailed_explanation", "")
                            val stepByStep = json.optString("step_by_step", "")
                            val examPoints = json.optString("exam_points", "")
                            val summary = json.optString("summary", "")

                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                ZenSathiElevatedCard {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("📖 Introduction", fontWeight = FontWeight.Bold, color = PrimaryPurple)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(intro, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }

                                if (definition.isNotBlank()) {
                                    ZenSathiElevatedCard {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text("📌 Definition", fontWeight = FontWeight.Bold, color = PrimaryPurple)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(definition, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }

                                if (detailed.isNotBlank()) {
                                    ZenSathiElevatedCard {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text("💡 Detailed Explanation", fontWeight = FontWeight.Bold, color = PrimaryPurple)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(detailed, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }

                                if (stepByStep.isNotBlank()) {
                                    ZenSathiElevatedCard {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text("🔢 Step-by-Step Guide", fontWeight = FontWeight.Bold, color = PrimaryPurple)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(stepByStep, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }

                                if (examPoints.isNotBlank()) {
                                    ZenSathiElevatedCard {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text("🎯 Exam Focus Points", fontWeight = FontWeight.Bold, color = SecondaryMint)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(examPoints, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }

                                if (summary.isNotBlank()) {
                                    ZenSathiElevatedCard {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text("📝 Summary", fontWeight = FontWeight.Bold, color = PrimaryPurple)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(summary, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                            Text("Source: Verified AI Syllabus Engine (OpenAI GPT-4o)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text("Study Tools", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                ZenSathiOutlinedButton(
                                    text = "Practice MCQs",
                                    onClick = { onNavigateToQuiz(uiState.currentSyllabusId, uiState.activeTopic!!.id, uiState.activeTopic!!.topicName) },
                                    modifier = Modifier.weight(1f)
                                )
                                ZenSathiOutlinedButton(
                                    text = "Flashcards",
                                    onClick = { onNavigateToFlashcards(uiState.currentSyllabusId, uiState.activeTopic!!.id, uiState.activeTopic!!.topicName) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                ZenSathiOutlinedButton(
                                    text = "Generate 2-Mark Notes",
                                    onClick = { /* Could call viewModel to append short notes */ },
                                    modifier = Modifier.weight(1f)
                                )
                                ZenSathiOutlinedButton(
                                    text = "Generate 10-Mark Notes",
                                    onClick = { /* Could call viewModel to append detailed notes */ },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
