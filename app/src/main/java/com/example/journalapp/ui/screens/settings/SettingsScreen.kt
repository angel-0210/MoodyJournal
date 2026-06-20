package com.example.journalapp.ui.screens.settings

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.journalapp.ui.components.*
import com.example.journalapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsState()
    val reminderTime by viewModel.reminderTime.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val userEmail by viewModel.userEmail.collectAsState()
    val logoutEvent by viewModel.logoutEvent.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    LaunchedEffect(logoutEvent) {
        if (logoutEvent) {
            viewModel.resetLogoutEvent()
            onLogout()
        }
    }

    CloudBackground {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { 
                        Text(
                            "Settings", 
                            style = MaterialTheme.typography.titleLarge, 
                            color = MaterialTheme.colorScheme.onBackground, 
                            fontWeight = FontWeight.Light,
                            letterSpacing = 1.5.sp
                        ) 
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scrollState)
            ) {
                ProfileSection(name = userName, email = userEmail)
                
                Spacer(modifier = Modifier.height(32.dp))
                
                SettingsGroup(title = "Security") {
                    SettingsItem(
                        title = "Biometric Lock",
                        subtitle = "Fingerprint authentication",
                        icon = Icons.Rounded.Fingerprint,
                        trailing = {
                            Switch(
                                checked = isBiometricEnabled,
                                onCheckedChange = viewModel::toggleBiometric,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.primary,
                                    checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                    uncheckedThumbColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                                    uncheckedTrackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f)
                                )
                            )
                        }
                    )
                    
                    var showPinDialog by remember { mutableStateOf(false) }
                    SettingsItem(
                        title = "Secret PIN",
                        subtitle = "Fallback security method",
                        icon = Icons.Rounded.Password,
                        onClick = { showPinDialog = true }
                    )
                    
                    if (showPinDialog) {
                        PinSetupDialog(
                            onPinSet = { pin ->
                                viewModel.updatePin(pin)
                                showPinDialog = false
                            },
                            onDismiss = { showPinDialog = false }
                        )
                    }
                }
                
                SettingsGroup(title = "System") {
                    var showTimePicker by remember { mutableStateOf(false) }
                    
                    SettingsItem(
                        title = "Daily Reminder",
                        subtitle = "Alert set for $reminderTime",
                        icon = Icons.Rounded.Notifications,
                        onClick = { showTimePicker = true }
                    )
                    
                    if (showTimePicker) {
                        TimePickerOverlay(
                            reminderTime = reminderTime,
                            onTimeSelected = { newTime ->
                                viewModel.updateReminderTime(newTime)
                                showTimePicker = false
                            },
                            onDismiss = { showTimePicker = false }
                        )
                    }
                }
                
                SettingsGroup(title = "Data Management") {
                    SettingsItem(
                        title = "Export CSV",
                        subtitle = "Download your journey history",
                        icon = Icons.Rounded.Share,
                        onClick = {
                            viewModel.exportToCSV { file ->
                                if (file != null) {
                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.provider",
                                        file
                                    )
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/csv"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Export Journal"))
                                }
                            }
                        }
                    )
                }
                
                SettingsGroup(title = "Account") {
                    SettingsItem(
                        title = "Logout",
                        subtitle = "Sign out from session",
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        onClick = { viewModel.logout() },
                        tint = MoodAngry
                    )
                }

                SettingsGroup(title = "Legal") {
                    SettingsItem(
                        title = "Privacy Policy",
                        subtitle = "How we handle your voice & data",
                        icon = Icons.Rounded.PrivacyTip,
                        onClick = { /* Open Privacy Policy Link */ }
                    )
                    SettingsItem(
                        title = "Terms of Service",
                        subtitle = "App usage agreements",
                        icon = Icons.Rounded.Description,
                        onClick = { /* Open Terms Link */ }
                    )
                }
                
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun ProfileSection(name: String, email: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Person,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.outline
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            name,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            email,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
        )
    }
}

@Composable
fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 12.dp, bottom = 12.dp)
        )
        CloudCard(modifier = Modifier.fillMaxWidth(), elevation = 0.dp) {
            content()
        }
    }
}

@Composable
fun SettingsItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Surface(
        onClick = onClick ?: {},
        enabled = onClick != null,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f))
            }
            trailing?.invoke()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerOverlay(
    reminderTime: String,
    onTimeSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val currentTime = reminderTime.split(":")
    val timePickerState = rememberTimePickerState(
        initialHour = currentTime[0].toInt(),
        initialMinute = currentTime[1].toInt(),
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onTimeSelected(String.format("%02d:%02d", timePickerState.hour, timePickerState.minute))
            }) {
                Text("OK", color = MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        text = {
            TimePicker(
                state = timePickerState,
                colors = TimePickerDefaults.colors(
                    clockDialColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                    selectorColor = MaterialTheme.colorScheme.primary,
                    periodSelectorSelectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                    timeSelectorSelectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                )
            )
        }
    )
}

@Composable
fun PinSetupDialog(
    onPinSet: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var isConfirmStage by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isConfirmStage) "Confirm PIN" else "Set Secret PIN") },
        text = {
            Column {
                Text(
                    if (isConfirmStage) "Please re-enter your 4-digit PIN." else "Enter a 4-digit PIN for fallback security.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = if (isConfirmStage) confirmPin else pin,
                    onValueChange = {
                        if (it.length <= 4 && it.all { c -> c.isDigit() }) {
                            if (isConfirmStage) confirmPin = it else pin = it
                            error = null
                        }
                    },
                    label = { Text("4-Digit PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = error != null,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (isConfirmStage) {
                    if (pin == confirmPin && pin.length == 4) {
                        onPinSet(pin)
                    } else {
                        error = "PINs do not match"
                    }
                } else {
                    if (pin.length == 4) {
                        isConfirmStage = true
                    } else {
                        error = "PIN must be 4 digits"
                    }
                }
            }) {
                Text(if (isConfirmStage) "Save" else "Next")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
