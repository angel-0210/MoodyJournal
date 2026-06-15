package com.example.journalapp.ui.navigation

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.journalapp.ui.screens.auth.AuthViewModel
import com.example.journalapp.ui.screens.entry_detail.EntryDetailScreen
import com.example.journalapp.ui.screens.add_entry.AddEntryScreen
import com.example.journalapp.ui.screens.calendar.CalendarScreen
import com.example.journalapp.ui.screens.dashboard.DashboardScreen
import com.example.journalapp.ui.screens.history.HistoryScreen
import com.example.journalapp.ui.screens.home.HomeScreen
import com.example.journalapp.ui.screens.settings.SettingsScreen
import com.example.journalapp.ui.screens.auth.LoginScreen
import com.example.journalapp.ui.screens.auth.RegisterScreen
import com.example.journalapp.ui.screens.wellness.BreathingScreen
import com.example.journalapp.ui.screens.wellness.AiCoachScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Login.route
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val authState by authViewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LaunchedEffect(Unit) {
                authViewModel.resetState()
            }
            LoginScreen(
                viewModel = authViewModel,
                onLoginClick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onRegisterClick = { navController.navigate(Screen.Register.route) }
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterClick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onBackToLogin = {
                    authViewModel.resetState()
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onAddEntry = { navController.navigate(Screen.AddEntry.route) },
                onNavigateToHistory = { navController.navigate(Screen.History.route) },
                onNavigateToAnalytics = { navController.navigate(Screen.Analytics.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToCalendar = { navController.navigate(Screen.Calendar.route) },
                onNavigateToBreathing = { navController.navigate(Screen.Breathing.route) },
                onNavigateToAiCoach = { navController.navigate(Screen.AiCoach.route) },
                onEntryClick = { entryId -> navController.navigate(Screen.EntryDetail.createRoute(entryId)) }
            )
        }
        composable(Screen.AddEntry.route) {
            AddEntryScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.History.route) {
            HistoryScreen(
                onBack = { navController.popBackStack() },
                onEntryClick = { entryId -> navController.navigate(Screen.EntryDetail.createRoute(entryId)) }
            )
        }
        composable(Screen.Calendar.route) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                CalendarScreen(
                    onBack = { navController.popBackStack() },
                    onEntryClick = { entryId -> navController.navigate(Screen.EntryDetail.createRoute(entryId)) }
                )
            }
        }
        composable(Screen.Analytics.route) {
            DashboardScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Breathing.route) {
            BreathingScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(Screen.AiCoach.route) {
            AiCoachScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = Screen.EntryDetail.route,
            arguments = listOf(navArgument("entryId") { type = NavType.LongType })
        ) {
            EntryDetailScreen(onBack = { navController.popBackStack() })
        }
    }
}
