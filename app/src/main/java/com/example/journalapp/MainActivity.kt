package com.example.journalapp

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.*
import androidx.navigation.compose.rememberNavController
import com.example.journalapp.data.preferences.PreferencesManager
import com.example.journalapp.security.BiometricAuthManager
import com.example.journalapp.ui.navigation.NavGraph
import com.example.journalapp.ui.navigation.Screen
import com.example.journalapp.ui.screens.lock.LockScreen
import com.example.journalapp.ui.screens.splash.SplashScreen
import com.example.journalapp.ui.theme.JournalAppTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var preferencesManager: PreferencesManager

    @Inject
    lateinit var biometricAuthManager: BiometricAuthManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JournalAppTheme {
                var showSplash by remember { mutableStateOf(true) }
                val isBiometricEnabled by preferencesManager.isBiometricEnabled.collectAsState(initial = false)
                var isUnlocked by remember { mutableStateOf(false) }

                if (showSplash) {
                    SplashScreen(onSplashFinished = { showSplash = false })
                } else {
                    val isLoggedIn by preferencesManager.username.collectAsState(initial = null)
                    
                    if (isUnlocked || !isBiometricEnabled) {
                        val navController = rememberNavController()
                        val startDestination = if (isLoggedIn != null) Screen.Home.route else Screen.Login.route
                        NavGraph(navController = navController, startDestination = startDestination)
                    } else {
                        LockScreen(
                            biometricAuthManager = biometricAuthManager,
                            onAuthenticated = { isUnlocked = true }
                        )
                    }
                }
            }
        }
    }
}
