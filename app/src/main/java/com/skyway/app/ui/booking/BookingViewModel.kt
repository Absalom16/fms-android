package com.skyway.app.ui.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skyway.app.data.model.Booking
import com.skyway.app.data.repository.BookingRepository
import com.skyway.app.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BookingUiState(
    val isLoading: Boolean = false,
    val booking: Booking? = null,
    val error: String? = null,
    val confirmSuccess: Boolean = false
)

@HiltViewModel
class BookingViewModel @Inject constructor(private val repo: BookingRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingUiState())
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    fun createBooking(flightId: Int, seatId: Int, cabinClass: String, passengers: Int) {
        viewModelScope.launch {
            _uiState.value = BookingUiState(isLoading = true)
            _uiState.value = when (val r = repo.createBooking(flightId, seatId, cabinClass, passengers)) {
                is Result.Success -> BookingUiState(booking = r.data)
                is Result.Error   -> BookingUiState(error = r.message)
                else              -> BookingUiState()
            }
        }
    }

    fun processPayment(bookingId: Int, method: String, phone: String?, amount: Double) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val r = repo.createPayment(bookingId, method, amount, phone)) {
                is Result.Success -> {
                    when (val cr = repo.confirmBooking(bookingId)) {
                        is Result.Success -> _uiState.value = _uiState.value.copy(isLoading = false, confirmSuccess = true)
                        is Result.Error   -> _uiState.value = _uiState.value.copy(isLoading = false, error = cr.message)
                        else -> {}
                    }
                }
                is Result.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = r.message)
                else -> {}
            }
        }
    }

    fun clearError() { _uiState.value = _uiState.value.copy(error = null) }
}
