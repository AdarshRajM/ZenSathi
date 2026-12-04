package com.example.studyzen.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.studyzen.ui.components.PasswordTextField
import com.example.studyzen.ui.components.ZenSathiLogo
import com.example.studyzen.ui.components.ZenSathiOutlinedButton
import com.example.studyzen.ui.components.ZenSathiPrimaryButton
import com.example.studyzen.ui.components.ZenSathiTextField
import com.example.studyzen.ui.theme.HighlightYellow
import com.example.studyzen.ui.theme.PrimaryPurple
import com.example.studyzen.ui.theme.SecondaryMint
import com.example.studyzen.ui.theme.TextDark

/**
 * ZenSathi Login Screen matching Phase 29 specifications.
 */
@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: (String?) -> Unit,
    onNavigateToRoleSelection: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onGuestLogin: () -> Unit,
    onGoogleSignIn: () -> Unit = {},
    onNavigateToPrivacy: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Dev Mode Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(HighlightYellow.copy(alpha = 0.4f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "⚡ ZenSathi — Secure Authentication & Data Privacy Active",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextDark,
                        fontWeight = FontWeight.SemiBold
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Logo Header
            ZenSathiLogo(
                logoSize = 90.dp,
                showText = true,
                showTagline = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Continue with Google Button
            ZenSathiOutlinedButton(
                text = "🌐 Continue with Google",
                onClick = onGoogleSignIn,
                borderColor = PrimaryPurple,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(modifier = Modifier.weight(1f))
                Text("  OR EMAIL SIGN IN  ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Form Inputs
            ZenSathiTextField(
                value = email,
                onValueChange = { email = it; viewModel.clearError() },
                label = "Email Address",
                placeholder = "student@zensathi.app"
            )

            Spacer(modifier = Modifier.height(12.dp))

            PasswordTextField(
                value = password,
                onValueChange = { password = it; viewModel.clearError() },
                label = "Password",
                placeholder = "Enter password"
            )

            // Forgot Password
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Forgot Password?",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = PrimaryPurple,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onNavigateToForgotPassword() }
                        .padding(4.dp)
                )
            }

            // Error Display
            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Submit & Guest Demo Buttons
            if (uiState.isLoading) {
                CircularProgressIndicator(color = PrimaryPurple)
            } else {
                ZenSathiPrimaryButton(
                    text = "Sign In",
                    onClick = {
                        viewModel.login(email, password, onLoginSuccess)
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                ZenSathiOutlinedButton(
                    text = "Login as Guest (Explore Demo Mode) 🧘",
                    onClick = {
                        viewModel.loginAsGuest(onGuestLogin)
                    },
                    borderColor = SecondaryMint
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Register Navigation
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Don't have an account? ", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "Sign Up",
                    style = MaterialTheme.typography.bodyMedium.copy(color = PrimaryPurple, fontWeight = FontWeight.Bold),
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { onNavigateToRoleSelection() }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Privacy Policy & Terms Link
            Text(
                text = "Privacy Policy & Terms of Service",
                style = MaterialTheme.typography.labelSmall.copy(color = PrimaryPurple, fontWeight = FontWeight.SemiBold),
                modifier = Modifier
                    .clickable { onNavigateToPrivacy() }
                    .padding(8.dp)
            )
        }
    }
}
