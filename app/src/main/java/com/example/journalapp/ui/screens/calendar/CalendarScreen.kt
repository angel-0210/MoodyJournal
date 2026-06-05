package com.example.journalapp.ui.screens.calendar

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.journalapp.data.local.entity.JournalEntry
import com.example.journalapp.ui.components.*
import com.example.journalapp.ui.screens.home.HomeViewModel
import com.example.journalapp.ui.screens.home.JournalEntryCard
import com.example.journalapp.ui.theme.*
import io.github.boguszpawlowski.composecalendar.SelectableCalendar
import io.github.boguszpawlowski.composecalendar.day.DayState
import io.github.boguszpawlowski.composecalendar.rememberSelectableCalendarState
import io.github.boguszpawlowski.composecalendar.selection.SelectionMode
import io.github.boguszpawlowski.composecalendar.selection.SelectionState
import java.time.Instant
import java.time.format.TextStyle
import java.util.Locale
import java.time.LocalDate
import java.time.ZoneId

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalendarScreen(
    onBack: () -> Unit,
    onEntryClick: (Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val entries by viewModel.entries.collectAsState(initial = emptyList())
    CalendarContent(
        entries = entries,
        onBack = onBack,
        onEntryClick = onEntryClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalendarContent(
    entries: List<JournalEntry>,
    onBack: () -> Unit,
    onEntryClick: (Long) -> Unit
) {
    val calendarState = rememberSelectableCalendarState(initialSelectionMode = SelectionMode.Single)
    val selectedDate = calendarState.selectionState.selection.firstOrNull() ?: LocalDate.now()
    
    val entriesForSelectedDate = remember(selectedDate, entries) {
        entries.filter { 
            val entryDate = Instant.ofEpochMilli(it.date).atZone(ZoneId.systemDefault()).toLocalDate()
            entryDate == selectedDate
        }
    }

    CloudBackground {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { 
                        Text(
                            "Calendar", 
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
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp)) {
                CloudCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 0.dp
                ) {
                    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                        Box(modifier = Modifier.padding(4.dp)) {
                            SelectableCalendar(
                                calendarState = calendarState,
                                dayContent = { dayState ->
                                    MoodDay(dayState, entries)
                                },
                                monthHeader = { monthState ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(onClick = { monthState.currentMonth = monthState.currentMonth.minusMonths(1) }) {
                                            Icon(Icons.Rounded.ChevronLeft, "Previous", tint = MaterialTheme.colorScheme.onSurface)
                                        }
                                        Text(
                                            text = "${monthState.currentMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${monthState.currentMonth.year}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                        IconButton(onClick = { monthState.currentMonth = monthState.currentMonth.plusMonths(1) }) {
                                            Icon(Icons.Rounded.ChevronRight, "Next", tint = MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                },
                                daysOfWeekHeader = { daysOfWeek ->
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        daysOfWeek.forEach { dayOfWeek ->
                                            Text(
                                                modifier = Modifier.weight(1f),
                                                textAlign = TextAlign.Center,
                                                text = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Reflections for ${selectedDate.dayOfMonth} ${selectedDate.month}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.SemiBold
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        shape = CircleShape
                    ) {
                        Text(
                            entriesForSelectedDate.size.toString(),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                if (entriesForSelectedDate.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "No reflections on this day",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(entriesForSelectedDate) { entry ->
                            JournalEntryCard(
                                entry = entry,
                                onClick = { onEntryClick(entry.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun <T : SelectionState> MoodDay(
    dayState: DayState<T>,
    entries: List<JournalEntry>
) {
    val date = dayState.date
    val isSelected = dayState.selectionState.isDateSelected(date)
    val isToday = date == LocalDate.now()
    
    val entriesForDay = entries.filter { 
        val entryDate = Instant.ofEpochMilli(it.date).atZone(ZoneId.systemDefault()).toLocalDate()
        entryDate == date
    }

    val moodColor = when {
        entriesForDay.isEmpty() -> Color.Transparent
        entriesForDay.any { it.mood == "Happy" || it.mood == "Excited" } -> MoodHappy
        entriesForDay.any { it.mood == "Sad" || it.mood == "Anxious" } -> MoodSad
        entriesForDay.any { it.mood == "Angry" } -> MoodAngry
        else -> MoodNeutral
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    isToday -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f)
                    else -> Color.Transparent
                }
            )
            .clickable {
                dayState.selectionState.onDateSelected(date)
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (dayState.isFromCurrentMonth) {
                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f)
                }
            )
            if (moodColor != Color.Transparent) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .background(moodColor, CircleShape)
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun CalendarScreenPreview() {
    JournalAppTheme {
        CalendarContent(
            entries = listOf(
                JournalEntry(
                    id = 1,
                    title = "Happy Day",
                    content = "Today was a great day!",
                    mood = "Happy",
                    date = System.currentTimeMillis(),
                    emotionTags = "Joy",
                    moodIntensity = 8
                ),
                JournalEntry(
                    id = 2,
                    title = "Sad Day",
                    content = "Feeling a bit down.",
                    mood = "Sad",
                    date = System.currentTimeMillis() - 86400000,
                    emotionTags = "Gloomy",
                    moodIntensity = 4
                )
            ),
            onBack = {},
            onEntryClick = {}
        )
    }
}
