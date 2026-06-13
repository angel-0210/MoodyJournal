package com.example.journalapp.ui.screens.lock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.journalapp.security.BiometricAuthManager
import com.example.journalapp.ui.components.CloudBackground
import com.example.journalapp.ui.components.CloudButton
import com.example.journalapp.ui.components.CloudCard

@Composable
fun LockScreen(
    biometricAuthManager: BiometricAuthManager,
    onAuthenticated: () -> Unit
) {
    val context = LocalContext.current

    fun authenticate() {
        if (context is FragmentActivity) {
            biometricAuthManager.showBiometricPrompt(
                activity = context,
                onSuccess = onAuthenticated,
                onError = { /* Handle error or show fallback */ }
            )
        }
    }

    LaunchedEffect(Unit) {
        authenticate()
    }

    CloudBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(56.dp),
                    tint = MaterialTheme.colorScheme.surface
                )
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            CloudCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = 12.dp
            ) {
                Text(
                    "Security First",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                
                Text(
                    "Authenticate to access your private journal entries and secure reflections.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 8.dp)
                )
                
                Spacer(modifier = Modifier.height(48.dp))
                
                CloudButton(
                    onClick = { authenticate() },
                    modifier = Modifier.fillMaxWidth(),
                    text = "Unlock with Biometrics"
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                TextButton(
                    onClick = { /* Fallback to PIN/Password */ },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Use Secret Pin", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
