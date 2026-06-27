package com.skyway.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skyway.app.data.model.Booking
import com.skyway.app.data.model.User
import com.skyway.app.data.repository.AuthRepository
import com.skyway.app.data.repository.BookingRepository
import com.skyway.app.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val recentBookings: List<Booking> = emptyList(),
    val totalBookings: Int = 0,
    val confirmedBookings: Int = 0,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepo: AuthRepository,
    private val bookingRepo: BookingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.value = HomeUiState(isLoading = true)
            val user = authRepo.currentUser.first()
            when (val r = bookingRepo.myBookings(page = 1, perPage = 20)) {
                is Result.Success -> {
                    val bookings = r.data
                    _uiState.value = HomeUiState(
                        user              = user,
                        recentBookings    = bookings.take(5),
                        totalBookings     = bookings.size,
                        confirmedBookings = bookings.count { it.status == "confirmed" }
                    )
                }
                is Result.Error -> _uiState.value = HomeUiState(user = user, error = r.message)
                else            -> _uiState.value = HomeUiState(user = user)
            }
        }
    }
}
