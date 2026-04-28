package com.example.journalapp.ui.screens.calendar

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.journalapp.data.local.entity.JournalEntry
import com.example.journalapp.ui.screens.home.HomeViewModel
import com.example.journalapp.ui.screens.home.JournalEntryCard
import com.example.journalapp.ui.theme.MoodHappy
import com.example.journalapp.ui.theme.MoodSad
import com.example.journalapp.ui.theme.MoodAngry
import com.example.journalapp.ui.theme.MoodNeutral
import io.github.boguszpawlowski.composecalendar.SelectableCalendar
import io.github.boguszpawlowski.composecalendar.day.DayState
import io.github.boguszpawlowski.composecalendar.rememberSelectableCalendarState
import io.github.boguszpawlowski.composecalendar.selection.SelectionMode
import io.github.boguszpawlowski.composecalendar.selection.SelectionState
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onBack: () -> Unit,
    onEntryClick: (Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val entries by viewModel.entries.collectAsState(initial = emptyList())
    val calendarState = rememberSelectableCalendarState(initialSelectionMode = SelectionMode.Single)
    val selectedDate = calendarState.selectionState.selection.firstOrNull() ?: LocalDate.now()
    
    val entriesForSelectedDate = remember(selectedDate, entries) {
        entries.filter { 
            val entryDate = LocalDate.ofInstant(Date(it.date).toInstant(), ZoneId.systemDefault())
            entryDate == selectedDate
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mood Calendar", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(padding)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Box(modifier = Modifier.padding(8.dp)) {
                        SelectableCalendar(
                            calendarState = calendarState,
                            dayContent = { dayState ->
                                MoodDay(dayState, entries)
                            }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Entries for ${selectedDate.dayOfMonth} ${selectedDate.month}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                        Text(entriesForSelectedDate.size.toString())
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                if (entriesForSelectedDate.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "No entries recorded on this day",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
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

@Composable
fun <T : SelectionState> MoodDay(
    dayState: DayState<T>,
    entries: List<JournalEntry>
) {
    val date = dayState.date
    val isSelected = dayState.selectionState.isDateSelected(date)
    val entriesForDay = entries.filter { 
        val entryDate = LocalDate.ofInstant(Date(it.date).toInstant(), ZoneId.systemDefault())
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
            .clip(CircleShape)
            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (dayState.isFromCurrentMonth) {
                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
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
