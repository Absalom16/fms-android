package com.skyway.app.ui.home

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.skyway.app.data.model.Booking
import com.skyway.app.ui.components.*
import com.skyway.app.ui.theme.*

@Composable
fun HomeScreen(
    onSearchFlights: () -> Unit,
    onMyBookings: () -> Unit,
    onProfile: () -> Unit,
    onBookingDetail: (Int) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    when {
        state.isLoading -> LoadingScreen()
        else -> HomeContent(state, onSearchFlights, onMyBookings, onProfile, onBookingDetail, viewModel::load)
    }
}

@Composable
private fun HomeContent(
    state: HomeUiState,
    onSearchFlights: () -> Unit,
    onMyBookings: () -> Unit,
    onProfile: () -> Unit,
    onBookingDetail: (Int) -> Unit,
    onRetry: () -> Unit
) {
    val user = state.user
    val displayName = listOfNotNull(user?.firstName, user?.lastName)
        .joinToString(" ").ifEmpty { user?.email ?: "Traveler" }
    val firstName = displayName.split(" ").firstOrNull() ?: "Traveler"

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .verticalScroll(rememberScrollState())
    ) {

        // ── Hero header ───────────────────────────────────────────────────
        Box(
            Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Brand900, Brand700)))
        ) {
            // Decorative blobs
            Box(Modifier.size(180.dp).offset(x = 240.dp, y = (-60).dp).clip(RoundedCornerShape(90.dp)).background(Color.White.copy(0.04f)))
            Box(Modifier.size(120.dp).offset(x = 290.dp, y = 40.dp).clip(RoundedCornerShape(60.dp)).background(Color.White.copy(0.04f)))

            Column(
                Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top = 44.dp, bottom = 64.dp)
            ) {
                // Greeting row
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Good ${greeting()},  👋",
                            fontSize = 13.sp, color = Color.White.copy(0.65f)
                        )
                        Text(
                            firstName,
                            fontWeight = FontWeight.Black, fontSize = 26.sp, color = Color.White
                        )
                    }
                    IconButton(onClick = onProfile) {
                        InitialsAvatar(displayName, size = 42)
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Search bar CTA
                Surface(
                    onClick = onSearchFlights,
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(0.15f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.Search, null, tint = Color.White.copy(0.7f))
                        Text("Where do you want to fly?", color = Color.White.copy(0.65f), fontSize = 15.sp)
                    }
                }
            }
        }

        // ── Stats strip (overlaps hero) ───────────────────────────────────
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .offset(y = (-28).dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(Icons.Default.BookOnline,   state.totalBookings.toString(), "Bookings",  Brand50,  Brand700,  Modifier.weight(1f))
            StatCard(Icons.Default.CheckCircle,  state.confirmedBookings.toString(), "Confirmed", Green50,  Green600,  Modifier.weight(1f))
            StatCard(Icons.Default.Stars,        "Gold",                             "Status",    Amber50,  Amber500,  Modifier.weight(1f))
        }

        // ── Quick actions ─────────────────────────────────────────────────
        Column(Modifier.padding(horizontal = 16.dp).offset(y = (-12).dp)) {
            SectionHeader("Quick Actions")
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionCard(
                    label   = "Search\nFlights",
                    icon    = Icons.Default.FlightTakeoff,
                    bgColor = Brand600,
                    modifier = Modifier.weight(1f),
                    onClick  = onSearchFlights
                )
                QuickActionCard(
                    label   = "My\nBookings",
                    icon    = Icons.Default.BookOnline,
                    bgColor = Color(0xFF7C3AED),
                    modifier = Modifier.weight(1f),
                    onClick  = onMyBookings
                )
                QuickActionCard(
                    label   = "My\nProfile",
                    icon    = Icons.Default.Person,
                    bgColor = Green600,
                    modifier = Modifier.weight(1f),
                    onClick  = onProfile
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // ── Recent bookings ───────────────────────────────────────────────
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader("Recent Bookings")
                TextButton(onClick = onMyBookings) {
                    Text("See all", color = Brand600, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(10.dp))

            if (state.error != null) {
                ErrorMessage(state.error, onRetry)
            } else if (state.recentBookings.isEmpty()) {
                EmptyBookings(onSearchFlights)
            } else {
                state.recentBookings.forEach { booking ->
                    BookingSummaryRow(booking) { onBookingDetail(booking.id) }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    value: String,
    label: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = fg, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(value, fontWeight = FontWeight.Black, fontSize = 18.sp, color = Slate900)
            Text(label, fontSize = 10.sp, color = Slate400, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun QuickActionCard(
    label: String,
    icon: ImageVector,
    bgColor: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = modifier.aspectRatio(1f)
    ) {
        Column(
            Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(bgColor, bgColor.copy(0.75f)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                label,
                fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Slate700,
                lineHeight = 15.sp, textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BookingSummaryRow(booking: Booking, onClick: () -> Unit) {
    val origin = booking.flight?.route?.originAirport?.iataCode ?: "---"
    val dest   = booking.flight?.route?.destinationAirport?.iataCode ?: "---"
    val date   = booking.flight?.departureTime?.let { formatDate(it) } ?: "--"

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brand50),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.FlightTakeoff, null, tint = Brand600, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "$origin  →  $dest",
                    fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Slate900
                )
                Text(date, fontSize = 12.sp, color = Slate400)
            }
            Column(horizontalAlignment = Alignment.End) {
                StatusBadge(booking.status ?: "pending")
                Spacer(Modifier.height(4.dp))
                Text(
                    formatCurrency(booking.totalPrice),
                    fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Brand700
                )
            }
        }
    }
}

@Composable
private fun EmptyBookings(onSearch: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(72.dp).clip(RoundedCornerShape(20.dp)).background(Brand50),
            contentAlignment = Alignment.Center
        ) {
            Text("✈", fontSize = 32.sp)
        }
        Spacer(Modifier.height(14.dp))
        Text("No bookings yet", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Slate700)
        Text("Start exploring destinations", fontSize = 13.sp, color = Slate400)
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onSearch,
            shape  = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Brand600)
        ) {
            Icon(Icons.Default.Search, null, Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Search Flights", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(text, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Slate900)
}

private fun greeting(): String {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when { hour < 12 -> "morning"; hour < 17 -> "afternoon"; else -> "evening" }
}
