package com.skyway.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skyway.app.data.model.Flight
import com.skyway.app.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun FlightCard(flight: Flight, cabinClass: String = "economy", onClick: () -> Unit) {
    val priceDisplay = formatCurrency(
        when (cabinClass) {
            "business" -> flight.businessPrice ?: flight.basePrice
            "first"    -> flight.firstPrice    ?: flight.basePrice
            else       -> flight.basePrice
        }
    )
    val departure = formatTime(flight.departureTime)
    val arrival   = formatTime(flight.arrivalTime)
    val origin    = flight.route?.originAirport
    val dest      = flight.route?.destinationAirport
    val duration  = formatDuration(flight.departureTime, flight.arrivalTime)

    Card(
        onClick   = onClick,
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Top accent stripe
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Brush.horizontalGradient(listOf(Brand700, Brand400)))
            )

            Column(Modifier.padding(18.dp)) {
                // ── Header: logo + flight number + status ──
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Brand50,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Flight, null,
                                tint = Brand600, modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            flight.flightNumber,
                            fontWeight = FontWeight.Black, fontSize = 15.sp, color = Slate900
                        )
                        Text(
                            flight.aircraft?.model ?: "",
                            fontSize = 11.sp, color = Slate400
                        )
                    }
                    StatusBadge(flight.status)
                }

                Spacer(Modifier.height(18.dp))

                // ── Route row ──
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {

                    // Origin
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            departure,
                            fontWeight = FontWeight.Black, fontSize = 26.sp,
                            color = Slate900, letterSpacing = (-0.5).sp
                        )
                        Text(
                            origin?.iataCode ?: "---",
                            fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Brand700
                        )
                        Text(
                            origin?.city ?: "",
                            fontSize = 11.sp, color = Slate400,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Centre: line + duration
                    Column(
                        Modifier
                            .weight(1.2f)
                            .padding(horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(duration, fontSize = 10.sp, color = Slate400, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            HorizontalDivider(Modifier.weight(1f), thickness = 1.dp, color = Slate200)
                            Icon(Icons.Default.Flight, null, tint = Brand500, modifier = Modifier.size(15.dp))
                            HorizontalDivider(Modifier.weight(1f), thickness = 1.dp, color = Slate200)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Non-stop", fontSize = 10.sp, color = Slate400)
                    }

                    // Destination
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            arrival,
                            fontWeight = FontWeight.Black, fontSize = 26.sp,
                            color = Slate900, letterSpacing = (-0.5).sp
                        )
                        Text(
                            dest?.iataCode ?: "---",
                            fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Brand700
                        )
                        Text(
                            dest?.city ?: "",
                            fontSize = 11.sp, color = Slate400,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = Slate100)
                Spacer(Modifier.height(12.dp))

                // ── Price + Select ──
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("from", fontSize = 11.sp, color = Slate400)
                        Text(
                            priceDisplay,
                            fontWeight = FontWeight.Black, fontSize = 22.sp, color = Brand700
                        )
                        Text(
                            cabinClass.replaceFirstChar { it.uppercase() },
                            fontSize = 11.sp, color = Slate500
                        )
                    }
                    Button(
                        onClick = onClick,
                        shape  = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Brand600),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
                    ) {
                        Text("Select", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

// ── Formatting helpers ──────────────────────────────────────────────────────

fun formatTime(iso: String): String = try {
    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(sdf.parse(iso) ?: return "--:--")
} catch (_: Exception) { iso.take(5) }

fun formatDate(iso: String): String = try {
    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
    SimpleDateFormat("EEE, MMM d yyyy", Locale.getDefault()).format(sdf.parse(iso) ?: return iso)
} catch (_: Exception) { iso }

fun formatDuration(departure: String, arrival: String): String = try {
    val sdf  = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
    val dep  = sdf.parse(departure) ?: return ""
    val arr  = sdf.parse(arrival)   ?: return ""
    val diff = ((arr.time - dep.time) / 60_000).toInt()
    val h = diff / 60; val m = diff % 60
    if (h > 0) "${h}h ${m}m" else "${m}m"
} catch (_: Exception) { "" }

fun formatCurrency(amount: Double): String =
    NumberFormat.getCurrencyInstance(Locale.US).format(amount)
