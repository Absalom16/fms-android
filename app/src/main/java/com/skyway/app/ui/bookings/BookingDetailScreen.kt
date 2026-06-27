package com.skyway.app.ui.bookings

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.skyway.app.data.model.Booking
import com.skyway.app.ui.components.*
import com.skyway.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingDetailScreen(
    bookingId: Int,
    onBack: () -> Unit,
    viewModel: MyBookingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showCancelDialog by remember { mutableStateOf(false) }

    LaunchedEffect(bookingId) { viewModel.loadBookingDetail(bookingId) }
    LaunchedEffect(state.cancelSuccess) {
        if (state.cancelSuccess) { viewModel.clearFlags(); onBack() }
    }

    val booking = state.selectedBooking
    when {
        state.isLoading -> LoadingScreen()
        booking == null -> ErrorMessage("Booking not found")
        else -> BookingDetailContent(
            booking   = booking,
            isLoading = state.isLoading,
            onBack    = onBack,
            onCheckIn = { viewModel.checkIn(bookingId) },
            onCancel  = { showCancelDialog = true }
        )
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title   = { Text("Cancel Booking", fontWeight = FontWeight.Bold) },
            text    = { Text("Are you sure you want to cancel this booking? This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { showCancelDialog = false; viewModel.cancelBooking(bookingId) }) {
                    Text("Yes, Cancel", color = Red500, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) { Text("Keep Booking") }
            }
        )
    }
}

@Composable
private fun BookingDetailContent(
    booking: Booking,
    isLoading: Boolean,
    onBack: () -> Unit,
    onCheckIn: () -> Unit,
    onCancel: () -> Unit
) {
    val flight = booking.flight
    val origin = flight?.route?.originAirport
    val dest   = flight?.route?.destinationAirport
    val status = booking.status ?: "pending"

    Column(Modifier.fillMaxSize().background(Color(0xFFF8FAFC))) {

        // ── Dark hero ────────────────────────────────────────────────────
        Box(
            Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0C1220), Color(0xFF0F2A5C), Color(0xFF0D1A3A))
                    )
                )
        ) {
            // Dot pattern overlay
            Column(Modifier.padding(20.dp)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color.White.copy(0.5f))
                }
                Spacer(Modifier.height(4.dp))

                // Route display
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    // Origin
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            formatTime(flight?.departureTime ?: ""),
                            fontWeight = FontWeight.Black, fontSize = 32.sp, color = Color.White
                        )
                        Text(
                            origin?.iataCode ?: "--",
                            fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.White.copy(0.85f)
                        )
                        Text(origin?.city ?: "", fontSize = 12.sp, color = Color.White.copy(0.5f))
                    }

                    // Centre
                    Column(
                        Modifier.weight(1f).padding(horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            formatDuration(flight?.departureTime ?: "", flight?.arrivalTime ?: ""),
                            fontSize = 11.sp, color = Color.White.copy(0.5f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            HorizontalDivider(Modifier.weight(1f), color = Color.White.copy(0.2f))
                            Icon(Icons.Default.Flight, null, tint = Color.White.copy(0.5f), modifier = Modifier.size(16.dp))
                            HorizontalDivider(Modifier.weight(1f), color = Color.White.copy(0.2f))
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            flight?.flightNumber ?: "",
                            fontSize = 11.sp, color = Color.White.copy(0.5f)
                        )
                    }

                    // Destination
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            formatTime(flight?.arrivalTime ?: ""),
                            fontWeight = FontWeight.Black, fontSize = 32.sp, color = Color.White
                        )
                        Text(
                            dest?.iataCode ?: "--",
                            fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.White.copy(0.85f)
                        )
                        Text(dest?.city ?: "", fontSize = 12.sp, color = Color.White.copy(0.5f))
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Stat pills row
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoPill(Icons.Default.ConfirmationNumber, booking.pnrCode ?: "—", Modifier.weight(1f))
                    InfoPill(Icons.Default.AirlineSeatReclineNormal, booking.seat?.seatNumber ?: "—", Modifier.weight(1f))
                    InfoPill(Icons.Default.EventSeat, booking.cabinClass?.replaceFirstChar { it.uppercase() } ?: "—", Modifier.weight(1f))
                }

                Spacer(Modifier.height(8.dp))
            }
        }

        // ── Scrollable body ───────────────────────────────────────────────
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Status card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 1.dp
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Booking Status", fontSize = 12.sp, color = Slate400)
                        Text(
                            booking.pnrCode ?: "N/A",
                            fontWeight = FontWeight.Black, fontSize = 20.sp, color = Slate900,
                            letterSpacing = 2.sp
                        )
                    }
                    StatusBadge(status)
                }
            }

            // Flight details
            SkyCard {
                SectionLabel("Flight Details")
                Spacer(Modifier.height(12.dp))
                DetailRow("Date", formatDate(flight?.departureTime ?: ""))
                DetailRow("Gate", flight?.gate ?: "TBA")
                DetailRow("Terminal", flight?.terminal ?: "TBA")
                DetailRow("Aircraft", flight?.aircraft?.model ?: "--")
            }

            // Booking info
            SkyCard {
                SectionLabel("Booking Info")
                Spacer(Modifier.height(12.dp))
                DetailRow("Seat", booking.seat?.seatNumber ?: "--")
                DetailRow("Class", booking.cabinClass?.replaceFirstChar { it.uppercase() } ?: "--")
                DetailRow("Passengers", (booking.passengers ?: 1).toString())
                DetailRow("Total Paid", formatCurrency(booking.totalPrice))
            }

            // Actions
            if (status == "confirmed") {
                Button(
                    onClick = onCheckIn, enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape  = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Green600)
                ) {
                    Icon(Icons.Default.CheckCircle, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Check In", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
            if (status in listOf("pending", "confirmed")) {
                OutlinedButton(
                    onClick = onCancel, enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape  = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Red500)
                ) {
                    Icon(Icons.Default.Cancel, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Cancel Booking", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun InfoPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(0.1f))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = Color.White.copy(0.6f), modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(5.dp))
        Text(text, fontSize = 12.sp, color = Color.White.copy(0.85f), fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Slate700)
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = Slate500)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Slate800)
    }
}
