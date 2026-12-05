package com.example.studyzen.ui.screens.calmbot

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyzen.data.model.SyllabusAnalysisData
import com.example.studyzen.ui.components.ZenSathiCard
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiTextField
import com.example.studyzen.ui.theme.HighlightYellow
import com.example.studyzen.ui.theme.Lavender
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.SecondaryMint
import com.example.studyzen.ui.theme.TextDark
import com.example.studyzen.ui.theme.ZenSathiTheme
import com.example.studyzen.ui.viewmodels.CalmBotViewModel
import com.example.studyzen.ui.viewmodels.ChatMessage
import com.example.studyzen.ui.viewmodels.MessageSender

val defaultQuickPrompts = listOf(
    "I am worried about my upcoming exams",
    "Suggest a 5-minute breathing exercise",
    "How to organize my study subjects?",
    "Tips for deep sleep before an exam"
)

/**
 * CalmBot AI Assistant Screen featuring Deep Space Gradient & Interactive Syllabus PDF Analysis.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalmBotScreen(
    modifier: Modifier = Modifier,
    viewModel: CalmBotViewModel? = null
) {
    val effectiveViewModel = remember { viewModel ?: CalmBotViewModel() }
    val uiState by effectiveViewModel.uiState.collectAsState()

    var inputPrompt by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }

    val pdfLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val fileName = it.lastPathSegment ?: "syllabus.pdf"
            effectiveViewModel.attachAndSendMessage(fileName, "PDF")
        }
    }

    val imageLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val fileName = it.lastPathSegment ?: "doubt_image.png"
            effectiveViewModel.attachAndSendMessage(fileName, "IMAGE")
        }
    }

    val generalFileLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val fileName = it.lastPathSegment ?: "syllabus_doc.pdf"
            effectiveViewModel.attachAndSendMessage(fileName, "SYLLABUS")
        }
    }

    // Auto-scroll chat to latest message
    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    // Snackbar effect for user feedback
    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            effectiveViewModel.clearSnackbar()
        }
    }

    val deepSpaceGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF1E1B4B), // Deep Space Blue/Purple
            Color(0xFF311B92),
            Color(0xFF120E38)
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "AI Mindful Support",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SecondaryMint)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "v2.5 Pro",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { effectiveViewModel.openApiKeyDialog() }) {
                        Text(text = "⚙️", fontSize = 20.sp)
                    }
                    IconButton(onClick = { effectiveViewModel.clearChatHistory() }) {
                        Text(text = "🗑️", fontSize = 20.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1E1B4B)
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color(0xFF120E38),
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = deepSpaceGradient)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // API Unconfigured Notice Banner
                if (!uiState.isApiKeyConfigured) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(HighlightYellow.copy(alpha = 0.35f))
                            .clickable { effectiveViewModel.openApiKeyDialog() }
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "⚡ Gemini API Key active. Tap here to customize API settings.",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextDark,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // AI Mindful Orb Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AimfulOrbGraphic(size = 70.dp)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CalmBot AI Assistant",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = "Attach Syllabus PDF for Unit Explanations, MCQ Quizzes & Revision Cards!",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Syllabus, PDF & Image Upload Hub Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(PrimaryPurple.copy(alpha = 0.4f))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "📤 Upload Syllabus, PDF or Question Image",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Get unit explanations, syllabus MCQs, revision flashcards & study roadmaps instantly.",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f))
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SecondaryMint)
                                    .clickable { pdfLauncher.launch("application/pdf") }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("📄 PDF File", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = TextDark), textAlign = TextAlign.Center)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(HighlightYellow)
                                    .clickable { imageLauncher.launch("image/*") }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🖼️ Image Doubt", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = TextDark), textAlign = TextAlign.Center)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .clickable { generalFileLauncher.launch("*/*") }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("📁 File Manager", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color.White), textAlign = TextAlign.Center)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Quick Prompt Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    defaultQuickPrompts.forEach { prompt ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.15f))
                                .clickable { effectiveViewModel.sendMessage(prompt) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Color.White,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Chat Messages List
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.messages) { message ->
                        ChatMessageBubble(message = message, viewModel = effectiveViewModel)
                    }
                }

                // Stop Generating Pill
                if (uiState.isGenerating) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .clickable { effectiveViewModel.cancelGeneration() }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Reading syllabus & generating content...",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Attachment Preview Banner
                if (uiState.attachedFileName != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(PrimaryPurple.copy(alpha = 0.3f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "📎 Attached ${uiState.attachmentType}: ${uiState.attachedFileName}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                        Text(
                            text = "✕",
                            modifier = Modifier
                                .clickable { effectiveViewModel.removeAttachment() }
                                .padding(4.dp),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = HighlightYellow)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Attachment Quick Chips (PDF, Image, Syllabus)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .clickable { effectiveViewModel.attachAndSendMessage("Operating_Systems_Syllabus.pdf", "PDF") }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("📎 OS Syllabus PDF", style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.Bold))
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .clickable { effectiveViewModel.attachAndSendMessage("Software_Engineering_Syllabus.pdf", "SYLLABUS") }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("📋 SE Syllabus PDF", style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.Bold))
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .clickable { effectiveViewModel.attachAndSendMessage("Computer_Networks_Notes.pdf", "PDF") }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("📡 CN Syllabus PDF", style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.Bold))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Bottom Input Area
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ZenSathiTextField(
                        value = inputPrompt,
                        onValueChange = { inputPrompt = it },
                        label = "",
                        placeholder = "Ask question, select PDF/image, or attach syllabus...",
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(HighlightYellow)
                            .clickable {
                                if (inputPrompt.isNotBlank() || uiState.attachedFileName != null) {
                                    effectiveViewModel.sendMessage(inputPrompt)
                                    inputPrompt = ""
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "⬆️", fontSize = 22.sp)
                    }
                }
            }
        }
    }

    // API Key Settings Dialog
    if (uiState.showApiKeyDialog) {
        ApiKeySetupDialog(
            currentKey = uiState.apiKey,
            onDismiss = { effectiveViewModel.closeApiKeyDialog() },
            onSave = { key -> effectiveViewModel.saveApiKey(key) }
        )
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    viewModel: CalmBotViewModel
) {
    val isStudent = message.sender == MessageSender.STUDENT
    val isSystem = message.sender == MessageSender.SYSTEM

    val alignment = when {
        isStudent -> Alignment.End
        else -> Alignment.Start
    }

    val bubbleColor = when {
        isSystem -> MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
        isStudent -> HighlightYellow
        else -> Color.White.copy(alpha = 0.12f)
    }

    val textColor = when {
        isStudent -> TextDark
        else -> Color.White
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Box(
            modifier = Modifier
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isStudent) 16.dp else 4.dp,
                        bottomEnd = if (isStudent) 4.dp else 16.dp
                    )
                )
                .background(bubbleColor)
                .padding(14.dp)
        ) {
            Column {
                if (!isStudent) {
                    Text(
                        text = if (isSystem) "🚨 CalmBot Safety System" else "🤖 CalmBot AI Assistant",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = SecondaryMint,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                if (message.attachedFileName != null) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "📎 ${message.attachmentType}: ${message.attachedFileName}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = textColor)
                        )
                    }
                }

                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = textColor,
                        lineHeight = 20.sp
                    )
                )

                // Render Interactive Syllabus Analysis Card if payload present
                if (message.syllabusAnalysis != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    SyllabusAnalysisInteractiveCard(
                        message = message,
                        analysis = message.syllabusAnalysis,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

/**
 * Rich Interactive Syllabus Analysis Card with 4 Tabs:
 * 1. 📖 Explanation (Unit-by-unit thorough explanations & exam tips)
 * 2. 🎯 MCQs (Interactive quiz with instant answer verification & score)
 * 3. 🎴 Flashcard Deck (Interactive flip cards front/back)
 * 4. 🚀 Advance Tools (1-Tap DB import, Auto Study Schedule, Audio Podcast player, Exam Predictions)
 */
@Composable
fun SyllabusAnalysisInteractiveCard(
    message: ChatMessage,
    analysis: SyllabusAnalysisData,
    viewModel: CalmBotViewModel
) {
    var expandedUnitIndex by remember { mutableStateOf<Int?>(0) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1E1B4B))
            .padding(12.dp)
    ) {
        // Card Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "📚 ${analysis.subjectName}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                )
                Text(
                    text = "${analysis.course} | ${analysis.semester} | ${analysis.totalUnits} Units Extracted",
                    style = MaterialTheme.typography.labelSmall.copy(color = SecondaryMint)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 4 Interactive Navigation Tabs
        TabRow(
            selectedTabIndex = message.activeTab,
            containerColor = Color.Black.copy(alpha = 0.3f),
            contentColor = Color.White,
            modifier = Modifier.clip(RoundedCornerShape(10.dp))
        ) {
            listOf("📖 Explanation", "🎯 MCQs", "🎴 Flashcards", "🚀 Advance").forEachIndexed { index, title ->
                Tab(
                    selected = message.activeTab == index,
                    onClick = { viewModel.setCardActiveTab(message.id, index) },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (message.activeTab == index) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp
                            )
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tab Content Switcher
        when (message.activeTab) {
            0 -> {
                // 📖 Unit-by-Unit Detailed Explanation
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    analysis.units.forEachIndexed { idx, unit ->
                        val isExpanded = expandedUnitIndex == idx

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .clickable { expandedUnitIndex = if (isExpanded) null else idx }
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = unit.unitName,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = HighlightYellow)
                                    )
                                    Text(
                                        text = if (isExpanded) "▲" else "▼",
                                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White)
                                    )
                                }

                                Text(
                                    text = unit.summary,
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f)),
                                    modifier = Modifier.padding(top = 4.dp)
                                )

                                AnimatedVisibility(visible = isExpanded) {
                                    Column(modifier = Modifier.padding(top = 10.dp)) {
                                        Text(
                                            text = "💡 Detailed Concept Explanation:",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = SecondaryMint)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = unit.detailedExplanation,
                                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White, lineHeight = 18.sp)
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(HighlightYellow.copy(alpha = 0.2f))
                                                .padding(8.dp)
                                        ) {
                                            Text(
                                                text = unit.examPoints,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = HighlightYellow)
                                            )
                                        }

                                        if (unit.predictedQuestions.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = "🎯 Predicted Exam Questions:",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                                            )
                                            unit.predictedQuestions.forEach { q ->
                                                Text(
                                                    text = "• $q",
                                                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.9f)),
                                                    modifier = Modifier.padding(top = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // 🎯 Interactive MCQ Quiz Card
                if (analysis.mcqs.isNotEmpty()) {
                    val currentMcq = analysis.mcqs.getOrNull(message.currentMcqIndex) ?: analysis.mcqs.first()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Question ${message.currentMcqIndex + 1} of ${analysis.mcqs.size}",
                                style = MaterialTheme.typography.labelSmall.copy(color = SecondaryMint, fontWeight = FontWeight.Bold)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(PrimaryPurple)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Score: ${message.mcqScore}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = currentMcq.question,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        currentMcq.options.forEachIndexed { optIdx, optText ->
                            val isSelected = message.selectedMcqAnswer == optIdx
                            val isCorrect = currentMcq.correctOptionIndex == optIdx

                            val btnColor = when {
                                message.showMcqExplanation && isCorrect -> SecondaryMint
                                message.showMcqExplanation && isSelected -> MaterialTheme.colorScheme.error
                                isSelected -> HighlightYellow
                                else -> Color.White.copy(alpha = 0.15f)
                            }

                            val txtColor = when {
                                message.showMcqExplanation && (isCorrect || isSelected) -> TextDark
                                isSelected -> TextDark
                                else -> Color.White
                            }

                            Button(
                                onClick = { viewModel.selectMcqOption(message.id, optIdx) },
                                colors = ButtonDefaults.buttonColors(containerColor = btnColor, contentColor = txtColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = optText,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Start
                                )
                            }
                        }

                        if (message.showMcqExplanation) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.4f))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "💡 Explanation: ${currentMcq.explanation}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(onClick = { viewModel.prevMcqQuestion(message.id) }) {
                                Text("◄ Prev Question", color = Color.White)
                            }
                            TextButton(onClick = { viewModel.nextMcqQuestion(message.id) }) {
                                Text("Next Question ►", color = HighlightYellow, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            2 -> {
                // 🎴 Interactive Revision Flashcard Deck
                if (analysis.flashcards.isNotEmpty()) {
                    val currentCard = analysis.flashcards.getOrNull(message.currentFlashcardIndex) ?: analysis.flashcards.first()

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Card ${message.currentFlashcardIndex + 1} of ${analysis.flashcards.size}",
                                style = MaterialTheme.typography.labelSmall.copy(color = SecondaryMint)
                            )
                            Text(
                                text = if (message.isFlashcardFlipped) "🔄 Back View" else "🔄 Front View",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.7f))
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Flip Card Container
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (message.isFlashcardFlipped) PrimaryPurple else Color(0xFF311B92)
                                )
                                .clickable { viewModel.flipFlashcard(message.id) }
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (message.isFlashcardFlipped) "💡 Answer:\n\n${currentCard.second}" else "❓ Concept / Question:\n\n${currentCard.first}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap card area to flip between Question and Answer",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.6f))
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Button(
                                onClick = { viewModel.prevFlashcard(message.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f))
                            ) {
                                Text("◄ Prev Card", color = Color.White)
                            }
                            Button(
                                onClick = { viewModel.flipFlashcard(message.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = HighlightYellow, contentColor = TextDark)
                            ) {
                                Text("Flip 🔄")
                            }
                            Button(
                                onClick = { viewModel.nextFlashcard(message.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = SecondaryMint, contentColor = TextDark)
                            ) {
                                Text("Next ►")
                            }
                        }
                    }
                }
            }

            3 -> {
                // 🚀 Advance AI Facilities Hub
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // 1-Tap DB Import Button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (analysis.isImportedToDb) SecondaryMint.copy(alpha = 0.3f) else SecondaryMint
                            )
                            .clickable {
                                if (!analysis.isImportedToDb) viewModel.importSyllabusToDatabase(message.id)
                            }
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (analysis.isImportedToDb) "✅ Syllabus & Flashcards Imported to Database" else "💾 1-Tap Import to ZenSathi Syllabus Manager",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (analysis.isImportedToDb) Color.White else TextDark
                            )
                        )
                    }

                    // Auto Study Roadmap Generator Button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (analysis.isPlanCreated) PrimaryPurple.copy(alpha = 0.5f) else HighlightYellow
                            )
                            .clickable {
                                if (!analysis.isPlanCreated) viewModel.createStudyPlanFromSyllabus(message.id)
                            }
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (analysis.isPlanCreated) "📅 5-Day Study Schedule Created in Planner" else "📅 Generate 5-Day AI Study Roadmap",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        )
                    }

                    // 🎧 Audio Podcast Summary Player
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🎧 2-Minute AI Audio Podcast Summary",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(HighlightYellow)
                                        .clickable { viewModel.togglePodcastPlayer(message.id) }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (message.isPlayingPodcast) "⏸️ Pause" else "▶️ Play Audio",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = TextDark)
                                    )
                                }
                            }

                            if (message.isPlayingPodcast) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("🔊 Playing: ", style = MaterialTheme.typography.labelSmall.copy(color = SecondaryMint))
                                    repeat(12) { idx ->
                                        val heightDp = (6..22).random().dp
                                        Box(
                                            modifier = Modifier
                                                .width(4.dp)
                                                .height(heightDp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(SecondaryMint)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = analysis.podcastScript,
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f), lineHeight = 16.sp)
                            )
                        }
                    }

                    // High Yield Exam Predictions Summary
                    if (analysis.highYieldExamTopics.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.3f))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = "🎯 High-Yield Exam Predictions:",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = HighlightYellow)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                analysis.highYieldExamTopics.forEach { topic ->
                                    Text(
                                        text = topic,
                                        style = MaterialTheme.typography.bodySmall.copy(color = Color.White)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Animated Iridescent AI Mindful Orb Graphic.
 */
@Composable
fun AimfulOrbGraphic(
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 80.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "OrbPulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "OrbScale"
    )

    Box(
        modifier = modifier
            .size(size)
            .scale(scale),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width * 0.5f, this.size.height * 0.5f)
            val radius = this.size.width * 0.44f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFE0E7FF),
                        Lavender,
                        PrimaryPurple,
                        SecondaryMint
                    )
                ),
                radius = radius,
                center = center
            )
        }
    }
}

@Composable
fun ApiKeySetupDialog(
    currentKey: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var keyInput by remember { mutableStateOf(currentKey) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Gemini API Configuration",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "To enable CalmBot AI responses, enter your Gemini API key below or set 'GEMINI_API_KEY=your_key' in local.properties.",
                    style = MaterialTheme.typography.bodyMedium
                )

                ZenSathiTextField(
                    value = keyInput,
                    onValueChange = { keyInput = it },
                    label = "Gemini API Key",
                    placeholder = "AIzaSy..."
                )
            }
        },
        confirmButton = {
            ZenSathiPrimaryButton(
                text = "Save Key",
                onClick = { onSave(keyInput) }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun CalmBotScreenPreview() {
    ZenSathiTheme {
        CalmBotScreen()
    }
}
