package com.example.journalapp.ui.screens.add_entry

import android.Manifest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.SentimentNeutral
import androidx.compose.material.icons.rounded.SentimentVeryDissatisfied
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.journalapp.data.remote.ai.SentimentResult
import com.example.journalapp.ui.components.CloudBackground
import com.example.journalapp.ui.components.CloudTextField
import com.example.journalapp.ui.components.GlassCard
import com.example.journalapp.ui.theme.JournalAppTheme
import com.example.journalapp.ui.theme.MoodAngry
import com.example.journalapp.ui.theme.MoodAnxious
import com.example.journalapp.ui.theme.MoodHappy
import com.example.journalapp.ui.theme.MoodNeutral
import com.example.journalapp.ui.theme.MoodSad
import com.example.journalapp.ui.theme.WellnessGradient
import com.example.journalapp.util.SpeechState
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
    val aiPreview by viewModel.aiPreview.collectAsState()

    val permissionState = rememberPermissionState(permission = Manifest.permission.RECORD_AUDIO)

    AddEntryContent(
        uiState = uiState,
        speechState = speechState,
        aiPreview = aiPreview,
        onBack = onBack,
        onSave = { viewModel.saveEntry(onBack) },
        onRecordClick = {
            if (uiState.recordingState == RecordingState.RECORDING || uiState.recordingState == RecordingState.PAUSED) {
                viewModel.stopListening()
            } else {
                if (permissionState.status.isGranted) {
                    viewModel.startListening()
                } else {
                    permissionState.launchPermissionRequest()
                }
            }
        },
        onPauseClick = viewModel::pauseRecording,
        onResumeClick = viewModel::resumeRecording,
        onCancelClick = viewModel::cancelRecording,
        onTitleChange = viewModel::onTitleChange,
        onContentChange = viewModel::onContentChange,
        onMoodChange = viewModel::onMoodChange
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEntryContent(
    uiState: AddEntryUiState,
    speechState: SpeechState,
    aiPreview: SentimentResult?,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onRecordClick: () -> Unit,
    onPauseClick: () -> Unit,
    onResumeClick: () -> Unit,
    onCancelClick: () -> Unit,
    onTitleChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onMoodChange: (String) -> Unit
) {
    val scrollState = rememberScrollState()

    CloudBackground {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { 
                        Text(
                            "Voice Journal", 
                            style = MaterialTheme.typography.titleLarge, 
                            color = MaterialTheme.colorScheme.onBackground, 
                            fontWeight = FontWeight.Light,
                            letterSpacing = 1.sp
                        ) 
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                        }
                    },
                    actions = {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        } else {
                            TextButton(onClick = onSave, enabled = uiState.recordingState == RecordingState.IDLE) {
                                Text("Save", fontWeight = FontWeight.Bold, color = if(uiState.recordingState == RecordingState.IDLE) MaterialTheme.colorScheme.primary else Color.Gray, fontSize = 16.sp)
                            }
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
                Spacer(modifier = Modifier.height(24.dp))

                RecordingHeader(
                    recordingState = uiState.recordingState,
                    durationMillis = uiState.recordingDurationMillis
                )

                Spacer(modifier = Modifier.height(40.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (uiState.recordingState != RecordingState.IDLE) {
                        IconButton(
                            onClick = onCancelClick,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Cancel", tint = MaterialTheme.colorScheme.error)
                        }
                        Spacer(modifier = Modifier.width(24.dp))
                    }

                    RecordingButton(
                        recordingState = uiState.recordingState,
                        onClick = onRecordClick
                    )

                    if (uiState.recordingState != RecordingState.IDLE) {
                        Spacer(modifier = Modifier.width(24.dp))
                        IconButton(
                            onClick = {
                                if (uiState.recordingState == RecordingState.RECORDING) onPauseClick()
                                else onResumeClick()
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                if (uiState.recordingState == RecordingState.RECORDING) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (uiState.recordingState == RecordingState.RECORDING) "Pause" else "Resume",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                RecordingFeedback(
                    spokenText = speechState.spokenText,
                    isRecording = uiState.recordingState == RecordingState.RECORDING
                )

                if (uiState.isAiAnalyzing) {
                    Spacer(modifier = Modifier.height(24.dp))
                    AiAnalyzingIndicator()
                }

                aiPreview?.let { preview ->
                    Spacer(modifier = Modifier.height(32.dp))
                    AiAnalysisPreviewCard(preview = preview)
                }

                Spacer(modifier = Modifier.height(32.dp))

                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                ) {
                    MoodSelectionSection(
                        selectedMood = uiState.mood,
                        onMoodSelected = onMoodChange
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = "Your Reflection",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    CloudTextField(
                        value = uiState.title,
                        onValueChange = onTitleChange,
                        label = "Title (Optional)"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    CloudTextField(
                        value = uiState.content,
                        onValueChange = onContentChange,
                        label = "What's on your mind?",
                        modifier = Modifier.heightIn(min = 180.dp)
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun AiAnalyzingIndicator() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Icon(
            Icons.Rounded.AutoAwesome,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            "AI is listening and learning...",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAnalysisPreviewCard(preview: SentimentResult) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "AI Insight",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = preview.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SentimentBadge(score = preview.sentimentScore)
                BurnoutBadge(risk = preview.burnoutRisk)
            }
            
            if (preview.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    preview.tags.forEach { tag ->
                        SuggestionChip(
                            onClick = { },
                            label = { Text(tag, fontSize = 10.sp) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RecordingHeader(recordingState: RecordingState, durationMillis: Long) {
    val durationText = remember(durationMillis) {
        val seconds = (durationMillis / 1000) % 60
        val minutes = (durationMillis / (1000 * 60)) % 60
        String.format("%02d:%02d", minutes, seconds)
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = when (recordingState) {
                RecordingState.RECORDING -> "Listening..."
                RecordingState.PAUSED -> "Paused"
                RecordingState.IDLE -> "Share your thoughts"
            },
            style = MaterialTheme.typography.headlineSmall,
            color = if (recordingState == RecordingState.RECORDING) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.ExtraLight
        )
        
        if (recordingState != RecordingState.IDLE) {
            Text(
                text = durationText,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
        } else {
            Text(
                text = "I'm here to listen. Speak naturally.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
fun RecordingButton(recordingState: RecordingState, onClick: () -> Unit) {
    val isRecording = recordingState == RecordingState.RECORDING
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRecording) 1.2f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(contentAlignment = Alignment.Center) {
        if (isRecording) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .scale(scale)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(scale * 0.9f)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
            )
        }
        
        Box(
            modifier = Modifier
                .size(90.dp)
                .graphicsLayer {
                    shadowElevation = 12.dp.toPx()
                    shape = CircleShape
                }
                .background(WellnessGradient, CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (recordingState != RecordingState.IDLE) Icons.Rounded.Stop else Icons.Rounded.Mic,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.onBackground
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 40.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = spokenText.ifEmpty { "Waiting for your voice..." },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                fontStyle = if (spokenText.isEmpty()) androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun MoodSelectionSection(selectedMood: String, onMoodSelected: (String) -> Unit) {
    Column {
        Text(
            text = "Mood of this moment",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(20.dp))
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
        else -> MaterialTheme.colorScheme.primary
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .background(
                    if (isSelected) moodColor.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    RoundedCornerShape(18.dp)
                )
                .border(
                    width = 1.dp,
                    color = if (isSelected) moodColor else Color.Transparent,
                    shape = RoundedCornerShape(18.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = name,
                tint = if (isSelected) moodColor else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            name,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) moodColor else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun SentimentBadge(score: Float) {
    val color = when {
        score >= 0.7f -> MoodHappy
        score <= 0.3f -> MoodSad
        else -> MoodNeutral
    }
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = CircleShape,
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Sentiment: ${(score * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = color
            )
        }
    }
}

@Composable
fun BurnoutBadge(risk: Int) {
    val color = when {
        risk >= 7 -> MoodAngry
        risk >= 4 -> MoodAnxious
        else -> MoodHappy
    }
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = CircleShape,
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.Whatshot,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = color
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Burnout Risk: $risk/10",
                style = MaterialTheme.typography.labelMedium,
                color = color
            )
        }
    }
}

@Preview(showBackground = true, name = "Default State")
@Composable
fun AddEntryScreenPreview() {
    JournalAppTheme {
        AddEntryContent(
            uiState = AddEntryUiState(
                title = "A Peaceful Morning",
                content = "Today I woke up feeling very refreshed and ready to take on the world.",
                mood = "Happy"
            ),
            speechState = SpeechState(
                spokenText = "I am feeling great today",
                isSpeaking = false
            ),
            aiPreview = null,
            onBack = {},
            onSave = {},
            onRecordClick = {},
            onPauseClick = {},
            onResumeClick = {},
            onCancelClick = {},
            onTitleChange = {},
            onContentChange = {},
            onMoodChange = {}
        )
    }
}

@Preview(showBackground = true, name = "Recording State")
@Composable
fun AddEntryScreenRecordingPreview() {
    JournalAppTheme {
        AddEntryContent(
            uiState = AddEntryUiState(),
            speechState = SpeechState(
                spokenText = "I'm thinking about...",
                isSpeaking = true
            ),
            aiPreview = null,
            onBack = {},
            onSave = {},
            onRecordClick = {},
            onPauseClick = {},
            onResumeClick = {},
            onCancelClick = {},
            onTitleChange = {},
            onContentChange = {},
            onMoodChange = {}
        )
    }
}
