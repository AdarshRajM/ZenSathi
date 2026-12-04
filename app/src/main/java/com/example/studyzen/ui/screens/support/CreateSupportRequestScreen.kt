package com.example.studyzen.ui.screens.support

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studyzen.data.model.SupportCategory
import com.example.studyzen.data.model.SupportStatus
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSupportRequestScreen(
    viewModel: SupportRequestViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    var selectedCategory by remember { mutableStateOf(SupportCategory.ACADEMIC_DIFFICULTIES) }
    var selectedStatus by remember { mutableStateOf(SupportStatus.NORMAL) }
    var preferredCommunication by remember { mutableStateOf("Chat") }
    var appointmentSlot by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    LaunchedEffect(uiState.submitSuccess) {
        if (uiState.submitSuccess) {
            viewModel.resetState()
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Request Faculty Support") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Cancel") }
                }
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
            Text("Category", fontWeight = FontWeight.Bold)
            SupportCategory.values().forEach { category ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category }
                    )
                    Text(category.name.replace("_", " "))
                }
            }

            Text("Priority", fontWeight = FontWeight.Bold)
            SupportStatus.values().filter { it != SupportStatus.NORMAL }.forEach { status ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedStatus == status,
                        onClick = { selectedStatus = status }
                    )
                    Text(status.name.replace("_", " "))
                }
            }
            
            Text("Preferred Communication", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("Chat", "Video Call", "In-Person").forEach { comm ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = preferredCommunication == comm,
                            onClick = { preferredCommunication = comm }
                        )
                        Text(comm)
                    }
                }
            }

            ZenSathiTextField(
                value = appointmentSlot,
                onValueChange = { appointmentSlot = it },
                label = "Preferred Timeslot (e.g. Mon 2 PM)"
            )
            
            ZenSathiTextField(
                value = message,
                onValueChange = { message = it },
                label = "Additional Details (Optional)",
                singleLine = false,
                modifier = Modifier.height(100.dp)
            )

            if (uiState.errorMessage != null) {
                Text(uiState.errorMessage!!, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(16.dp))
            ZenSathiPrimaryButton(
                text = "Submit Request",
                onClick = {
                    viewModel.submitRequest(
                        category = selectedCategory,
                        status = selectedStatus,
                        preferredCommunication = preferredCommunication,
                        appointmentSlot = appointmentSlot,
                        requestMessage = message
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
