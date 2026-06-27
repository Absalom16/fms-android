package com.skyway.app.ui.flights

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skyway.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightSearchScreen(
    onSearch: (Map<String, String>) -> Unit,
    onBack: () -> Unit
) {
    var origin      by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var date        by remember { mutableStateOf("") }
    var passengers  by remember { mutableStateOf("1") }
    var cabinClass  by remember { mutableStateOf("economy") }
    var showCabinMenu by remember { mutableStateOf(false) }

    val cabinOptions = listOf("economy" to "Economy", "business" to "Business", "first" to "First Class")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search Flights", fontWeight = FontWeight.Bold) },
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
            // Hero banner
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.horizontalGradient(listOf(Brand700, Brand500)))
                    .padding(24.dp)
            ) {
                Column {
                    Text("Find Your Flight", fontWeight = FontWeight.Black, fontSize = 22.sp, color = Color.White)
                    Text("Explore destinations across Africa and beyond", fontSize = 13.sp, color = Color.White.copy(0.75f))
                }
            }

            // Form card
            Surface(shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 2.dp) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Flight Details", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Slate700)

                    // Origin / destination
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = origin, onValueChange = { origin = it },
                            label = { Text("From", fontSize = 12.sp) },
                            placeholder = { Text("NBO", color = Slate400) },
                            leadingIcon = { Icon(Icons.Default.FlightTakeoff, null, tint = Brand500, modifier = Modifier.size(18.dp)) },
                            singleLine = true, shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brand500, unfocusedBorderColor = Slate200),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = destination, onValueChange = { destination = it },
                            label = { Text("To", fontSize = 12.sp) },
                            placeholder = { Text("DAR", color = Slate400) },
                            leadingIcon = { Icon(Icons.Default.FlightLand, null, tint = Brand500, modifier = Modifier.size(18.dp)) },
                            singleLine = true, shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brand500, unfocusedBorderColor = Slate200),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Date
                    OutlinedTextField(
                        value = date, onValueChange = { date = it },
                        label = { Text("Departure Date", fontSize = 12.sp) },
                        placeholder = { Text("YYYY-MM-DD", color = Slate400) },
                        leadingIcon = { Icon(Icons.Default.CalendarToday, null, tint = Brand500, modifier = Modifier.size(18.dp)) },
                        singleLine = true, shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brand500, unfocusedBorderColor = Slate200),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Passengers + Cabin row
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = passengers, onValueChange = { passengers = it },
                            label = { Text("Passengers", fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.Person, null, tint = Brand500, modifier = Modifier.size(18.dp)) },
                            singleLine = true, shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brand500, unfocusedBorderColor = Slate200),
                            modifier = Modifier.weight(1f)
                        )
                        Box(Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = cabinOptions.find { it.first == cabinClass }?.second ?: "Economy",
                                onValueChange = {},
                                label = { Text("Class", fontSize = 12.sp) },
                                leadingIcon = { Icon(Icons.Default.AirlineSeatReclineNormal, null, tint = Brand500, modifier = Modifier.size(18.dp)) },
                                trailingIcon = { Icon(Icons.Default.ArrowDropDown, null, tint = Slate400) },
                                readOnly = true, singleLine = true, shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brand500, unfocusedBorderColor = Slate200),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Box(Modifier.matchParentSize().background(Color.Transparent).then(
                                Modifier.clickable { showCabinMenu = true }
                            ))
                            DropdownMenu(expanded = showCabinMenu, onDismissRequest = { showCabinMenu = false }) {
                                cabinOptions.forEach { (value, label) ->
                                    DropdownMenuItem(text = { Text(label) }, onClick = { cabinClass = value; showCabinMenu = false })
                                }
                            }
                        }
                    }
                }
            }

            // Popular routes
            Text("Popular Routes", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Slate900)
            listOf(
                Triple("NBO", "DAR", "Nairobi → Dar es Salaam"),
                Triple("NBO", "ADD", "Nairobi → Addis Ababa"),
                Triple("ACC", "LOS", "Accra → Lagos"),
                Triple("JNB", "CPT", "Johannesburg → Cape Town")
            ).forEach { (from, to, label) ->
                Surface(
                    onClick = { origin = from; destination = to },
                    shape = RoundedCornerShape(14.dp), color = Color.White, shadowElevation = 1.dp
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Flight, null, tint = Brand500, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(label, fontSize = 14.sp, color = Slate700, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ChevronRight, null, tint = Slate300)
                    }
                }
            }

            // Search button
            Button(
                onClick = {
                    val params = buildMap<String, String> {
                        if (origin.isNotBlank())      put("origin", origin.uppercase())
                        if (destination.isNotBlank()) put("destination", destination.uppercase())
                        if (date.isNotBlank())        put("date", date)
                        put("passengers", passengers.ifBlank { "1" })
                        put("cabin_class", cabinClass)
                    }
                    onSearch(params)
                },
                enabled = origin.isNotBlank() && destination.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Brand600)
            ) {
                Icon(Icons.Default.Search, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Search Flights", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
