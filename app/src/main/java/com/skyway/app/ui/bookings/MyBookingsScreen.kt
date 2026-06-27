package com.skyway.app.ui.bookings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.skyway.app.data.model.Booking
import com.skyway.app.ui.components.*
import com.skyway.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyBookingsScreen(
    onBookingDetail: (Int) -> Unit,
    onBack: () -> Unit,
    viewModel: MyBookingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var selectedFilter by remember { mutableStateOf<String?>(null) }
    val filters = listOf(
        null        to "All",
        "pending"   to "Pending",
        "confirmed" to "Confirmed",
        "cancelled" to "Cancelled",
        "completed" to "Completed"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Bookings", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(padding)
        ) {
            // Filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { (value, label) ->
                    val selected = selectedFilter == value
                    Surface(
                        onClick = {
                            selectedFilter = value
                            viewModel.loadBookings(value)
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) Brand600 else Color.White,
                        shadowElevation = if (selected) 0.dp else 1.dp
                    ) {
                        Text(
                            label,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) Color.White else Slate600,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            when {
                state.isLoading -> LoadingScreen()
                state.error != null -> ErrorMessage(state.error!!, onRetry = { viewModel.loadBookings(selectedFilter) })
                state.bookings.isEmpty() -> EmptyBookingsState()
                else -> LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            "${state.bookings.size} booking${if (state.bookings.size != 1) "s" else ""}",
                            fontSize = 13.sp, color = Slate400, fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                    items(state.bookings, key = { it.id ?: 0 }) { booking ->
                        BookingCard(booking) { onBookingDetail(booking.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingCard(booking: Booking, onClick: () -> Unit) {
    val origin = booking.flight?.route?.originAirport?.iataCode ?: "---"
    val dest   = booking.flight?.route?.destinationAirport?.iataCode ?: "---"

    Card(
        onClick    = onClick,
        modifier   = Modifier.fillMaxWidth(),
        shape      = RoundedCornerShape(20.dp),
        colors     = CardDefaults.cardColors(containerColor = Color.White),
        elevation  = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            // Accent stripe at top
            Box(
                Modifier.fillMaxWidth().height(3.dp)
                    .background(Color(0xFF2563EB).copy(0.15f))
            )
            Column(Modifier.padding(18.dp)) {
                // Route + status
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    // Icon
                    Box(
                        Modifier
                            .size(42.dp)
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
                            fontWeight = FontWeight.Black, fontSize = 18.sp, color = Slate900
                        )
                        Text(
                            booking.flight?.flightNumber ?: "",
                            fontSize = 12.sp, color = Slate400
                        )
                    }
                    StatusBadge(booking.status ?: "pending")
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = Slate100)
                Spacer(Modifier.height(12.dp))

                // Info row
                Row(Modifier.fillMaxWidth()) {
                    InfoChip(
                        Icons.Default.CalendarToday,
                        booking.flight?.departureTime?.let { formatDate(it) } ?: "--",
                        Modifier.weight(1f)
                    )
                    InfoChip(
                        Icons.Default.AirlineSeatReclineNormal,
                        booking.seat?.seatNumber ?: "--",
                        Modifier.weight(1f)
                    )
                    InfoChip(
                        Icons.Default.ConfirmationNumber,
                        booking.pnrCode ?: "--",
                        Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        formatCurrency(booking.totalPrice),
                        fontWeight = FontWeight.Black, fontSize = 16.sp, color = Brand700
                    )
                    Icon(Icons.Default.ChevronRight, null, tint = Slate300)
                }
            }
        }
    }
}

@Composable
private fun InfoChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, null, tint = Slate400, modifier = Modifier.size(13.dp))
        Text(text, fontSize = 11.sp, color = Slate500, maxLines = 1)
    }
}

@Composable
private fun EmptyBookingsState() {
    Column(
        Modifier.fillMaxSize().padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(80.dp).clip(RoundedCornerShape(20.dp)).background(Brand50),
            contentAlignment = Alignment.Center
        ) {
            Text("🎫", fontSize = 36.sp)
        }
        Spacer(Modifier.height(16.dp))
        Text("No bookings yet", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Slate700)
        Text("Your bookings will appear here", fontSize = 13.sp, color = Slate400)
    }
}
