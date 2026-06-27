package com.skyway.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skyway.app.data.repository.AuthRepository
import com.skyway.app.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(private val repo: AuthRepository) : ViewModel() {

    val isLoggedIn = repo.isLoggedIn
    val currentUser = repo.currentUser

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            _uiState.value = when (val r = repo.login(email.trim(), password)) {
                is Result.Success -> AuthUiState(success = true)
                is Result.Error   -> AuthUiState(error = r.message)
                else              -> AuthUiState()
            }
        }
    }

    fun register(email: String, password: String, firstName: String, lastName: String, phone: String?, role: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            _uiState.value = when (val r = repo.register(email.trim(), password, firstName, lastName, phone, role)) {
                is Result.Success -> AuthUiState(success = true)
                is Result.Error   -> AuthUiState(error = r.message)
                else              -> AuthUiState()
            }
        }
    }

    fun logout() { viewModelScope.launch { repo.logout() } }
    fun clearError() { _uiState.value = _uiState.value.copy(error = null) }
}
