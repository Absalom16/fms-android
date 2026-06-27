package com.skyway.app.ui.flights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skyway.app.data.model.Flight
import com.skyway.app.data.model.Seat
import com.skyway.app.data.repository.FlightRepository
import com.skyway.app.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FlightSearchState(
    val isLoading: Boolean = false,
    val flights: List<Flight> = emptyList(),
    val error: String? = null
)

data class SeatState(
    val isLoading: Boolean = false,
    val seats: List<Seat> = emptyList(),
    val error: String? = null
)

data class FlightDetailState(
    val isLoading: Boolean = false,
    val flight: Flight? = null,
    val error: String? = null
)

@HiltViewModel
class FlightViewModel @Inject constructor(private val repo: FlightRepository) : ViewModel() {

    private val _searchState = MutableStateFlow(FlightSearchState())
    val searchState: StateFlow<FlightSearchState> = _searchState.asStateFlow()

    private val _seatState = MutableStateFlow(SeatState())
    val seatState: StateFlow<SeatState> = _seatState.asStateFlow()

    private val _detailState = MutableStateFlow(FlightDetailState())
    val detailState: StateFlow<FlightDetailState> = _detailState.asStateFlow()

    fun searchFlights(params: Map<String, String>) {
        viewModelScope.launch {
            _searchState.value = FlightSearchState(isLoading = true)
            _searchState.value = when (val r = repo.searchFlights(params)) {
                is Result.Success -> FlightSearchState(flights = r.data)
                is Result.Error   -> FlightSearchState(error = r.message)
                else              -> FlightSearchState()
            }
        }
    }

    fun loadFlight(id: Int) {
        viewModelScope.launch {
            _detailState.value = FlightDetailState(isLoading = true)
            _detailState.value = when (val r = repo.getFlight(id)) {
                is Result.Success -> FlightDetailState(flight = r.data)
                is Result.Error   -> FlightDetailState(error = r.message)
                else              -> FlightDetailState()
            }
        }
    }

    fun loadSeats(flightId: Int) {
        viewModelScope.launch {
            _seatState.value = SeatState(isLoading = true)
            _seatState.value = when (val r = repo.getSeats(flightId)) {
                is Result.Success -> SeatState(seats = r.data)
                is Result.Error   -> SeatState(error = r.message)
                else              -> SeatState()
            }
        }
    }
}
