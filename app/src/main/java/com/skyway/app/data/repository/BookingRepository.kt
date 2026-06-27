package com.skyway.app.data.repository

import com.skyway.app.data.api.ApiService
import com.skyway.app.data.model.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookingRepository @Inject constructor(private val api: ApiService) {

    suspend fun createBooking(flightId: Int, seatId: Int, cabinClass: String, passengers: Int = 1): Result<Booking> = try {
        val response = api.createBooking(CreateBookingRequest(flightId, seatId, cabinClass, passengers))
        if (response.isSuccessful) Result.Success(response.body()?.data!!)
        else Result.Error("Failed to create booking")
    } catch (e: Exception) { Result.Error(e.message ?: "Network error") }

    suspend fun confirmBooking(id: Int): Result<Booking> = try {
        val response = api.confirmBooking(id)
        if (response.isSuccessful) Result.Success(response.body()?.data!!)
        else Result.Error("Confirmation failed")
    } catch (e: Exception) { Result.Error(e.message ?: "Network error") }

    suspend fun createPayment(bookingId: Int, method: String, amount: Double, phone: String? = null): Result<Payment> = try {
        val response = api.createPayment(CreatePaymentRequest(bookingId, method, amount, phone))
        if (response.isSuccessful) Result.Success(response.body()?.data!!)
        else Result.Error("Payment failed")
    } catch (e: Exception) { Result.Error(e.message ?: "Network error") }

    suspend fun myBookings(page: Int = 1, perPage: Int = 50, status: String? = null): Result<List<Booking>> = try {
        val response = api.myBookings(page, perPage)
        if (response.isSuccessful) {
            val all = response.body()?.data ?: emptyList()
            Result.Success(if (status != null) all.filter { it.status == status } else all)
        } else Result.Error("Failed to load bookings")
    } catch (e: Exception) { Result.Error(e.message ?: "Network error") }

    suspend fun getBooking(id: Int): Result<Booking> = try {
        val response = api.getBooking(id)
        if (response.isSuccessful) Result.Success(response.body()?.data!!)
        else Result.Error("Booking not found")
    } catch (e: Exception) { Result.Error(e.message ?: "Network error") }

    suspend fun cancelBooking(id: Int): Result<Booking> = try {
        val response = api.cancelBooking(id)
        if (response.isSuccessful) Result.Success(response.body()?.data!!)
        else Result.Error("Cancellation failed")
    } catch (e: Exception) { Result.Error(e.message ?: "Network error") }

    suspend fun checkIn(id: Int): Result<Ticket> = try {
        val response = api.checkIn(id)
        if (response.isSuccessful) Result.Success(response.body()?.data!!)
        else Result.Error("Check-in failed")
    } catch (e: Exception) { Result.Error(e.message ?: "Network error") }
}
