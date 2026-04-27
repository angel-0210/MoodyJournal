package com.example.journalapp.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddEntry : Screen("add_entry")
    object History : Screen("history")
    object Analytics : Screen("analytics")
    object Settings : Screen("settings")
    object EntryDetail : Screen("entry_detail/{entryId}") {
        fun createRoute(entryId: Long) = "entry_detail/$entryId"
    }
}
