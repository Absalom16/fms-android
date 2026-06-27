package com.skyway.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.skyway.app.ui.theme.*

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.success) {
        if (uiState.success) onLoginSuccess()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Brand900, Brand700)))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(72.dp))

            // Logo
            Surface(shape = RoundedCornerShape(20.dp), color = Color.White.copy(alpha = 0.15f), modifier = Modifier.size(72.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text("✈", fontSize = 36.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("SkyWay", fontWeight = FontWeight.Black, fontSize = 32.sp, color = Color.White)
            Text("Your gateway to the world", fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f))

            Spacer(Modifier.height(40.dp))

            // Card
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Welcome back", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White)
                    Text("Sign in to your account", fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f))

                    Spacer(Modifier.height(4.dp))

                    // Email
                    GlassTextField(
                        value = email, onValueChange = { email = it },
                        label = "Email", placeholder = "you@example.com",
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = Color.White.copy(alpha = 0.6f)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    // Password
                    GlassTextField(
                        value = password, onValueChange = { password = it },
                        label = "Password", placeholder = "••••••••",
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = Color.White.copy(alpha = 0.6f)) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    null, tint = Color.White.copy(alpha = 0.6f)
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    if (uiState.error != null) {
                        Surface(shape = RoundedCornerShape(12.dp), color = Red50) {
                            Text(
                                uiState.error!!, color = Red500,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.login(email, password) },
                        enabled = email.isNotBlank() && password.isNotBlank() && !uiState.isLoading,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Brand700)
                    ) {
                        if (uiState.isLoading) CircularProgressIndicator(Modifier.size(20.dp), color = Brand700, strokeWidth = 2.dp)
                        else Text("Sign In", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Text("Don't have an account? ", color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
                        TextButton(onClick = onNavigateToRegister, contentPadding = PaddingValues(0.dp)) {
                            Text("Sign up", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Demo hint
            Surface(shape = RoundedCornerShape(16.dp), color = Color.White.copy(alpha = 0.1f)) {
                Text(
                    "Demo: admin@airline.com / Admin@1234",
                    color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
fun GlassTextField(
    value: String, onValueChange: (String) -> Unit,
    label: String, placeholder: String = "",
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        label = { Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp) },
        placeholder = { Text(placeholder, color = Color.White.copy(alpha = 0.4f)) },
        leadingIcon = leadingIcon, trailingIcon = trailingIcon,
        visualTransformation = visualTransformation, keyboardOptions = keyboardOptions,
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor     = Color.White,
            unfocusedTextColor   = Color.White,
            cursorColor          = Color.White,
            focusedBorderColor   = Color.White.copy(alpha = 0.5f),
            unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
            focusedContainerColor   = Color.White.copy(alpha = 0.1f),
            unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
            focusedLabelColor    = Color.White,
            unfocusedLabelColor  = Color.White.copy(alpha = 0.6f),
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
