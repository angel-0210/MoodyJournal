package com.example.journalapp.domain.usecase

import com.example.journalapp.domain.repository.JournalRepository
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AnalyzeEmotionalTrendsUseCase @Inject constructor(
    private val repository: JournalRepository
) {
    operator fun invoke() = repository.getAllEntries().map { entries ->
        val moodCounts = entries.groupBy { it.mood }.mapValues { it.value.size }
        val averageStress = entries.map { it.stressLevel }.average().takeIf { !it.isNaN() } ?: 5.0
        val averageBurnout = entries.map { it.burnoutRisk }.average().takeIf { !it.isNaN() } ?: 0.0
        val sentimentTrend = entries.take(7).map { it.sentimentScore } // Last 7 entries
        
        EmotionalTrends(
            moodDistribution = moodCounts,
            averageStressLevel = averageStress,
            averageBurnoutRisk = averageBurnout,
            recentSentimentTrend = sentimentTrend,
            burnoutAlert = averageBurnout > 7.0 || entries.take(3).any { it.burnoutRisk >= 8 }
        )
    }
}

data class EmotionalTrends(
    val moodDistribution: Map<String, Int>,
    val averageStressLevel: Double,
    val averageBurnoutRisk: Double,
    val recentSentimentTrend: List<Float>,
    val burnoutAlert: Boolean = false
)
