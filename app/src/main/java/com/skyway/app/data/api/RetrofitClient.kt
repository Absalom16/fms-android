package com.skyway.app.data.api

import com.skyway.app.BuildConfig
import com.skyway.app.data.local.AuthDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

fun buildAuthInterceptor(dataStore: AuthDataStore) = Interceptor { chain ->
    val token = runBlocking { dataStore.accessToken.first() }
    val request = chain.request().newBuilder()
        .apply { if (token != null) addHeader("Authorization", "Bearer $token") }
        .build()
    chain.proceed(request)
}

fun buildOkHttp(dataStore: AuthDataStore): OkHttpClient {
    val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
                else HttpLoggingInterceptor.Level.NONE
    }
    return OkHttpClient.Builder()
        .addInterceptor(buildAuthInterceptor(dataStore))
        .addInterceptor(logging)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
}

fun buildRetrofit(okHttpClient: OkHttpClient): Retrofit =
    Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
