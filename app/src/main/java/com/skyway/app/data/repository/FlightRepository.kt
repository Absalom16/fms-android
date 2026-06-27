package com.skyway.app.data.repository

import com.skyway.app.data.api.ApiService
import com.skyway.app.data.model.Flight
import com.skyway.app.data.model.Seat
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FlightRepository @Inject constructor(private val api: ApiService) {

    suspend fun searchFlights(params: Map<String, String>): Result<List<Flight>> = try {
        val response = api.searchFlights(params.filterValues { it.isNotBlank() })
        if (response.isSuccessful) Result.Success(response.body()?.data ?: emptyList())
        else Result.Error("Search failed")
    } catch (e: Exception) { Result.Error(e.message ?: "Network error") }

    suspend fun getFlight(id: Int): Result<Flight> = try {
        val response = api.getFlight(id)
        if (response.isSuccessful) Result.Success(response.body()?.data ?: return Result.Error("Not found"))
        else Result.Error("Failed to load flight")
    } catch (e: Exception) { Result.Error(e.message ?: "Network error") }

    suspend fun getSeats(flightId: Int): Result<List<Seat>> = try {
        val response = api.getFlightSeats(flightId)
        if (response.isSuccessful) Result.Success(response.body()?.data ?: emptyList())
        else Result.Error("Failed to load seats")
    } catch (e: Exception) { Result.Error(e.message ?: "Network error") }
}
