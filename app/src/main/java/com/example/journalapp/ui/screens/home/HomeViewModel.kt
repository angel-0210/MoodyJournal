package com.example.journalapp.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.journalapp.data.local.entity.JournalEntry
import com.example.journalapp.data.preferences.PreferencesManager
import com.example.journalapp.domain.repository.JournalRepository
import com.example.journalapp.domain.usecase.AnalyzeEmotionalTrendsUseCase
import com.example.journalapp.domain.usecase.EmotionalTrends
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: JournalRepository,
    private val preferencesManager: PreferencesManager,
    private val analyzeEmotionalTrendsUseCase: AnalyzeEmotionalTrendsUseCase
) : ViewModel() {

    val entries = repository.getAllEntries()

    val homeState: StateFlow<HomeUiState> = combine(
        repository.getAllEntries(),
        preferencesManager.name,
        analyzeEmotionalTrendsUseCase()
    ) { allEntries, name, trends ->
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
            dominantMood = dominantMood,
            trends = trends,
            isLoading = false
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
    val dominantMood: String = "Neutral",
    val trends: EmotionalTrends? = null,
    val isLoading: Boolean = true
)
