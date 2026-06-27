package com.skyway.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.skyway.app.ui.auth.AuthViewModel
import com.skyway.app.ui.auth.LoginScreen
import com.skyway.app.ui.auth.RegisterScreen
import com.skyway.app.ui.booking.BookingConfirmationScreen
import com.skyway.app.ui.booking.PaymentScreen
import com.skyway.app.ui.booking.SeatSelectionScreen
import com.skyway.app.ui.bookings.BookingDetailScreen
import com.skyway.app.ui.bookings.MyBookingsScreen
import com.skyway.app.ui.flights.FlightResultsScreen
import com.skyway.app.ui.flights.FlightSearchScreen
import com.skyway.app.ui.home.HomeScreen
import com.skyway.app.ui.profile.ProfileScreen

sealed class Screen(val route: String) {
    object Login            : Screen("login")
    object Register         : Screen("register")
    object Home             : Screen("home")
    object FlightSearch     : Screen("flights/search")
    // query params: o, d, dt, cls, pax
    object FlightResults    : Screen("flights/results?o={o}&d={d}&dt={dt}&cls={cls}&pax={pax}") {
        fun route(o: String, d: String, dt: String, cls: String, pax: String) =
            "flights/results?o=$o&d=$d&dt=$dt&cls=$cls&pax=$pax"
    }
    object SeatSelection    : Screen("flights/{flightId}/seats?cls={cls}&pax={pax}") {
        fun route(flightId: Int, cls: String, pax: Int) =
            "flights/$flightId/seats?cls=$cls&pax=$pax"
    }
    object Payment          : Screen("payment/{bookingId}") {
        fun route(bookingId: Int) = "payment/$bookingId"
    }
    object BookingConfirm   : Screen("booking/{bookingId}/confirm") {
        fun route(id: Int) = "booking/$id/confirm"
    }
    object MyBookings       : Screen("bookings")
    object BookingDetail    : Screen("bookings/{bookingId}") {
        fun route(id: Int) = "bookings/$id"
    }
    object Profile          : Screen("profile")
}

@Composable
fun SkyWayNavHost(navController: NavHostController = rememberNavController()) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState(initial = false)

    NavHost(
        navController    = navController,
        startDestination = if (isLoggedIn) Screen.Home.route else Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess      = { navController.navigate(Screen.Home.route) { popUpTo(0) { inclusive = true } } },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess  = { navController.navigate(Screen.Home.route) { popUpTo(0) { inclusive = true } } },
                onNavigateToLogin  = { navController.popBackStack() }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onSearchFlights = { navController.navigate(Screen.FlightSearch.route) },
                onMyBookings    = { navController.navigate(Screen.MyBookings.route) },
                onProfile       = { navController.navigate(Screen.Profile.route) },
                onBookingDetail = { id -> navController.navigate(Screen.BookingDetail.route(id)) }
            )
        }

        composable(Screen.FlightSearch.route) {
            FlightSearchScreen(
                onSearch = { params ->
                    navController.navigate(
                        Screen.FlightResults.route(
                            o   = params["origin"]      ?: "",
                            d   = params["destination"] ?: "",
                            dt  = params["date"]        ?: "",
                            cls = params["cabin_class"] ?: "economy",
                            pax = params["passengers"]  ?: "1"
                        )
                    )
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.FlightResults.route,
            arguments = listOf(
                navArgument("o")   { type = NavType.StringType; defaultValue = "" },
                navArgument("d")   { type = NavType.StringType; defaultValue = "" },
                navArgument("dt")  { type = NavType.StringType; defaultValue = "" },
                navArgument("cls") { type = NavType.StringType; defaultValue = "economy" },
                navArgument("pax") { type = NavType.StringType; defaultValue = "1" }
            )
        ) { entry ->
            val args = entry.arguments!!
            val searchParams = buildMap {
                put("origin",      args.getString("o")   ?: "")
                put("destination", args.getString("d")   ?: "")
                put("date",        args.getString("dt")  ?: "")
                put("cabin_class", args.getString("cls") ?: "economy")
                put("passengers",  args.getString("pax") ?: "1")
            }
            FlightResultsScreen(
                searchParams      = searchParams,
                onFlightSelected  = { flightId ->
                    navController.navigate(
                        Screen.SeatSelection.route(
                            flightId = flightId,
                            cls      = searchParams["cabin_class"] ?: "economy",
                            pax      = searchParams["passengers"]?.toIntOrNull() ?: 1
                        )
                    )
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.SeatSelection.route,
            arguments = listOf(
                navArgument("flightId") { type = NavType.IntType },
                navArgument("cls")      { type = NavType.StringType; defaultValue = "economy" },
                navArgument("pax")      { type = NavType.StringType; defaultValue = "1" }
            )
        ) { entry ->
            val args = entry.arguments!!
            SeatSelectionScreen(
                flightId         = args.getInt("flightId"),
                cabinClass       = args.getString("cls") ?: "economy",
                passengers       = args.getString("pax")?.toIntOrNull() ?: 1,
                onBookingCreated = { bookingId -> navController.navigate(Screen.Payment.route(bookingId)) },
                onBack           = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Payment.route,
            arguments = listOf(navArgument("bookingId") { type = NavType.IntType })
        ) { entry ->
            PaymentScreen(
                bookingId        = entry.arguments!!.getInt("bookingId"),
                onPaymentSuccess = { bookingId -> navController.navigate(Screen.BookingConfirm.route(bookingId)) { popUpTo(Screen.Home.route) } },
                onBack           = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.BookingConfirm.route,
            arguments = listOf(navArgument("bookingId") { type = NavType.IntType })
        ) { entry ->
            BookingConfirmationScreen(
                bookingId      = entry.arguments!!.getInt("bookingId"),
                onGoHome       = { navController.navigate(Screen.Home.route) { popUpTo(0) { inclusive = true } } },
                onViewBookings = { navController.navigate(Screen.MyBookings.route) { popUpTo(Screen.Home.route) } }
            )
        }

        composable(Screen.MyBookings.route) {
            MyBookingsScreen(
                onBookingDetail = { id -> navController.navigate(Screen.BookingDetail.route(id)) },
                onBack          = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.BookingDetail.route,
            arguments = listOf(navArgument("bookingId") { type = NavType.IntType })
        ) { entry ->
            BookingDetailScreen(
                bookingId = entry.arguments!!.getInt("bookingId"),
                onBack    = { navController.popBackStack() }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onBack   = { navController.popBackStack() },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } }
                }
            )
        }
    }
}
