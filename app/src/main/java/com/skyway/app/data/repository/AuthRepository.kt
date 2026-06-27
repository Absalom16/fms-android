package com.skyway.app.data.repository

import com.skyway.app.data.api.ApiService
import com.skyway.app.data.local.AuthDataStore
import com.skyway.app.data.model.LoginRequest
import com.skyway.app.data.model.RegisterRequest
import com.skyway.app.data.model.User
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

@Singleton
class AuthRepository @Inject constructor(
    private val api: ApiService,
    private val dataStore: AuthDataStore
) {
    val isLoggedIn: Flow<Boolean> = dataStore.isLoggedIn
    val currentUser: Flow<User?> = dataStore.user

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val response = api.login(LoginRequest(email, password))
            if (response.isSuccessful) {
                val auth = response.body()?.data
                    ?: return Result.Error("Empty response")
                dataStore.saveAuth(auth.accessToken, auth.refreshToken, auth.user)
                Result.Success(auth.user)
            } else {
                Result.Error("Invalid email or password")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Network error")
        }
    }

    suspend fun register(
        email: String, password: String,
        firstName: String, lastName: String,
        phone: String? = null, role: String = "passenger"
    ): Result<User> {
        return try {
            val response = api.register(
                RegisterRequest(email, password, firstName, lastName, phone, role)
            )
            if (response.isSuccessful) {
                val auth = response.body()?.data
                    ?: return Result.Error("Empty response")
                dataStore.saveAuth(auth.accessToken, auth.refreshToken, auth.user)
                Result.Success(auth.user)
            } else {
                Result.Error("Registration failed")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Network error")
        }
    }

    suspend fun logout() {
        try { api.logout() } catch (_: Exception) {}
        dataStore.clearAuth()
    }
}
