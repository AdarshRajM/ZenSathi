package com.example.studyzen.ui.screens.journal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyzen.data.local.database.ZenSathiDatabase
import com.example.studyzen.data.local.entity.JournalEntity
import com.example.studyzen.data.repository.ZenSathiRepositoryImpl
import com.example.studyzen.ui.components.ZenSathiCard
import com.example.studyzen.ui.components.ZenSathiElevatedCard
import com.example.studyzen.ui.components.ZenSathiGradientCard
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiTextField
import com.example.studyzen.ui.theme.HighlightYellow
import com.example.studyzen.ui.theme.Lavender
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.SecondaryMint
import com.example.studyzen.ui.theme.ZenSathiTheme
import com.example.studyzen.ui.theme.TextDark
import com.example.studyzen.ui.viewmodels.JournalViewModel

val moodTags = listOf("😊 Happy", "🧘 Calm", "🎯 Focused", "😴 Tired", "😫 Overwhelmed")

/**
 * Phase 11 Personal Journal Screen matching design reference.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(
    modifier: Modifier = Modifier,
    viewModel: JournalViewModel? = null
) {
    val context = LocalContext.current
    val effectiveViewModel = remember {
        viewModel ?: run {
            val db = ZenSathiDatabase.getInstance(context)
            val repo = ZenSathiRepositoryImpl(db)
            JournalViewModel(repo)
        }
    }

    val uiState by effectiveViewModel.uiState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var isAddDialogVisible by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<JournalEntity?>(null) }

    val filteredList = uiState.journals.filter { entry ->
        searchQuery.isBlank() ||
                entry.title.contains(searchQuery, ignoreCase = true) ||
                entry.content.contains(searchQuery, ignoreCase = true) ||
                entry.moodTag.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Self-Care Journal",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                actions = {
                    IconButton(onClick = {
                        editingEntry = null
                        isAddDialogVisible = true
                    }) {
                        Text(text = "✍️", fontSize = 22.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Self-Care Banner (Matching Right Phone Screen in Image)
            ZenSathiGradientCard {
                Text(
                    text = "Self-Care & Reflection Journal ✍️",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Update your healthy lifestyle habits, gratitude notes, and daily reflections whenever you make positive changes!",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.White.copy(alpha = 0.9f)
                    )
                )
            }

            // Privacy Security Notice
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(HighlightYellow.copy(alpha = 0.4f))
                    .padding(12.dp)
            ) {
                Text(
                    text = "🔒 Privacy Protection: Your journal entries are stored locally on your device and are never shared without consent.",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextDark,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }

            // Search Bar
            ZenSathiTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = "Search Personal Entries",
                placeholder = "Search keywords, gratitude, reflections..."
            )

            // New Entry Primary Action Button
            ZenSathiPrimaryButton(
                text = "+ Write New Reflection",
                onClick = {
                    editingEntry = null
                    isAddDialogVisible = true
                }
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Journal Entries List
            Text(
                text = "Past Entries (${filteredList.size})",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )

            if (filteredList.isEmpty()) {
                ZenSathiCard {
                    Text(
                        text = if (searchQuery.isBlank()) "No journal entries yet. Tap '+ Write New Reflection' to create your first self-care note!" else "No entries match '$searchQuery'.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                filteredList.forEach { entry ->
                    JournalEntryCard(
                        entry = entry,
                        onEdit = {
                            editingEntry = entry
                            isAddDialogVisible = true
                        },
                        onDelete = { effectiveViewModel.deleteJournalEntry(entry) }
                    )
                }
            }
        }
    }

    // Add / Edit Journal Entry Dialog
    if (isAddDialogVisible) {
        AddEditJournalDialog(
            editingEntry = editingEntry,
            onDismiss = { isAddDialogVisible = false },
            onSave = { title, content, tag ->
                if (editingEntry != null) {
                    effectiveViewModel.updateJournalEntry(editingEntry!!.copy(title = title, content = content, moodTag = tag))
                } else {
                    effectiveViewModel.addJournalEntry(title, content, tag)
                }
                isAddDialogVisible = false
            }
        )
    }
}

@Composable
private fun JournalEntryCard(
    entry: JournalEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    ZenSathiElevatedCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Lavender.copy(alpha = 0.3f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = entry.moodTag,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = entry.dateString,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = entry.content,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "✏️ Edit",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = PrimaryPurple,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(onClick = onEdit)
                        .padding(4.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "🗑️ Delete",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(onClick = onDelete)
                        .padding(4.dp)
                )
            }
        }
    }
}

@Composable
fun AddEditJournalDialog(
    editingEntry: JournalEntity?,
    onDismiss: () -> Unit,
    onSave: (title: String, content: String, moodTag: String) -> Unit
) {
    var title by remember { mutableStateOf(editingEntry?.title ?: "Daily Gratitude") }
    var content by remember { mutableStateOf(editingEntry?.content ?: "") }
    var selectedTag by remember { mutableStateOf(editingEntry?.moodTag ?: moodTags[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (editingEntry != null) "Edit Entry" else "New Reflection",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ZenSathiTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Title",
                    placeholder = "e.g. Grateful for study progress"
                )

                Text(
                    text = "Select Mood Tag:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    moodTags.take(3).forEach { tag ->
                        val isSelected = selectedTag == tag
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) PrimaryPurple else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { selectedTag = tag }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = tag.split(" ")[0],
                                fontSize = 16.sp
                            )
                        }
                    }
                }

                ZenSathiTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = "Journal / Gratitude Entry",
                    placeholder = "Write your thoughts...",
                    singleLine = false,
                    modifier = Modifier.height(120.dp)
                )
            }
        },
        confirmButton = {
            ZenSathiPrimaryButton(
                text = if (editingEntry != null) "Update" else "Save Entry",
                onClick = { onSave(title, content, selectedTag) }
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
fun JournalScreenPreview() {
    ZenSathiTheme {
        JournalScreen()
    }
}
