package com.skyway.app.ui.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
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
import com.skyway.app.ui.bookings.MyBookingsViewModel
import com.skyway.app.ui.components.LoadingScreen
import com.skyway.app.ui.components.SkyCard
import com.skyway.app.ui.components.SkyWayButton
import com.skyway.app.ui.components.formatCurrency
import com.skyway.app.ui.components.formatDate
import com.skyway.app.ui.components.formatTime
import com.skyway.app.ui.theme.*

@Composable
fun BookingConfirmationScreen(
    bookingId: Int,
    onGoHome: () -> Unit,
    onViewBookings: () -> Unit,
    viewModel: MyBookingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(bookingId) { viewModel.loadBookingDetail(bookingId) }

    val booking = state.selectedBooking

    if (state.isLoading) {
        LoadingScreen()
        return
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))

        // Success animation
        Box(
            Modifier.size(100.dp).clip(RoundedCornerShape(50.dp)).background(Brush.linearGradient(listOf(Green400, Green600))),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.CheckCircle, null, tint = Color.White, modifier = Modifier.size(56.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("Booking Confirmed!", fontWeight = FontWeight.Black, fontSize = 26.sp, color = Slate900)
        Text("Your flight has been booked successfully", fontSize = 14.sp, color = Slate500, textAlign = TextAlign.Center)

        Spacer(Modifier.height(28.dp))

        if (booking != null) {
            // PNR card
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Brush.horizontalGradient(listOf(Brand700, Brand500))).padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("Booking Reference", fontSize = 13.sp, color = Color.White.copy(0.7f))
                    Spacer(Modifier.height(4.dp))
                    Text(booking.pnrCode ?: "N/A", fontWeight = FontWeight.Black, fontSize = 28.sp, color = Color.White, letterSpacing = 4.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Keep this reference for check-in", fontSize = 11.sp, color = Color.White.copy(0.6f))
                }
            }

            Spacer(Modifier.height(16.dp))

            SkyCard {
                Text("Flight Details", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Slate700)
                Spacer(Modifier.height(12.dp))
                val flight = booking.flight
                val origin = flight?.route?.originAirport
                val dest   = flight?.route?.destinationAirport

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(formatTime(flight?.departureTime ?: ""), fontWeight = FontWeight.Black, fontSize = 28.sp, color = Slate900)
                        Text(origin?.iataCode ?: "--", fontWeight = FontWeight.SemiBold, color = Slate500)
                        Text(origin?.city ?: "", fontSize = 11.sp, color = Slate400)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("✈", fontSize = 22.sp)
                        Divider(Modifier.width(60.dp), color = Brand200)
                        Text("Non-stop", fontSize = 10.sp, color = Slate400)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(formatTime(flight?.arrivalTime ?: ""), fontWeight = FontWeight.Black, fontSize = 28.sp, color = Slate900)
                        Text(dest?.iataCode ?: "--", fontWeight = FontWeight.SemiBold, color = Slate500)
                        Text(dest?.city ?: "", fontSize = 11.sp, color = Slate400)
                    }
                }

                Spacer(Modifier.height(12.dp))
                Divider(color = Slate100)
                Spacer(Modifier.height(12.dp))

                ConfirmRow("Date", formatDate(flight?.departureTime ?: ""))
                ConfirmRow("Seat", booking.seat?.seatNumber ?: "--")
                ConfirmRow("Class", booking.cabinClass?.replaceFirstChar { it.uppercase() } ?: "--")
                ConfirmRow("Total Paid", formatCurrency(booking.totalPrice))
            }
        }

        Spacer(Modifier.height(24.dp))

        SkyWayButton("View My Bookings", onClick = onViewBookings, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onGoHome, modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.Home, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Go Home")
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun ConfirmRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = Slate500)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Slate800)
    }
}
