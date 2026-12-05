package com.example.studyzen.ui.screens.doubtsolver

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studyzen.ui.components.ZenSathiCard
import com.example.studyzen.ui.components.ZenSathiElevatedCard
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiTextField
import com.example.studyzen.util.AISecurityUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoubtDetailScreen(
    viewModel: DoubtSolverViewModel,
    doubtId: Int,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var followupInput by remember { mutableStateOf("") }

    LaunchedEffect(doubtId) {
        viewModel.loadDoubtDetail(doubtId)
    }

    val doubt = uiState.selectedDoubt

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Doubt Solution 💡") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { innerPadding ->
        if (doubt == null) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Problem Overview
                item {
                    ZenSathiElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Question:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(doubt.question, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

                            if (!doubt.codeSnippet.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(8.dp)
                                ) {
                                    Text(doubt.codeSnippet, style = MaterialTheme.typography.bodySmall)
                                }
                            }

                            if (!doubt.sourceReference.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(doubt.sourceReference, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // AI Safety Label
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                            .padding(8.dp)
                    ) {
                        Text(AISecurityUtil.AI_LABEL, style = MaterialTheme.typography.labelSmall)
                    }
                }

                // Step-by-Step Reasoning
                item {
                    ZenSathiCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(doubt.solutionOverview, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(doubt.stepByStepExplanation, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                // Practice Similar Question
                if (!doubt.similarQuestion.isNullOrEmpty()) {
                    item {
                        ZenSathiCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("🎯 Practice Similar Question", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(doubt.similarQuestion, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                // Follow-up Discussion Thread
                item {
                    Text("Follow-up Discussion 💬", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }

                items(uiState.followups) { followup ->
                    val isUser = followup.sender == "STUDENT"
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = if (isUser) 40.dp else 0.dp, end = if (isUser) 0.dp else 40.dp),
                        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = followup.message,
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                // Follow-up Input Box
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ZenSathiTextField(
                            value = followupInput,
                            onValueChange = { followupInput = it },
                            label = "Ask follow-up question...",
                            modifier = Modifier.weight(1f)
                        )
                        ZenSathiPrimaryButton(
                            text = "Send",
                            onClick = {
                                viewModel.sendFollowup(doubtId, followupInput)
                                followupInput = ""
                            }
                        )
                    }
                }
            }
        }
    }
}
