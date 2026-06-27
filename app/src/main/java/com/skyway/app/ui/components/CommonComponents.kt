package com.skyway.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skyway.app.ui.theme.*

@Composable
fun SkyWayButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    variant: ButtonVariant = ButtonVariant.Primary
) {
    val colors = when (variant) {
        ButtonVariant.Primary  -> ButtonDefaults.buttonColors(containerColor = Brand600, contentColor = Color.White)
        ButtonVariant.Outline  -> ButtonDefaults.outlinedButtonColors(contentColor = Brand600)
        ButtonVariant.Ghost    -> ButtonDefaults.textButtonColors(contentColor = Brand600)
        ButtonVariant.Danger   -> ButtonDefaults.buttonColors(containerColor = Red500, contentColor = Color.White)
    }

    if (variant == ButtonVariant.Outline) {
        OutlinedButton(
            onClick = onClick, modifier = modifier, enabled = enabled && !loading,
            colors = colors, shape = RoundedCornerShape(14.dp),
            border = ButtonDefaults.outlinedButtonBorder
        ) {
            if (loading) { CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) }
            else         { Text(text, fontWeight = FontWeight.SemiBold) }
        }
    } else {
        Button(
            onClick = onClick, modifier = modifier, enabled = enabled && !loading,
            colors = colors, shape = RoundedCornerShape(14.dp)
        ) {
            if (loading) { CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp) }
            else         { Text(text, fontWeight = FontWeight.SemiBold) }
        }
    }
}

enum class ButtonVariant { Primary, Outline, Ghost, Danger }

@Composable
fun SkyWayTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    trailingIcon: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    singleLine: Boolean = true,
    readOnly: Boolean = false,
    enabled: Boolean = true,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
    keyboardOptions: androidx.compose.foundation.text.KeyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default
) {
    Column(modifier) {
        OutlinedTextField(
            value = value, onValueChange = onValueChange,
            label = { Text(label, fontSize = 13.sp) },
            placeholder = { Text(placeholder, color = Slate400) },
            trailingIcon = trailingIcon, leadingIcon = leadingIcon,
            isError = isError, singleLine = singleLine,
            readOnly = readOnly, enabled = enabled,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor   = Brand500,
                unfocusedBorderColor = Slate200,
                focusedLabelColor    = Brand600,
                cursorColor          = Brand600,
                containerColor       = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
        )
        if (isError && errorMessage != null) {
            Text(errorMessage, color = Red500, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 4.dp, top = 4.dp))
        }
    }
}

@Composable
fun SkyCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(20.dp), content = content)
    }
}

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val (bg, text, label) = when (status.lowercase()) {
        "confirmed"  -> Triple(Green50, Green600, "Confirmed")
        "pending"    -> Triple(Amber50, Amber500, "Pending")
        "cancelled"  -> Triple(Red50, Red500, "Cancelled")
        "checked_in" -> Triple(Brand50, Brand600, "Checked In")
        "boarded"    -> Triple(Color(0xFFF5F3FF), Color(0xFF7C3AED), "Boarded")
        "scheduled"  -> Triple(Brand50, Brand600, "Scheduled")
        "boarding"   -> Triple(Color(0xFFF5F3FF), Color(0xFF6D28D9), "Boarding")
        "departed"   -> Triple(Slate100, Slate500, "Departed")
        "arrived"    -> Triple(Green50, Green600, "Arrived")
        "delayed"    -> Triple(Amber50, Amber500, "Delayed")
        else         -> Triple(Slate100, Slate500, status.replaceFirstChar { it.uppercase() })
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(label, color = text, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun InitialsAvatar(name: String, modifier: Modifier = Modifier, size: Int = 48) {
    val initials = name.split(" ").take(2).joinToString("") { it.firstOrNull()?.uppercase() ?: "" }
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Brand600, Brand800))),
        contentAlignment = Alignment.Center
    ) {
        Text(initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = (size / 2.5f).sp)
    }
}

@Composable
fun LoadingScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            CircularProgressIndicator(color = Brand600, strokeWidth = 3.dp)
            Text("Loading...", color = Slate500, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun ErrorMessage(message: String, onRetry: (() -> Unit)? = null) {
    Column(
        Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("⚠️ $message", color = Red500, style = MaterialTheme.typography.bodyMedium)
        if (onRetry != null) {
            SkyWayButton("Retry", onClick = onRetry, variant = ButtonVariant.Outline)
        }
    }
}

@Composable
fun SkyWayTopBar(title: String, onBack: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Slate700
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
    )
}
