package com.example.journalapp.ui.screens.lock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.journalapp.security.BiometricAuthManager
import com.example.journalapp.ui.components.CloudBackground
import com.example.journalapp.ui.components.CloudButton
import com.example.journalapp.ui.components.CloudCard

@Composable
fun LockScreen(
    biometricAuthManager: BiometricAuthManager,
    onAuthenticated: () -> Unit,
    viewModel: LockViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    fun authenticate() {
        if (context is FragmentActivity) {
            biometricAuthManager.showBiometricPrompt(
                activity = context,
                onSuccess = onAuthenticated,
                onError = { viewModel.togglePinEntry() }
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
                
                Spacer(modifier = Modifier.height(32.dp))

                if (uiState.showPinEntry) {
                    OutlinedTextField(
                        value = uiState.pin,
                        onValueChange = {
                            viewModel.onPinChange(it)
                            if (it.length == 4) {
                                if (viewModel.verifyPin()) {
                                    onAuthenticated()
                                }
                            }
                        },
                        label = { Text("Enter 4-digit PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = uiState.isError,
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            errorContainerColor = Color.Transparent
                        )
                    )
                    if (uiState.isError) {
                        Text(
                            "Invalid PIN",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                CloudButton(
                    onClick = { authenticate() },
                    modifier = Modifier.fillMaxWidth(),
                    text = "Unlock with Biometrics"
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                TextButton(
                    onClick = { viewModel.togglePinEntry() },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        if (uiState.showPinEntry) "Cancel PIN" else "Use Secret Pin",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
