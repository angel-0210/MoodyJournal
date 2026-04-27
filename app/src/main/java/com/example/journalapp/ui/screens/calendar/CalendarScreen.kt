package com.example.journalapp.ui.screens.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.journalapp.data.local.entity.JournalEntry
import com.example.journalapp.ui.screens.home.HomeViewModel
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import io.github.boguszpawlowski.composecalendar.SelectableCalendar
import io.github.boguszpawlowski.composecalendar.day.DayState
import io.github.boguszpawlowski.composecalendar.rememberSelectableCalendarState
import io.github.boguszpawlowski.composecalendar.selection.DynamicSelectionState
import io.github.boguszpawlowski.composecalendar.selection.SelectionMode
import io.github.boguszpawlowski.composecalendar.selection.SelectionState
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onBack: () -> Unit,
    onEntryClick: (Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val entries by viewModel.entries.collectAsState(initial = emptyList())
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    
    val entriesForSelectedDate = remember(selectedDate, entries) {
        entries.filter { 
            val entryDate = LocalDate.ofInstant(java.util.Date(it.date).toInstant(), java.time.ZoneId.systemDefault())
            entryDate == selectedDate
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mood Calendar", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        val calendarState = rememberSelectableCalendarState(
            initialSelectionMode = SelectionMode.Single
        )
        val selectedDate = calendarState.selectionState.selection.firstOrNull() ?: LocalDate.now()
        
        val entriesForSelectedDate = remember(selectedDate, entries) {
            entries.filter { 
                val entryDate = LocalDate.ofInstant(java.util.Date(it.date).toInstant(), java.time.ZoneId.systemDefault())
                entryDate == selectedDate
            }
        }

        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            SelectableCalendar(
                calendarState = calendarState,
                dayContent = { dayState ->
                    MoodDay(dayState, entries)
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Entries for $selectedDate",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            if (entriesForSelectedDate.isEmpty()) {
                Text("No entries for this day", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(entriesForSelectedDate) { entry ->
                        com.example.journalapp.ui.screens.home.JournalEntryCard(
                            entry = entry,
                            onClick = { onEntryClick(entry.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun <T : SelectionState> MoodDay(
    dayState: DayState<T>,
    entries: List<JournalEntry>
) {
    val date = dayState.date
    val entriesForDay = entries.filter { 
        val entryDate = LocalDate.ofInstant(Date(it.date).toInstant(), ZoneId.systemDefault())
        entryDate == date
    }

    val moodColor = when {
        entriesForDay.isEmpty() -> Color.Transparent
        entriesForDay.any { it.mood == "Happy" || it.mood == "Excited" } -> Color.Green
        entriesForDay.any { it.mood == "Sad" || it.mood == "Anxious" } -> Color.Blue
        entriesForDay.any { it.mood == "Angry" } -> Color.Red
        else -> Color.Gray
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = if (dayState.isFromCurrentMonth) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )
            if (moodColor != Color.Transparent) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(moodColor, CircleShape)
                )
            }
        }
    }
}
