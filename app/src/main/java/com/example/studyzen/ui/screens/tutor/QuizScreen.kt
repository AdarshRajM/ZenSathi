package com.example.studyzen.ui.screens.tutor

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studyzen.ui.components.ZenSathiCard
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.theme.SecondaryMint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    viewModel: AIToolsViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quiz: ${uiState.topicName}") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (uiState.mcqs.isEmpty() && !uiState.isGenerating && !uiState.isQuizFinished) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ZenSathiPrimaryButton(text = "Generate 10 MCQs", onClick = { viewModel.startQuiz(10) })
                }
            } else if (uiState.isGenerating) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("AI is generating MCQs based on the syllabus...")
                }
            } else if (uiState.isQuizFinished) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ZenSathiCard {
                        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Quiz Completed!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Your Score: ${uiState.score} / ${uiState.mcqs.size}", style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(24.dp))
                            ZenSathiPrimaryButton(text = "Finish", onClick = onBack)
                        }
                    }
                }
            } else {
                val currentQuestion = uiState.mcqs[uiState.currentMcqIndex]
                var selectedOption by remember { mutableStateOf<Int?>(null) }
                var showExplanation by remember { mutableStateOf(false) }

                Text("Question ${uiState.currentMcqIndex + 1} of ${uiState.mcqs.size}", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(progress = { (uiState.currentMcqIndex + 1) / uiState.mcqs.size.toFloat() }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(currentQuestion.question, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(24.dp))

                currentQuestion.options.forEachIndexed { index, optionText ->
                    val isSelected = selectedOption == index
                    val isCorrect = index == currentQuestion.correctOptionIndex
                    
                    val buttonColor = if (showExplanation) {
                        if (isCorrect) SecondaryMint else if (isSelected) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.surfaceVariant
                    } else {
                        if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    }

                    Button(
                        onClick = { if (!showExplanation) selectedOption = index },
                        colors = ButtonDefaults.buttonColors(containerColor = buttonColor, contentColor = MaterialTheme.colorScheme.onSurface),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(optionText, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Start)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                
                if (showExplanation) {
                    ZenSathiCard {
                        Text("Explanation:", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp, start = 12.dp, end = 12.dp))
                        Text(currentQuestion.explanation, modifier = Modifier.padding(12.dp))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    ZenSathiPrimaryButton(
                        text = "Next",
                        onClick = {
                            val correct = selectedOption == currentQuestion.correctOptionIndex
                            viewModel.answerQuiz(correct)
                            selectedOption = null
                            showExplanation = false
                        },
                        modifier = Modifier.fillMaxWidth().align(Alignment.End)
                    )
                } else if (selectedOption != null) {
                    ZenSathiPrimaryButton(
                        text = "Submit Answer",
                        onClick = { showExplanation = true },
                        modifier = Modifier.fillMaxWidth().align(Alignment.End)
                    )
                }
            }
        }
    }
}
