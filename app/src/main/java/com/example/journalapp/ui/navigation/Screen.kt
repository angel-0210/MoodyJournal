package com.example.journalapp.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object AddEntry : Screen("add_entry")
    object History : Screen("history")
    object Analytics : Screen("analytics")
    object Calendar : Screen("calendar")
    object Settings : Screen("settings")
    object Breathing : Screen("breathing")
    object AiCoach : Screen("ai_coach")
    object EntryDetail : Screen("entry_detail/{entryId}") {
        fun createRoute(entryId: Long) = "entry_detail/$entryId"
    }
}
