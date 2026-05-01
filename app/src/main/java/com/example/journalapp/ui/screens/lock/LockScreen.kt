package com.example.journalapp.ui.screens.lock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.journalapp.ui.components.*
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
                    tint = MaterialTheme.colorScheme.outline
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
                    color = MaterialTheme.colorScheme.onSecondary
                )
                
                Text(
                    "Authenticate to access your private journal entries and secure reflections.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.6f),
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
                    Text("Use Secret Pin", color = MaterialTheme.colorScheme.outline, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
