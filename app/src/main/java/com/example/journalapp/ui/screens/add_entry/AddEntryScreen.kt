package com.example.journalapp.ui.screens.add_entry

import android.Manifest
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.journalapp.ui.components.*
import com.example.journalapp.ui.theme.*
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun AddEntryScreen(
    onBack: () -> Unit,
    viewModel: AddEntryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val speechState by viewModel.speechState.collectAsState()
    val scrollState = rememberScrollState()

    val permissionState = rememberPermissionState(permission = Manifest.permission.RECORD_AUDIO)

    CloudBackground {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("New Reflection", style = MaterialTheme.typography.titleLarge, color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    },
                    actions = {
                        TextButton(onClick = { viewModel.saveEntry(onBack) }) {
                            Text("Save", fontWeight = FontWeight.Bold, color = HighlightColor)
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
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(32.dp))

                RecordingHeader(isRecording = speechState.isSpeaking)

                Spacer(modifier = Modifier.height(48.dp))

                RecordingButton(
                    isRecording = speechState.isSpeaking,
                    onClick = {
                        if (speechState.isSpeaking) {
                            viewModel.stopListening()
                        } else {
                            if (permissionState.status.isGranted) {
                                viewModel.startListening()
                            } else {
                                permissionState.launchPermissionRequest()
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(48.dp))

                RecordingFeedback(
                    spokenText = speechState.spokenText,
                    isRecording = speechState.isSpeaking
                )

                Spacer(modifier = Modifier.height(40.dp))

                CloudCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    alpha = 0.4f
                ) {
                    MoodSelectionSection(
                        selectedMood = uiState.mood,
                        onMoodSelected = viewModel::onMoodChange
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Reflection Details",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    CloudTextField(
                        value = uiState.title,
                        onValueChange = viewModel::onTitleChange,
                        label = "Title (Optional)"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    CloudTextField(
                        value = uiState.content,
                        onValueChange = viewModel::onContentChange,
                        label = "Your thoughts...",
                        modifier = Modifier.heightIn(min = 150.dp)
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun RecordingHeader(isRecording: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = if (isRecording) "Listening to you..." else "Ready to listen",
            style = MaterialTheme.typography.headlineSmall,
            color = if (isRecording) HighlightColor else Color.White,
            fontWeight = FontWeight.Light
        )
        if (isRecording) {
            Text(
                text = "Speak naturally about your day",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun RecordingButton(isRecording: Boolean, onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRecording) 1.15f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(contentAlignment = Alignment.Center) {
        if (isRecording) {
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .scale(scale)
                    .background(HighlightColor.copy(alpha = 0.15f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .scale(scale * 0.9f)
                    .background(HighlightColor.copy(alpha = 0.25f), CircleShape)
            )
        }
        
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(CloudGradient))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = OnAccent
            )
        }
    }
}

@Composable
fun RecordingFeedback(spokenText: String, isRecording: Boolean) {
    AnimatedVisibility(
        visible = isRecording || spokenText.isNotEmpty(),
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        CloudCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            alpha = 0.2f,
            elevation = 0.dp
        ) {
            Text(
                text = spokenText.ifEmpty { "Analyzing your voice..." },
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun MoodSelectionSection(selectedMood: String, onMoodSelected: (String) -> Unit) {
    Column {
        Text(
            text = "How do you feel?",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val moods = listOf(
                "Happy" to Icons.Rounded.SentimentVerySatisfied,
                "Sad" to Icons.Rounded.SentimentVeryDissatisfied,
                "Neutral" to Icons.Rounded.SentimentNeutral,
                "Anxious" to Icons.Rounded.SentimentDissatisfied
            )
            
            moods.forEach { (name, icon) ->
                MoodIcon(
                    name = name,
                    icon = icon,
                    isSelected = selectedMood == name,
                    onClick = { onMoodSelected(name) }
                )
            }
        }
    }
}

@Composable
fun MoodIcon(name: String, icon: ImageVector, isSelected: Boolean, onClick: () -> Unit) {
    val moodColor = when (name) {
        "Happy" -> MoodHappy
        "Sad" -> MoodSad
        "Neutral" -> MoodNeutral
        "Anxious" -> MoodAnxious
        else -> HighlightColor
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(
                    if (isSelected) moodColor.copy(alpha = 0.2f) else Color.Transparent,
                    RoundedCornerShape(16.dp)
                )
                .border(
                    width = 1.dp,
                    color = if (isSelected) moodColor else Color.White.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = name,
                tint = if (isSelected) moodColor else Color.White.copy(alpha = 0.4f),
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            name,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) moodColor else Color.White.copy(alpha = 0.4f)
        )
    }
}
