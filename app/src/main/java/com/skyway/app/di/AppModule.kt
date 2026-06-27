package com.skyway.app.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.skyway.app.data.api.ApiService
import com.skyway.app.data.api.buildOkHttp
import com.skyway.app.data.api.buildRetrofit
import com.skyway.app.data.local.AuthDataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideGson(): Gson = GsonBuilder().setLenient().create()

    @Provides @Singleton
    fun provideApiService(dataStore: AuthDataStore): ApiService =
        buildRetrofit(buildOkHttp(dataStore)).create(ApiService::class.java)
}
