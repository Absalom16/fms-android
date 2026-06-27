package com.skyway.app.ui.flights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.skyway.app.ui.components.ErrorMessage
import com.skyway.app.ui.components.FlightCard
import com.skyway.app.ui.components.LoadingScreen
import com.skyway.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightResultsScreen(
    searchParams: Map<String, String>,
    onFlightSelected: (Int) -> Unit,
    onBack: () -> Unit,
    viewModel: FlightViewModel = hiltViewModel()
) {
    val state      by viewModel.searchState.collectAsState()
    val cabinClass  = searchParams["cabin_class"] ?: "economy"
    val from        = searchParams["origin"]      ?: ""
    val to          = searchParams["destination"] ?: ""

    LaunchedEffect(searchParams) { viewModel.searchFlights(searchParams) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("$from  →  $to", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(searchParams["date"] ?: "", fontSize = 12.sp, color = Slate400)
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                actions = {
                    IconButton(onClick = {}) { Icon(Icons.Default.FilterList, null, tint = Brand600) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().background(Color(0xFFF8FAFC)).padding(padding)) {
            when {
                state.isLoading -> LoadingScreen()
                state.error != null -> ErrorMessage(
                    message = state.error!!,
                    onRetry = { viewModel.searchFlights(searchParams) }
                )
                state.flights.isEmpty() -> EmptyResults()
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${state.flights.size} flights found",
                                fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Slate700
                            )
                            SortChip()
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                    items(state.flights, key = { it.id }) { flight ->
                        FlightCard(
                            flight     = flight,
                            cabinClass = cabinClass,
                            onClick    = { onFlightSelected(flight.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SortChip() {
    var expanded by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf("Price: Low") }
    Box {
        Surface(onClick = { expanded = true }, shape = RoundedCornerShape(20.dp), color = Brand50) {
            Text(selected, fontSize = 12.sp, color = Brand700, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            listOf("Price: Low", "Price: High", "Duration", "Departure").forEach { opt ->
                DropdownMenuItem(text = { Text(opt, fontSize = 13.sp) }, onClick = { selected = opt; expanded = false })
            }
        }
    }
}

@Composable
private fun EmptyResults() {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("✈", fontSize = 56.sp)
        Spacer(Modifier.height(16.dp))
        Text("No flights found", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Slate700)
        Text("Try different dates or airports", fontSize = 14.sp, color = Slate400)
    }
}
