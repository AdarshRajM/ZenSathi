package com.example.studyzen.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studyzen.ui.components.StudentAvatar
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleProfileSetupScreen(
    googleEmail: String,
    googleName: String,
    onCompleteProfile: (institution: String, course: String, department: String, semester: String, transferDemo: Boolean) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf(googleName.ifBlank { "Student" }) }
    var institution by remember { mutableStateOf("ZenSathi University") }
    var course by remember { mutableStateOf("B.Tech") }
    var department by remember { mutableStateOf("Computer Science") }
    var semester by remember { mutableStateOf("Semester 5") }
    var transferGuestDemo by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Complete Profile") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            StudentAvatar(name = name, size = 72.dp)
            Text(googleEmail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(modifier = Modifier.height(8.dp))

            ZenSathiTextField(value = name, onValueChange = { name = it }, label = "Full Name")
            ZenSathiTextField(value = institution, onValueChange = { institution = it }, label = "Institution")

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ZenSathiTextField(value = course, onValueChange = { course = it }, label = "Course", modifier = Modifier.weight(1f))
                ZenSathiTextField(value = semester, onValueChange = { semester = it }, label = "Semester", modifier = Modifier.weight(1f))
            }

            ZenSathiTextField(value = department, onValueChange = { department = it }, label = "Department")

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = transferGuestDemo,
                    onCheckedChange = { transferGuestDemo = it }
                )
                Text("Transfer Guest Demo Progress to New Account", style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(16.dp))

            ZenSathiPrimaryButton(
                text = "Save Profile & Launch",
                onClick = {
                    onCompleteProfile(institution, course, department, semester, transferGuestDemo)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
