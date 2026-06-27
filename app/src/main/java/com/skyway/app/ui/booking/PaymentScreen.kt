package com.skyway.app.ui.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.skyway.app.ui.bookings.MyBookingsViewModel
import com.skyway.app.ui.components.*
import com.skyway.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    bookingId: Int,
    onPaymentSuccess: (Int) -> Unit,
    onBack: () -> Unit,
    bookingViewModel: BookingViewModel = hiltViewModel(),
    detailViewModel: MyBookingsViewModel = hiltViewModel()
) {
    val uiState     by bookingViewModel.uiState.collectAsState()
    val detailState by detailViewModel.uiState.collectAsState()
    var paymentMethod by remember { mutableStateOf("mtn_mobile_money") }
    var phone         by remember { mutableStateOf("") }

    LaunchedEffect(bookingId) { detailViewModel.loadBookingDetail(bookingId) }
    LaunchedEffect(uiState.confirmSuccess) {
        if (uiState.confirmSuccess) onPaymentSuccess(bookingId)
    }

    val booking     = detailState.selectedBooking
    val flight      = booking?.flight
    val totalAmount = booking?.totalPrice ?: 0.0
    val origin      = flight?.route?.originAirport?.iataCode ?: "--"
    val dest        = flight?.route?.destinationAirport?.iataCode ?: "--"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payment", fontWeight = FontWeight.Bold) },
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Order summary
            SkyCard {
                Text("Order Summary", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Slate900)
                Spacer(Modifier.height(12.dp))
                SummaryRow("Route", "$origin → $dest")
                SummaryRow("Flight", flight?.flightNumber ?: "--")
                SummaryRow("Date", flight?.departureTime?.let { formatDate(it) } ?: "--")
                SummaryRow("Seat", booking?.seat?.seatNumber ?: "--")
                SummaryRow("Class", booking?.cabinClass?.replaceFirstChar { it.uppercase() } ?: "--")
                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Slate100)
                val tax = totalAmount * 0.16
                SummaryRow("Subtotal", formatCurrency(totalAmount - tax))
                SummaryRow("Tax (16%)", formatCurrency(tax))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Slate900)
                    Text(formatCurrency(totalAmount), fontWeight = FontWeight.Black, fontSize = 18.sp, color = Brand700)
                }
            }

            Text("Payment Method", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Slate900)
            listOf(
                Triple("mtn_mobile_money", "MTN Mobile Money", "🟡"),
                Triple("airtel_money",     "Airtel Money",      "🔴"),
                Triple("credit_card",      "Credit Card",       "💳")
            ).forEach { (value, label, emoji) ->
                val selected = paymentMethod == value
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) Brand50 else Color.White)
                        .border(if (selected) 2.dp else 1.dp, if (selected) Brand500 else Slate200, RoundedCornerShape(14.dp))
                        .clickable { paymentMethod = value }
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(emoji, fontSize = 22.sp)
                        Spacer(Modifier.width(12.dp))
                        Text(label, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 14.sp, color = if (selected) Brand700 else Slate700, modifier = Modifier.weight(1f))
                        RadioButton(selected = selected, onClick = { paymentMethod = value },
                            colors = RadioButtonDefaults.colors(selectedColor = Brand600))
                    }
                }
            }

            if (paymentMethod in listOf("mtn_mobile_money", "airtel_money")) {
                SkyWayTextField(
                    value = phone, onValueChange = { phone = it },
                    label = "Mobile Money Number", placeholder = "+256700000000",
                    leadingIcon = { Icon(Icons.Default.Phone, null, tint = Brand500) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
            }

            if (uiState.error != null) {
                Surface(shape = RoundedCornerShape(12.dp), color = Red50) {
                    Text(uiState.error!!, color = Red500, fontSize = 13.sp, modifier = Modifier.padding(12.dp))
                }
            }

            Button(
                onClick = { bookingViewModel.processPayment(bookingId, paymentMethod, phone.ifBlank { null }, totalAmount) },
                enabled = !uiState.isLoading && (paymentMethod == "credit_card" || phone.isNotBlank()),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Brand600)
            ) {
                if (uiState.isLoading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                else {
                    Icon(Icons.Default.Lock, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Pay ${formatCurrency(totalAmount)}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            Text("Secured by 256-bit SSL encryption", fontSize = 11.sp, color = Slate400,
                modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = Slate500)
        Text(value, fontSize = 13.sp, color = Slate700, fontWeight = FontWeight.Medium)
    }
}
