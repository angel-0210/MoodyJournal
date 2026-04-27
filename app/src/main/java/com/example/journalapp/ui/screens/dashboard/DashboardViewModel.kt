package com.example.journalapp.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.journalapp.data.local.entity.JournalEntry
import com.example.journalapp.domain.repository.JournalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: JournalRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = repository.getAllEntries()
        .map { entries ->
            if (entries.isEmpty()) {
                DashboardUiState.Empty
            } else {
                DashboardUiState.Success(
                    entries = entries,
                    moodDistribution = calculateMoodDistribution(entries),
                    averageStress = entries.map { it.stressLevel }.average().toFloat(),
                    insights = generateInsights(entries)
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DashboardUiState.Loading
        )

    private fun calculateMoodDistribution(entries: List<JournalEntry>): Map<String, Float> {
        val total = entries.size.toFloat()
        return entries.groupBy { it.mood }
            .mapValues { it.value.size / total * 100f }
    }

    private fun generateInsights(entries: List<JournalEntry>): List<String> {
        val insights = mutableListOf<String>()
        val recentEntries = entries.take(5)
        
        val avgStress = recentEntries.map { it.stressLevel }.average()
        if (avgStress > 7) {
            insights.add("Your stress levels have been high recently. Consider some guided meditation.")
        } else if (avgStress < 4) {
            insights.add("You've been feeling quite relaxed! Keep up whatever you're doing.")
        }

        val dominantMood = recentEntries.groupBy { it.mood }.maxByOrNull { it.value.size }?.key
        dominantMood?.let {
            insights.add("Your dominant mood lately has been $it.")
        }

        return insights
    }
}

sealed interface DashboardUiState {
    object Loading : DashboardUiState
    object Empty : DashboardUiState
    data class Success(
        val entries: List<JournalEntry>,
        val moodDistribution: Map<String, Float>,
        val averageStress: Float,
        val insights: List<String>
    ) : DashboardUiState
}
