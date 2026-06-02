package com.example.journalapp.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.journalapp.ui.components.*
import com.example.journalapp.ui.theme.MoodAngry

@Composable
fun RegisterScreen(
    onRegisterClick: () -> Unit,
    onBackToLogin: () -> Unit,
    viewModel: AuthViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    CloudBackground {
        Scaffold(
            containerColor = Color.Transparent,
            modifier = Modifier.fillMaxSize()
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
                contentPadding = PaddingValues(vertical = 40.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        IconButton(onClick = onBackToLogin) {
                            Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                }

                item {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonAdd,
                            contentDescription = null,
                            modifier = Modifier.size(45.dp),
                            tint = MaterialTheme.colorScheme.primaryContainer
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text(
                        text = "Begin Your Journey",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Light,
                        textAlign = TextAlign.Center
                    )
                    
                    Text(
                        text = "Create an account to start your story",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center
                    )
                }
                
                item {
                    CloudCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CloudTextField(
                            value = uiState.name,
                            onValueChange = viewModel::onNameChange,
                            label = "Full Name",
                            trailingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)) }
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        CloudTextField(
                            value = uiState.email,
                            onValueChange = viewModel::onEmailChange,
                            label = "Email Address",
                            trailingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)) }
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        CloudTextField(
                            value = uiState.password,
                            onValueChange = viewModel::onPasswordChange,
                            label = "Password",
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
                                    )
                                }
                            }
                        )
                        
                        AnimatedVisibility(visible = uiState.password.isNotEmpty()) {
                            val strength = when {
                                uiState.password.length < 6 -> 0.3f
                                uiState.password.length < 10 -> 0.7f
                                else -> 1.0f
                            }
                            val color = when {
                                uiState.password.length < 6 -> MoodAngry
                                uiState.password.length < 10 -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.primary
                            }
                            
                            Column(modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)) {
                                LinearProgressIndicator(
                                    progress = { strength },
                                    modifier = Modifier.fillMaxWidth().clip(CircleShape),
                                    color = color,
                                    trackColor = color.copy(alpha = 0.1f),
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        CloudTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = "Confirm Password",
                            visualTransformation = PasswordVisualTransformation(),
                            trailingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)) }
                        )
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        uiState.error?.let { error ->
                            Text(
                                text = error,
                                color = MoodAngry,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                        }

                        if (uiState.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally), color = MaterialTheme.colorScheme.primary)
                        } else {
                            CloudButton(
                                onClick = { viewModel.register(confirmPassword, onRegisterClick) },
                                modifier = Modifier.fillMaxWidth(),
                                text = "Join the Journey"
                            )
                        }
                    }
                }
                
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 24.dp)
                    ) {
                        Text("Part of the community?", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        TextButton(onClick = onBackToLogin) {
                            Text("Sign In", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}
