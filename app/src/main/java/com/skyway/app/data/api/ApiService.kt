package com.skyway.app.data.api

import com.skyway.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ── Auth ──────────────────────────────────────────────────────────────

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthResponse>>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<AuthResponse>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>

    @POST("auth/refresh")
    suspend fun refresh(): Response<ApiResponse<Map<String, String>>>

    @GET("auth/me")
    suspend fun me(): Response<ApiResponse<User>>

    // ── Flights ───────────────────────────────────────────────────────────

    @GET("flights/search")
    suspend fun searchFlights(@QueryMap params: Map<String, String>): Response<ApiResponse<List<Flight>>>

    @GET("flights/{id}")
    suspend fun getFlight(@Path("id") id: Int): Response<ApiResponse<Flight>>

    @GET("flights/{id}/seats")
    suspend fun getFlightSeats(@Path("id") id: Int): Response<ApiResponse<List<Seat>>>

    @GET("airports")
    suspend fun getAirports(): Response<ApiResponse<List<Airport>>>

    // ── Bookings ──────────────────────────────────────────────────────────

    @POST("bookings")
    suspend fun createBooking(@Body request: CreateBookingRequest): Response<ApiResponse<Booking>>

    @GET("bookings/my")
    suspend fun myBookings(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): Response<PaginatedData<Booking>>

    @GET("bookings/{id}")
    suspend fun getBooking(@Path("id") id: Int): Response<ApiResponse<Booking>>

    @POST("bookings/{id}/confirm")
    suspend fun confirmBooking(@Path("id") id: Int): Response<ApiResponse<Booking>>

    @PATCH("bookings/{id}/cancel")
    suspend fun cancelBooking(@Path("id") id: Int): Response<ApiResponse<Booking>>

    @PATCH("bookings/{id}/check-in")
    suspend fun checkIn(@Path("id") id: Int): Response<ApiResponse<Ticket>>

    // ── Payments ──────────────────────────────────────────────────────────

    @POST("payments")
    suspend fun createPayment(@Body request: CreatePaymentRequest): Response<ApiResponse<Payment>>

    // ── Passenger ─────────────────────────────────────────────────────────

    @GET("passengers/me")
    suspend fun getMyProfile(): Response<ApiResponse<PassengerProfile>>

    @PUT("passengers/me")
    suspend fun updateMyProfile(@Body profile: Map<String, String?>): Response<ApiResponse<PassengerProfile>>

    // ── Notifications ─────────────────────────────────────────────────────

    @GET("notifications")
    suspend fun getNotifications(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): Response<PaginatedData<Notification>>

    @PATCH("notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: Int): Response<ApiResponse<Notification>>

    @POST("notifications/read-all")
    suspend fun markAllNotificationsRead(): Response<ApiResponse<Unit>>
}
