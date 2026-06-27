package com.skyway.app.data.model

import com.google.gson.annotations.SerializedName

// ─── Generic API response wrapper ──────────────────────────────────────────

data class ApiResponse<T>(
    val success: Boolean,
    val data: T?,
    val message: String? = null
)

data class PaginatedData<T>(
    val data: List<T> = emptyList(),
    val pagination: Pagination? = null
)

data class Pagination(
    val page: Int,
    @SerializedName("per_page") val perPage: Int,
    val total: Int,
    val pages: Int
)

// ─── Auth ───────────────────────────────────────────────────────────────────

data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(
    val email: String,
    val password: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    val phone: String? = null,
    val role: String = "passenger"
)

data class AuthResponse(
    val user: User,
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String
)

// ─── User ───────────────────────────────────────────────────────────────────

data class User(
    val id: Int,
    val email: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("full_name") val fullName: String,
    val phone: String? = null,
    val role: String,
    @SerializedName("is_active") val isActive: Boolean = true,
    @SerializedName("created_at") val createdAt: String
)

// ─── Passenger Profile ──────────────────────────────────────────────────────

data class PassengerProfile(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("first_name") val firstName: String? = null,
    @SerializedName("last_name") val lastName: String? = null,
    @SerializedName("passport_number") val passportNumber: String? = null,
    val nationality: String? = null,
    @SerializedName("date_of_birth") val dateOfBirth: String? = null,
    val gender: String? = null,
    @SerializedName("passport_expiry") val passportExpiry: String? = null,
    @SerializedName("frequent_flyer_number") val frequentFlyerNumber: String? = null,
    @SerializedName("loyalty_points") val loyaltyPoints: Int = 0,
    @SerializedName("loyalty_tier") val loyaltyTier: String? = null,
    val address: String? = null,
    @SerializedName("emergency_contact_name") val emergencyContactName: String? = null,
    @SerializedName("emergency_contact_phone") val emergencyContactPhone: String? = null
)

// ─── Airport ────────────────────────────────────────────────────────────────

data class Airport(
    val id: Int,
    @SerializedName("iata_code") val iataCode: String,
    val name: String,
    val city: String,
    val country: String,
    val timezone: String
)

// ─── Aircraft ───────────────────────────────────────────────────────────────

data class Aircraft(
    val id: Int,
    val registration: String,
    val model: String,
    val manufacturer: String? = null,
    @SerializedName("total_seats") val totalSeats: Int
)

// ─── Route ──────────────────────────────────────────────────────────────────

data class Route(
    val id: Int,
    @SerializedName("origin_airport") val originAirport: Airport,
    @SerializedName("destination_airport") val destinationAirport: Airport,
    @SerializedName("distance_km") val distanceKm: Double? = null,
    @SerializedName("estimated_duration_minutes") val estimatedDurationMinutes: Int? = null
)

// ─── Flight ─────────────────────────────────────────────────────────────────

data class Flight(
    val id: Int,
    @SerializedName("flight_number") val flightNumber: String,
    @SerializedName("departure_time") val departureTime: String,
    @SerializedName("arrival_time") val arrivalTime: String,
    val status: String,
    @SerializedName("base_price") val basePrice: Double,
    @SerializedName("business_price") val businessPrice: Double? = null,
    @SerializedName("first_price") val firstPrice: Double? = null,
    @SerializedName("available_seats") val availableSeats: Int? = null,
    @SerializedName("total_seats") val totalSeats: Int? = null,
    val gate: String? = null,
    val terminal: String? = null,
    val route: Route? = null,
    val aircraft: Aircraft? = null
)

// ─── Seat ───────────────────────────────────────────────────────────────────

data class Seat(
    val id: Int,
    @SerializedName("seat_number") val seatNumber: String,
    @SerializedName("seat_class") val seatClass: String,
    @SerializedName("seat_type") val seatType: String? = null,
    @SerializedName("is_available") val isAvailable: Boolean = true,
    @SerializedName("is_window") val isWindow: Boolean = false,
    @SerializedName("is_aisle") val isAisle: Boolean = false,
    @SerializedName("is_extra_legroom") val isExtraLegroom: Boolean = false
)

// ─── Booking ────────────────────────────────────────────────────────────────

data class Booking(
    val id: Int,
    @SerializedName("pnr_code") val pnrCode: String,
    @SerializedName("cabin_class") val cabinClass: String?,
    @SerializedName("total_price") val totalPrice: Double,
    val status: String,
    @SerializedName("special_requests") val specialRequests: String? = null,
    @SerializedName("booked_at") val bookedAt: String? = null,
    val flight: Flight? = null,
    val seat: Seat? = null,
    val ticket: Ticket? = null,
    val passenger: PassengerProfile? = null,
    val passengers: Int = 1
)

data class CreateBookingRequest(
    @SerializedName("flight_id") val flightId: Int,
    @SerializedName("seat_id") val seatId: Int,
    @SerializedName("cabin_class") val cabinClass: String,
    val passengers: Int = 1
)

// ─── Ticket ─────────────────────────────────────────────────────────────────

data class Ticket(
    val id: Int,
    @SerializedName("ticket_number") val ticketNumber: String,
    val status: String,
    @SerializedName("issued_at") val issuedAt: String? = null
)

// ─── Payment ────────────────────────────────────────────────────────────────

data class CreatePaymentRequest(
    @SerializedName("booking_id") val bookingId: Int,
    @SerializedName("payment_method") val paymentMethod: String,
    val amount: Double,
    @SerializedName("phone_number") val phoneNumber: String? = null
)

data class Payment(
    val id: Int,
    val amount: Double,
    val currency: String = "USD",
    @SerializedName("payment_method") val paymentMethod: String,
    val status: String,
    @SerializedName("transaction_id") val transactionId: String? = null,
    @SerializedName("created_at") val createdAt: String
)

// ─── Notification ───────────────────────────────────────────────────────────

data class Notification(
    val id: Int,
    val type: String,
    val title: String,
    val message: String,
    @SerializedName("is_read") val isRead: Boolean,
    @SerializedName("created_at") val createdAt: String
)

// ─── Flight Search ──────────────────────────────────────────────────────────

data class FlightSearchQuery(
    val origin: String,
    val destination: String,
    @SerializedName("departure_date") val departureDate: String,
    @SerializedName("cabin_class") val cabinClass: String = "economy",
    val passengers: Int = 1
)
