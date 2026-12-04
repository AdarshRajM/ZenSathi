package com.example.studyzen.ui.screens.planner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyPlannerSetupScreen(
    viewModel: StudyPlannerViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    var subjectsStr by remember { mutableStateOf("Physics, Mathematics, Operating Systems, Data Structures") }
    var examDatesStr by remember { mutableStateOf("Data Structures Exam on Dec 8, OS Exam on Dec 12") }
    var difficultTopicsStr by remember { mutableStateOf("Mathematics, Data Structures") }
    var dailyHours by remember { mutableStateOf("4") }
    var startTime by remember { mutableStateOf("09:00 AM") }
    var customPrompt by remember { mutableStateOf("Allocate extra revision time for Data Structures before Dec 8 exam.") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("✨ AI Exam Study Planner") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Enter your exam details below. AI will read your exam deadlines and automatically generate an optimized study schedule!",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ZenSathiTextField(
                value = subjectsStr,
                onValueChange = { subjectsStr = it },
                label = "Subjects List (comma separated)",
                placeholder = "Physics, Chemistry, Math"
            )

            ZenSathiTextField(
                value = examDatesStr,
                onValueChange = { examDatesStr = it },
                label = "Manual Exam Dates & Deadlines 📅",
                placeholder = "Math Exam on Dec 8, Physics on Dec 12"
            )

            ZenSathiTextField(
                value = difficultTopicsStr,
                onValueChange = { difficultTopicsStr = it },
                label = "Difficult Subjects/Topics (Priority)",
                placeholder = "Math, Organic Chemistry"
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ZenSathiTextField(
                    value = dailyHours,
                    onValueChange = { dailyHours = it },
                    label = "Daily Study Hours",
                    modifier = Modifier.weight(1f)
                )
                ZenSathiTextField(
                    value = startTime,
                    onValueChange = { startTime = it },
                    label = "Preferred Start Time",
                    modifier = Modifier.weight(1f)
                )
            }

            ZenSathiTextField(
                value = customPrompt,
                onValueChange = { customPrompt = it },
                label = "Custom AI Instructions (Optional)",
                placeholder = "Keep Sundays light, study Math in morning..."
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.isGenerating) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("✨ AI is analyzing exam dates & creating schedule...", style = MaterialTheme.typography.bodySmall)
                }
            } else {
                ZenSathiPrimaryButton(
                    text = "✨ Generate AI Study Plan",
                    onClick = {
                        val subs = subjectsStr.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        val diffs = difficultTopicsStr.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        val hours = dailyHours.toIntOrNull() ?: 4

                        viewModel.generateNewPlan(
                            subjects = subs,
                            examDatesStr = examDatesStr,
                            dailyHours = hours,
                            startTime = startTime,
                            difficultTopics = diffs,
                            customPrompt = customPrompt
                        )
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
