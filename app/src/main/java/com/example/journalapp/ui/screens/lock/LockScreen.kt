package com.example.journalapp.ui.screens.lock

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.journalapp.util.security.BiometricAuthenticator

@Composable
fun LockScreen(
    onAuthenticated: () -> Unit
) {
    val context = LocalContext.current
    val authenticator = remember { BiometricAuthenticator(context) }

    fun authenticate() {
        if (context is FragmentActivity) {
            authenticator.promptBiometric(
                activity = context,
                title = "Authentication Required",
                subtitle = "Unlock your journal",
                onSuccess = onAuthenticated,
                onError = { _, _ -> /* Handle error or show fallback */ }
            )
        }
    }

    LaunchedEffect(Unit) {
        authenticate()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Journal Locked", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = { authenticate() }) {
                Icon(Icons.Rounded.Fingerprint, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Unlock")
            }
        }
    }
}

@Composable
fun <T> remember(calculation: () -> T): T = androidx.compose.runtime.remember(calculation)
