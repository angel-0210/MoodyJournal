package com.example.journalapp.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
fun HomeScreen(
    onAddEntry: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToCalendar: () -> Unit,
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
                            "Journal",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            letterSpacing = 2.sp
                        )
                    },
                    actions = {
                        IconButton(onClick = onNavigateToCalendar) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = "Calendar", tint = HighlightColor)
                        }
                        IconButton(onClick = onNavigateToAnalytics) {
                            Icon(Icons.Rounded.TrendingUp, contentDescription = "Analytics", tint = HighlightColor)
                        }
                        IconButton(onClick = onNavigateToSettings) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = HighlightColor)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = onAddEntry,
                    containerColor = Color.Transparent,
                    contentColor = OnAccent,
                    elevation = FloatingActionButtonDefaults.elevation(0.dp),
                    modifier = Modifier
                        .size(72.dp)
                        .background(Brush.linearGradient(CloudGradient), CircleShape)
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = "Add Entry", modifier = Modifier.size(36.dp))
                }
            },
            containerColor = Color.Transparent
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    WelcomeHeader(userName = homeState.userName)
                }

                item {
                    DailyMoodSummary(
                        dominantMood = homeState.dominantMood,
                        todayEntryCount = homeState.todayEntryCount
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
                            color = Color.White
                        )
                        TextButton(onClick = onNavigateToHistory) {
                            Text("See All", color = HighlightColor)
                        }
                    }
                }

                if (homeState.recentEntries.isEmpty()) {
                    item {
                        EmptyHomeState()
                    }
                } else {
                    items(homeState.recentEntries) { entry ->
                        JournalEntryCard(entry = entry, onClick = { onEntryClick(entry.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun WelcomeHeader(userName: String) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = "Hello, $userName",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            fontWeight = FontWeight.Light
        )
        Text(
            text = "Your emotional space is ready.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun DailyMoodSummary(dominantMood: String, todayEntryCount: Int) {
    val (moodIcon, moodColor) = when (dominantMood) {
        "Happy" -> Icons.Rounded.SentimentVerySatisfied to MoodHappy
        "Sad" -> Icons.Rounded.SentimentVeryDissatisfied to MoodSad
        "Anxious" -> Icons.Rounded.SentimentDissatisfied to MoodAnxious
        "Angry" -> Icons.Rounded.SentimentDissatisfied to MoodAngry
        else -> Icons.Rounded.SentimentNeutral to MoodNeutral
    }

    CloudCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = 12.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(moodColor.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    moodIcon,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = moodColor
                )
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column {
                Text(
                    "Mostly $dominantMood",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    if (todayEntryCount > 0) {
                        "Recorded $todayEntryCount time${if (todayEntryCount == 1) "" else "s"} today"
                    } else {
                        "No reflections shared yet"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun EmptyHomeState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Rounded.AutoAwesome,
            contentDescription = null,
            modifier = Modifier.size(100.dp),
            tint = Color.White.copy(alpha = 0.1f)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "Quiet day so far...",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White.copy(alpha = 0.4f)
        )
        Text(
            "Tap the mic to share your thoughts.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.3f)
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

    CloudCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = 4.dp,
        alpha = 0.5f
    ) {
        Box(modifier = Modifier.clickable(onClick = onClick)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(moodColor, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = entry.mood,
                            style = MaterialTheme.typography.labelMedium,
                            color = moodColor
                        )
                        Text(
                            text = "  \u2022  $dateStr",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.4f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = entry.title.ifEmpty { "Voice Journal Entry" },
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = entry.content,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.3f)
                )
            }
        }
    }
}
