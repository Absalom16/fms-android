package com.skyway.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.skyway.app.data.model.User
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth")

@Singleton
class AuthDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    private val accessTokenKey  = stringPreferencesKey("access_token")
    private val refreshTokenKey = stringPreferencesKey("refresh_token")
    private val userKey         = stringPreferencesKey("user")

    val accessToken: Flow<String?> = context.dataStore.data.map { it[accessTokenKey] }
    val refreshToken: Flow<String?> = context.dataStore.data.map { it[refreshTokenKey] }
    val user: Flow<User?> = context.dataStore.data.map { prefs ->
        prefs[userKey]?.let { gson.fromJson(it, User::class.java) }
    }

    val isLoggedIn: Flow<Boolean> = accessToken.map { it != null }

    suspend fun saveAuth(accessToken: String, refreshToken: String, user: User) {
        context.dataStore.edit { prefs ->
            prefs[accessTokenKey]  = accessToken
            prefs[refreshTokenKey] = refreshToken
            prefs[userKey]         = gson.toJson(user)
        }
    }

    suspend fun updateTokens(accessToken: String, refreshToken: String) {
        context.dataStore.edit { prefs ->
            prefs[accessTokenKey]  = accessToken
            prefs[refreshTokenKey] = refreshToken
        }
    }

    suspend fun clearAuth() {
        context.dataStore.edit { it.clear() }
    }
}
