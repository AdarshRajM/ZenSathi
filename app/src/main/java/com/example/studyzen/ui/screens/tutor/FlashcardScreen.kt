package com.example.studyzen.ui.screens.tutor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.studyzen.data.model.FlashcardStatus
import com.example.studyzen.ui.components.ZenSathiCard
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.theme.HighlightYellow
import com.example.studyzen.ui.theme.SecondaryMint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardScreen(
    viewModel: AIToolsViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var isFlipped by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Flashcards: ${uiState.topicName}") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (uiState.flashcards.isEmpty() && !uiState.isGenerating) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    ZenSathiPrimaryButton(text = "Generate Flashcards", onClick = { viewModel.generateFlashcards() })
                }
            } else if (uiState.isGenerating) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("AI is creating smart flashcards...")
                }
            } else {
                val currentCard = uiState.flashcards[uiState.currentFlashcardIndex]
                
                Text("Card ${uiState.currentFlashcardIndex + 1} of ${uiState.flashcards.size}", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(24.dp))

                ZenSathiCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clickable { isFlipped = !isFlipped }
                ) {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isFlipped) currentCard.backText else currentCard.frontText,
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                Text("Tap card to flip", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.weight(1f))

                if (isFlipped) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Button(
                            onClick = {
                                viewModel.updateFlashcardStatus(currentCard, FlashcardStatus.REVIEW_AGAIN)
                                isFlipped = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Review Again")
                        }
                        Button(
                            onClick = {
                                viewModel.updateFlashcardStatus(currentCard, FlashcardStatus.NEED_REVISION)
                                isFlipped = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = HighlightYellow, contentColor = MaterialTheme.colorScheme.onSurface)
                        ) {
                            Text("Need Revision")
                        }
                        Button(
                            onClick = {
                                viewModel.updateFlashcardStatus(currentCard, FlashcardStatus.KNOW)
                                isFlipped = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SecondaryMint)
                        ) {
                            Text("Know")
                        }
                    }
                }
            }
        }
    }
}
