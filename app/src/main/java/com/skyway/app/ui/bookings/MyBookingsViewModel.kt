package com.skyway.app.ui.bookings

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

data class MyBookingsUiState(
    val isLoading: Boolean = false,
    val bookings: List<Booking> = emptyList(),
    val selectedBooking: Booking? = null,
    val error: String? = null,
    val cancelSuccess: Boolean = false,
    val checkInSuccess: Boolean = false
)

@HiltViewModel
class MyBookingsViewModel @Inject constructor(private val repo: BookingRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(MyBookingsUiState())
    val uiState: StateFlow<MyBookingsUiState> = _uiState.asStateFlow()

    init { loadBookings() }

    fun loadBookings(status: String? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            _uiState.value = when (val r = repo.myBookings(status = status)) {
                is Result.Success -> _uiState.value.copy(isLoading = false, bookings = r.data)
                is Result.Error   -> _uiState.value.copy(isLoading = false, error = r.message)
                else              -> _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun loadBookingDetail(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            when (val r = repo.getBooking(id)) {
                is Result.Success -> _uiState.value = _uiState.value.copy(isLoading = false, selectedBooking = r.data)
                is Result.Error   -> _uiState.value = _uiState.value.copy(isLoading = false, error = r.message)
                else -> {}
            }
        }
    }

    fun cancelBooking(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            when (val r = repo.cancelBooking(id)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, cancelSuccess = true)
                    loadBookings()
                }
                is Result.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = r.message)
                else -> {}
            }
        }
    }

    fun checkIn(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            when (val r = repo.checkIn(id)) {
                is Result.Success -> _uiState.value = _uiState.value.copy(isLoading = false, checkInSuccess = true)
                is Result.Error   -> _uiState.value = _uiState.value.copy(isLoading = false, error = r.message)
                else -> {}
            }
        }
    }

    fun clearFlags() { _uiState.value = _uiState.value.copy(cancelSuccess = false, checkInSuccess = false, error = null) }
}
