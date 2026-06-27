package com.skyway.app.ui.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.skyway.app.data.model.Seat
import com.skyway.app.ui.components.ErrorMessage
import com.skyway.app.ui.components.LoadingScreen
import com.skyway.app.ui.components.SkyWayButton
import com.skyway.app.ui.flights.FlightViewModel
import com.skyway.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeatSelectionScreen(
    flightId: Int,
    cabinClass: String,
    passengers: Int,
    onBookingCreated: (bookingId: Int) -> Unit,
    onBack: () -> Unit,
    flightViewModel: FlightViewModel = hiltViewModel(),
    bookingViewModel: BookingViewModel = hiltViewModel()
) {
    val seatState    by flightViewModel.seatState.collectAsState()
    val bookingState by bookingViewModel.uiState.collectAsState()
    var selectedSeat by remember { mutableStateOf<Seat?>(null) }

    LaunchedEffect(flightId) { flightViewModel.loadSeats(flightId) }
    LaunchedEffect(bookingState.booking) {
        bookingState.booking?.let { onBookingCreated(it.id) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Seat", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            if (selectedSeat != null) {
                Surface(shadowElevation = 8.dp) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Seat ${selectedSeat!!.seatNumber}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(selectedSeat!!.seatClass.replaceFirstChar { it.uppercase() }, fontSize = 12.sp, color = Slate500)
                        }
                        SkyWayButton(
                            text = if (bookingState.isLoading) "Creating…" else "Confirm Seat",
                            onClick = {
                                bookingViewModel.createBooking(
                                    flightId   = flightId,
                                    seatId     = selectedSeat!!.id,
                                    cabinClass = cabinClass,
                                    passengers = passengers
                                )
                            },
                            loading  = bookingState.isLoading,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                seatState.isLoading -> LoadingScreen()
                seatState.error != null -> ErrorMessage(seatState.error!!)
                else -> {
                    if (bookingState.error != null) {
                        LaunchedEffect(bookingState.error) { bookingViewModel.clearError() }
                    }
                    LazyColumn(contentPadding = PaddingValues(16.dp)) {
                        item {
                            SeatLegend()
                            Spacer(Modifier.height(16.dp))
                        }
                        val grouped = seatState.seats.groupBy { it.seatNumber?.dropLast(1) ?: "" }
                        items(grouped.entries.sortedBy { it.key }.toList()) { (row, seats) ->
                            SeatRow(row, seats, selectedSeat?.id) { seat ->
                                selectedSeat = if (selectedSeat?.id == seat.id) null else seat
                            }
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeatLegend() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        LegendItem(Color(0xFFD1FAE5), Color(0xFF059669), "Available")
        LegendItem(Brand100, Brand600, "Selected")
        LegendItem(Slate100, Slate400, "Occupied")
    }
}

@Composable
private fun LegendItem(bg: Color, fg: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(18.dp).clip(RoundedCornerShape(4.dp)).background(bg).border(1.dp, fg, RoundedCornerShape(4.dp)))
        Text(label, fontSize = 11.sp, color = Slate500)
    }
}

@Composable
private fun SeatRow(row: String, seats: List<Seat>, selectedId: Int?, onSelect: (Seat) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(row, fontSize = 11.sp, color = Slate400, modifier = Modifier.width(24.dp))
        seats.sortedBy { it.seatNumber }.forEach { seat ->
            val isSelected  = seat.id == selectedId
            val isAvailable = seat.isAvailable == true
            val (bg, border, textColor) = when {
                isSelected  -> Triple(Brand100, Brand600, Brand700)
                isAvailable -> Triple(Color(0xFFD1FAE5), Color(0xFF059669), Color(0xFF059669))
                else        -> Triple(Slate100, Slate200, Slate300)
            }
            Box(
                Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(bg)
                    .border(1.5.dp, border, RoundedCornerShape(8.dp))
                    .then(if (isAvailable) Modifier.clickable { onSelect(seat) } else Modifier),
                contentAlignment = Alignment.Center
            ) {
                Text(seat.seatNumber?.takeLast(1) ?: "", fontSize = 10.sp, color = textColor, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
