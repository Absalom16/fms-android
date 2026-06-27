package com.skyway.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.skyway.app.ui.components.*
import com.skyway.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var editing by remember { mutableStateOf(false) }
    var phone          by remember { mutableStateOf("") }
    var address        by remember { mutableStateOf("") }
    var emergencyName  by remember { mutableStateOf("") }
    var emergencyPhone by remember { mutableStateOf("") }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.profile, state.user) {
        phone          = state.user?.phone ?: ""
        address        = state.profile?.address ?: ""
        emergencyName  = state.profile?.emergencyContactName ?: ""
        emergencyPhone = state.profile?.emergencyContactPhone ?: ""
    }
    LaunchedEffect(state.saveSuccess) {
        if (state.saveSuccess) { editing = false; viewModel.clearFlags() }
    }

    val user        = state.user
    val profile     = state.profile
    val displayName = listOfNotNull(user?.firstName, user?.lastName).joinToString(" ").ifEmpty { "User" }
    val initials    = displayName.split(" ").take(2).joinToString("") { it.firstOrNull()?.uppercase() ?: "" }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .verticalScroll(rememberScrollState())
    ) {
        // ── Gradient hero ────────────────────────────────────────────────
        Box(
            Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Brand900, Color(0xFF0F172A))))
        ) {
            // Decorative circles
            Box(Modifier.size(160.dp).offset(x = 220.dp, y = (-40).dp).clip(RoundedCornerShape(80.dp)).background(Color.White.copy(0.04f)))
            Box(Modifier.size(100.dp).offset(x = 260.dp, y = 40.dp).clip(RoundedCornerShape(50.dp)).background(Color.White.copy(0.04f)))

            Column(Modifier.padding(horizontal = 20.dp, vertical = 24.dp).padding(top = 8.dp)) {
                // Back + edit row
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White.copy(0.6f))
                    }
                    if (!editing) {
                        IconButton(onClick = { editing = true }) {
                            Icon(Icons.Default.Edit, null, tint = Color.White.copy(0.6f))
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Avatar + info
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(initials, fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "PASSENGER",
                            fontSize = 10.sp, color = Color.White.copy(0.5f),
                            fontWeight = FontWeight.Bold, letterSpacing = 2.sp
                        )
                        Text(displayName, fontWeight = FontWeight.Black, fontSize = 20.sp, color = Color.White)
                        Text(user?.email ?: "", fontSize = 12.sp, color = Color.White.copy(0.55f))
                        Spacer(Modifier.height(8.dp))
                        Surface(shape = RoundedCornerShape(20.dp), color = Color.White.copy(0.15f)) {
                            Text(
                                user?.role?.replaceFirstChar { it.uppercase() } ?: "Passenger",
                                fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Stats strip
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(0.08f))
                ) {
                    HeroStat("Bookings", state.totalBookings.toString(), Modifier.weight(1f))
                    Box(Modifier.width(1.dp).height(48.dp).background(Color.White.copy(0.12f)).align(Alignment.CenterVertically))
                    HeroStat("Points", profile?.loyaltyPoints?.toString() ?: "0", Modifier.weight(1f))
                    Box(Modifier.width(1.dp).height(48.dp).background(Color.White.copy(0.12f)).align(Alignment.CenterVertically))
                    HeroStat("Tier", profile?.loyaltyTier?.uppercase() ?: "BLUE", Modifier.weight(1f))
                }
            }
        }

        // ── Body ─────────────────────────────────────────────────────────
        Column(
            Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Loyalty card
            if (profile != null) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF1A1A2E), Color(0xFF16213E))))
                        .padding(20.dp)
                ) {
                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("✈  SkyWay", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White.copy(0.8f))
                            Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFFACC15).copy(0.2f)) {
                                Text(
                                    profile.loyaltyTier?.uppercase() ?: "BLUE",
                                    fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFACC15),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(
                            profile.frequentFlyerNumber ?: "SW-000000",
                            fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White, letterSpacing = 2.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "${profile.loyaltyPoints ?: 0} points",
                            fontWeight = FontWeight.Black, fontSize = 22.sp, color = Color(0xFFFACC15)
                        )
                    }
                }
            }

            // Account info
            SkyCard {
                SectionLabel("Account Information")
                Spacer(Modifier.height(12.dp))
                ProfileInfoRow(Icons.Default.Email, "Email", user?.email ?: "--")
                ProfileInfoRow(Icons.Default.Person, "Name", displayName)
                if (editing) {
                    Spacer(Modifier.height(8.dp))
                    SkyWayTextField(value = phone, onValueChange = { phone = it }, label = "Phone",
                        leadingIcon = { Icon(Icons.Default.Phone, null, tint = Brand500) })
                    Spacer(Modifier.height(8.dp))
                    SkyWayTextField(value = address, onValueChange = { address = it }, label = "Address",
                        leadingIcon = { Icon(Icons.Default.Home, null, tint = Brand500) })
                } else {
                    ProfileInfoRow(Icons.Default.Phone, "Phone", user?.phone ?: "--")
                    ProfileInfoRow(Icons.Default.Home, "Address", profile?.address ?: "--")
                }
            }

            // Emergency contact
            SkyCard {
                SectionLabel("Emergency Contact")
                Spacer(Modifier.height(12.dp))
                if (editing) {
                    SkyWayTextField(value = emergencyName, onValueChange = { emergencyName = it }, label = "Contact Name")
                    Spacer(Modifier.height(8.dp))
                    SkyWayTextField(value = emergencyPhone, onValueChange = { emergencyPhone = it }, label = "Contact Phone")
                } else {
                    ProfileInfoRow(Icons.Default.Person, "Name", profile?.emergencyContactName ?: "--")
                    ProfileInfoRow(Icons.Default.Phone, "Phone", profile?.emergencyContactPhone ?: "--")
                }
            }

            if (state.error != null) {
                Surface(shape = RoundedCornerShape(12.dp), color = Red50) {
                    Text(state.error!!, color = Red500, fontSize = 13.sp, modifier = Modifier.padding(12.dp))
                }
            }

            if (editing) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { editing = false },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Cancel") }
                    SkyWayButton(
                        text = "Save Changes",
                        onClick = {
                            viewModel.updateProfile(
                                mapOf(
                                    "phone"                   to phone.ifBlank { null },
                                    "address"                 to address.ifBlank { null },
                                    "emergency_contact_name"  to emergencyName.ifBlank { null },
                                    "emergency_contact_phone" to emergencyPhone.ifBlank { null }
                                )
                            )
                        },
                        loading  = state.isLoading,
                        modifier = Modifier.weight(1f).height(48.dp)
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            OutlinedButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Red500)
            ) {
                Icon(Icons.Default.Logout, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }

            Spacer(Modifier.height(16.dp))
        }

        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title    = { Text("Sign Out", fontWeight = FontWeight.Bold) },
                text     = { Text("Are you sure you want to sign out?") },
                confirmButton = {
                    TextButton(onClick = { viewModel.logout(); onLogout() }) {
                        Text("Sign Out", color = Red500, fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = { TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") } }
            )
        }
    }
}

@Composable
private fun HeroStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Black, fontSize = 20.sp, color = Color.White)
        Text(label, fontSize = 10.sp, color = Color.White.copy(0.5f), fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Slate700)
}

@Composable
private fun ProfileInfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Slate100),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Slate500, modifier = Modifier.size(15.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 11.sp, color = Slate400)
            Text(value, fontSize = 14.sp, color = Slate800, fontWeight = FontWeight.Medium)
        }
    }
}
