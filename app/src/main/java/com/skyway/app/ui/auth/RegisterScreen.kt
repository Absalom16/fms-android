package com.skyway.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.skyway.app.ui.theme.*

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var firstName by remember { mutableStateOf("") }
    var lastName  by remember { mutableStateOf("") }
    var email     by remember { mutableStateOf("") }
    var phone     by remember { mutableStateOf("") }
    var password  by remember { mutableStateOf("") }
    var confirmPw by remember { mutableStateOf("") }
    var showPw    by remember { mutableStateOf(false) }
    var role      by remember { mutableStateOf("passenger") }

    val pwMatch = password.isEmpty() || confirmPw.isEmpty() || password == confirmPw

    LaunchedEffect(uiState.success) { if (uiState.success) onRegisterSuccess() }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Brand900, Brand700)))) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(56.dp))
            Text("Create Account", fontWeight = FontWeight.Black, fontSize = 28.sp, color = Color.White)
            Text("Start your journey with SkyWay", fontSize = 14.sp, color = Color.White.copy(0.7f))
            Spacer(Modifier.height(28.dp))

            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Color.White.copy(0.12f))) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GlassTextField(value = firstName, onValueChange = { firstName = it }, label = "First Name", modifier = Modifier.weight(1f))
                        GlassTextField(value = lastName, onValueChange = { lastName = it }, label = "Last Name", modifier = Modifier.weight(1f))
                    }
                    GlassTextField(value = email, onValueChange = { email = it }, label = "Email",
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = Color.White.copy(0.6f)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                    GlassTextField(value = phone, onValueChange = { phone = it }, label = "Phone (optional)",
                        leadingIcon = { Icon(Icons.Default.Phone, null, tint = Color.White.copy(0.6f)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                    GlassTextField(value = password, onValueChange = { password = it }, label = "Password",
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = Color.White.copy(0.6f)) },
                        trailingIcon = { IconButton({ showPw = !showPw }) { Icon(if (showPw) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = Color.White.copy(0.6f)) } },
                        visualTransformation = if (showPw) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
                    GlassTextField(value = confirmPw, onValueChange = { confirmPw = it }, label = "Confirm Password",
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = Color.White.copy(0.6f)) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
                    if (!pwMatch) {
                        Text("Passwords do not match", color = Color(0xFFFFCDD2), fontSize = 12.sp)
                    }
                    if (uiState.error != null) {
                        Surface(shape = RoundedCornerShape(12.dp), color = Red50) {
                            Text(uiState.error!!, color = Red500, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                        }
                    }
                    Button(
                        onClick = { viewModel.register(email, password, firstName, lastName, phone.ifBlank { null }, role) },
                        enabled = listOf(firstName, lastName, email, password).all { it.isNotBlank() } && pwMatch && !uiState.isLoading,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Brand700)
                    ) {
                        if (uiState.isLoading) CircularProgressIndicator(Modifier.size(20.dp), color = Brand700, strokeWidth = 2.dp)
                        else Text("Create Account", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Text("Already have an account? ", color = Color.White.copy(0.6f), fontSize = 14.sp)
                        TextButton(onClick = onNavigateToLogin, contentPadding = PaddingValues(0.dp)) {
                            Text("Sign in", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun GlassTextField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, leadingIcon: @Composable (() -> Unit)? = null, trailingIcon: @Composable (() -> Unit)? = null, visualTransformation: VisualTransformation = VisualTransformation.None, keyboardOptions: KeyboardOptions = KeyboardOptions.Default) {
    OutlinedTextField(value = value, onValueChange = onValueChange,
        label = { Text(label, color = Color.White.copy(0.7f), fontSize = 13.sp) },
        leadingIcon = leadingIcon, trailingIcon = trailingIcon,
        visualTransformation = visualTransformation, keyboardOptions = keyboardOptions,
        singleLine = true, shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = Color.White, focusedBorderColor = Color.White.copy(0.5f), unfocusedBorderColor = Color.White.copy(0.25f), focusedContainerColor = Color.White.copy(0.1f), unfocusedContainerColor = Color.White.copy(0.08f)),
        modifier = modifier.fillMaxWidth()
    )
}
