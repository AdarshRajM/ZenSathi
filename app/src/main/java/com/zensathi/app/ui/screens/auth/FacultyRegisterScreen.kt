package com.example.studyzen.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.studyzen.ui.components.ZenSathiLogo
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiTextField

@Composable
fun FacultyRegisterScreen(
    viewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    
    var facultyId by remember { mutableStateOf("") }
    var institution by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var designation by remember { mutableStateOf("") }
    var subjectsTaught by remember { mutableStateOf("") }

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess && uiState.role == "FACULTY") {
            onRegisterSuccess()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            ZenSathiLogo(modifier = Modifier.size(100.dp))
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Faculty Registration",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Note: Faculty accounts require admin approval.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))

            if (!uiState.errorMessage.isNullOrEmpty()) {
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            ZenSathiTextField(
                value = name,
                onValueChange = { name = it },
                label = "Full Name"
            )
            Spacer(modifier = Modifier.height(12.dp))
            ZenSathiTextField(
                value = email,
                onValueChange = { email = it },
                label = "Official Email",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            Spacer(modifier = Modifier.height(12.dp))
            ZenSathiTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )
            Spacer(modifier = Modifier.height(12.dp))
            ZenSathiTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = "Confirm Password",
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            Text("Professional Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            
            ZenSathiTextField(
                value = facultyId,
                onValueChange = { facultyId = it },
                label = "Faculty ID"
            )
            Spacer(modifier = Modifier.height(12.dp))
            ZenSathiTextField(
                value = institution,
                onValueChange = { institution = it },
                label = "Institution"
            )
            Spacer(modifier = Modifier.height(12.dp))
            ZenSathiTextField(
                value = department,
                onValueChange = { department = it },
                label = "Department"
            )
            Spacer(modifier = Modifier.height(12.dp))
            ZenSathiTextField(
                value = designation,
                onValueChange = { designation = it },
                label = "Designation (e.g., Professor)"
            )
            Spacer(modifier = Modifier.height(12.dp))
            ZenSathiTextField(
                value = subjectsTaught,
                onValueChange = { subjectsTaught = it },
                label = "Subjects Taught"
            )

            Spacer(modifier = Modifier.height(32.dp))
            if (uiState.isLoading) {
                CircularProgressIndicator()
            } else {
                ZenSathiPrimaryButton(
                    text = "Submit for Approval",
                    onClick = {
                        viewModel.registerFaculty(name, email, password, confirmPassword, facultyId, institution, department, designation, subjectsTaught) {}
                    }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onBack) {
                Text("Back to Role Selection")
            }
        }
    }
}
