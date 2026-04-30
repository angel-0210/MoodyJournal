package com.example.journalapp.ui.screens.entry_detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.journalapp.data.local.entity.JournalEntry
import com.example.journalapp.ui.components.*
import com.example.journalapp.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryDetailScreen(
    onBack: () -> Unit,
    viewModel: EntryDetailViewModel = hiltViewModel()
) {
    val entry by viewModel.entry.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    CloudBackground {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Reflection", style = MaterialTheme.typography.titleLarge, color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    },
                    actions = {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color.White.copy(alpha = 0.4f))
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                entry?.let { entry ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        EntryHeader(entry)

                        CloudCard(modifier = Modifier.fillMaxWidth(), alpha = 0.4f) {
                            Text(
                                text = entry.content,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White,
                                lineHeight = 28.sp
                            )
                        }

                        InsightSection(entry)

                        TagsSection(entry.emotionTags)

                        SuggestionSection(entry.aiSuggestions)
                        
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = HighlightColor)
                }
            }
        }
    }

    if (showDeleteDialog) {
        DeleteConfirmationDialog(
            onConfirm = {
                viewModel.deleteEntry(onBack)
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Composable
fun EntryHeader(entry: JournalEntry) {
    val moodColor = when (entry.mood) {
        "Happy" -> MoodHappy
        "Sad" -> MoodSad
        "Anxious" -> MoodAnxious
        "Angry" -> MoodAngry
        else -> MoodNeutral
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = moodColor.copy(alpha = 0.2f),
                shape = CircleShape,
                border = androidx.compose.foundation.BorderStroke(1.dp, moodColor.copy(alpha = 0.5f))
            ) {
                Text(
                    text = entry.mood,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = moodColor,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = SimpleDateFormat("h:mm a • MMM d, yyyy", Locale.getDefault()).format(Date(entry.date)),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.4f)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = entry.title.ifEmpty { "Voice Reflection" },
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            fontWeight = FontWeight.Light,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun InsightSection(entry: JournalEntry) {
    Column {
        Text(
            text = "Emotional Metrics",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            InsightItem(
                modifier = Modifier.weight(1f),
                label = "Stress",
                value = "${entry.stressLevel}/10",
                icon = Icons.Rounded.Speed,
                accentColor = Color(0xFFE57373)
            )
            InsightItem(
                modifier = Modifier.weight(1f),
                label = "Intensity",
                value = "${entry.moodIntensity}/10",
                icon = Icons.Rounded.Psychology,
                accentColor = HighlightColor
            )
        }
    }
}

@Composable
fun InsightItem(
    modifier: Modifier,
    label: String,
    value: String,
    icon: ImageVector,
    accentColor: Color
) {
    CloudCard(
        modifier = modifier,
        alpha = 0.2f,
        elevation = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, style = MaterialTheme.typography.titleLarge, color = Color.White)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.4f))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagsSection(tags: String) {
    if (tags.isEmpty()) return
    Column {
        Text(
            text = "Core Themes",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            tags.split(",").forEach { tag ->
                SuggestionChip(
                    onClick = {},
                    label = { Text(tag.trim(), color = HighlightColor) },
                    shape = RoundedCornerShape(12.dp),
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = HighlightColor.copy(alpha = 0.1f)
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                HighlightColor,
                                HighlightColor.copy(alpha = 0.5f)
                            )
                    )
                    )
                )
            }
        }
    }
}

@Composable
fun SuggestionSection(suggestion: String) {
    if (suggestion.isEmpty()) return
    CloudCard(
        modifier = Modifier.fillMaxWidth(),
        alpha = 0.3f,
        elevation = 4.dp
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = HighlightColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "AI Perspective",
                    style = MaterialTheme.typography.titleSmall,
                    color = HighlightColor
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = suggestion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    lineHeight = 24.sp
                )
            }
        }
    }
}

@Composable
fun DeleteConfirmationDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Reflection", color = Color.White) },
        text = { Text("This entry will be permanently removed from your journey.", color = Color.White.copy(alpha = 0.7f)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Delete", color = Color(0xFFE57373))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = HighlightColor)
            }
        },
        containerColor = SurfaceDark,
        shape = RoundedCornerShape(20.dp)
    )
}
