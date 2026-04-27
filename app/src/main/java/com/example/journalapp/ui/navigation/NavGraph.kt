package com.example.journalapp.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.journalapp.ui.screens.entry_detail.EntryDetailScreen
import com.example.journalapp.ui.screens.add_entry.AddEntryScreen
import com.example.journalapp.ui.screens.calendar.CalendarScreen
import com.example.journalapp.ui.screens.dashboard.DashboardScreen
import com.example.journalapp.ui.screens.history.HistoryScreen
import com.example.journalapp.ui.screens.home.HomeScreen
import com.example.journalapp.ui.screens.settings.SettingsScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onAddEntry = { navController.navigate(Screen.AddEntry.route) },
                onNavigateToHistory = { navController.navigate(Screen.History.route) },
                onNavigateToAnalytics = { navController.navigate(Screen.Analytics.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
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
        composable("calendar") {
            CalendarScreen(
                onBack = { navController.popBackStack() },
                onEntryClick = { entryId -> navController.navigate(Screen.EntryDetail.createRoute(entryId)) }
            )
        }
        composable(Screen.Analytics.route) {
            DashboardScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Settings.route) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = Screen.EntryDetail.route,
            arguments = listOf(navArgument("entryId") { type = NavType.LongType })
        ) {
            EntryDetailScreen(onBack = { navController.popBackStack() })
        }
    }
}

@Composable
fun PlaceholderScreen(name: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = name)
    }
}
