package com.skyway.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skyway.app.data.api.ApiService
import com.skyway.app.data.model.PassengerProfile
import com.skyway.app.data.model.User
import com.skyway.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val profile: PassengerProfile? = null,
    val saveSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepo: AuthRepository,
    private val api: ApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init { loadProfile() }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = ProfileUiState(isLoading = true)
            val user = authRepo.currentUser.first()
            try {
                val resp = api.getMyProfile()
                _uiState.value = ProfileUiState(user = user, profile = resp.body()?.data)
            } catch (e: Exception) {
                _uiState.value = ProfileUiState(user = user, error = e.message)
            }
        }
    }

    fun updateProfile(updates: Map<String, String?>) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val resp = api.updateMyProfile(updates)
                _uiState.value = _uiState.value.copy(
                    isLoading   = false,
                    profile     = resp.body()?.data ?: _uiState.value.profile,
                    saveSuccess = true
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun logout() { viewModelScope.launch { authRepo.logout() } }
    fun clearFlags() { _uiState.value = _uiState.value.copy(saveSuccess = false, error = null) }
}
