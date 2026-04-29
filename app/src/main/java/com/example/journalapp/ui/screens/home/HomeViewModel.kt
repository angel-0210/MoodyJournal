package com.example.journalapp.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.journalapp.data.local.entity.JournalEntry
import com.example.journalapp.data.preferences.PreferencesManager
import com.example.journalapp.domain.repository.JournalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: JournalRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    val entries = repository.getAllEntries()

    val homeState: StateFlow<HomeUiState> = combine(
        repository.getAllEntries(),
        preferencesManager.name
    ) { allEntries, name ->
        val todayStart = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val todayEntries = allEntries.filter { it.date >= todayStart }
        val recentEntries = allEntries.take(5)

        val dominantMood = if (todayEntries.isNotEmpty()) {
            todayEntries.groupBy { it.mood }.maxByOrNull { it.value.size }?.key ?: "Neutral"
        } else {
            "Neutral"
        }

        HomeUiState(
            userName = name ?: "User",
            recentEntries = recentEntries,
            todayEntryCount = todayEntries.size,
            dominantMood = dominantMood
        )
    }
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )
}

data class HomeUiState(
    val userName: String = "User",
    val recentEntries: List<JournalEntry> = emptyList(),
    val todayEntryCount: Int = 0,
    val dominantMood: String = "Neutral"
)
