package com.example.journalapp.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.journalapp.data.local.entity.JournalEntry
import com.example.journalapp.ui.components.*
import com.example.journalapp.ui.screens.home.components.WellnessDashboard
import com.example.journalapp.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddEntry: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToBreathing: () -> Unit,
    onNavigateToAiCoach: () -> Unit,
    onEntryClick: (Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val homeState by viewModel.homeState.collectAsState()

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
                            letterSpacing = 1.5.sp
                        )
                    },
                    actions = {
                        IconButton(onClick = onNavigateToCalendar) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = "Calendar", tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
                        }
                        IconButton(onClick = onNavigateToAnalytics) {
                            Icon(Icons.Rounded.BarChart, contentDescription = "Analytics", tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
                        }
                        IconButton(onClick = onNavigateToSettings) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            floatingActionButton = {
                AnimatedFab(
                    extended = true,
                    onClick = onAddEntry,
                    icon = Icons.Rounded.Mic,
                    text = "Voice Journal"
                )
            },
            floatingActionButtonPosition = FabPosition.End,
            containerColor = Color.Transparent
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    WellnessDashboard(
                        mood = homeState.dominantMood,
                        stressLevel = homeState.trends?.averageStressLevel?.toInt() ?: 5,
                        userName = homeState.userName,
                        burnoutAlert = homeState.trends?.burnoutAlert ?: false,
                        onStartBreathing = onNavigateToBreathing,
                        onStartAiCoach = onNavigateToAiCoach,
                        modifier = Modifier.padding(horizontal = 0.dp) // Resetting potential internal padding
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Recent Reflections",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.SemiBold
                        )
                        TextButton(onClick = onNavigateToHistory) {
                            Text("See All", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                if (homeState.isLoading) {
                    items(3) {
                        JournalEntrySkeleton()
                    }
                } else if (homeState.recentEntries.isEmpty()) {
                    item {
                        EmptyHomeState()
                    }
                } else {
                    items(homeState.recentEntries) { entry ->
                        JournalEntryCard(entry = entry, onClick = { onEntryClick(entry.id) })
                    }
                }
                
                item { Spacer(modifier = Modifier.height(100.dp)) }
            }
        }
    }
}

@Composable
fun EmptyHomeState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(60.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "It's quiet here...",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
        )
        Text(
            "Take a moment to reflect.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
        )
    }
}

@Composable
fun JournalEntryCard(entry: JournalEntry, onClick: () -> Unit) {
    val dateStr = remember(entry.date) {
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(entry.date))
    }

    val moodColor = when (entry.mood) {
        "Happy" -> MoodHappy
        "Sad" -> MoodSad
        "Anxious" -> MoodAnxious
        "Angry" -> MoodAngry
        else -> MoodNeutral
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .offset(y = 4.dp)
                    .background(moodColor, CircleShape)
                    .border(1.5.dp, MaterialTheme.colorScheme.surface.copy(alpha = 0.5f), CircleShape)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = entry.mood,
                        style = MaterialTheme.typography.labelLarge,
                        color = moodColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = entry.title.ifEmpty { "Voice Journal Entry" },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = entry.aiSummary.ifEmpty { entry.content },
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
                if (entry.aiSummary.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "AI Summarized",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                    }
                }
            }
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                modifier = Modifier.align(Alignment.CenterVertically)
            )
        }
    }
}
