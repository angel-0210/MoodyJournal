package com.example.journalapp.domain.usecase

import com.example.journalapp.domain.repository.JournalRepository
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AnalyzeEmotionalTrendsUseCase @Inject constructor(
    private val repository: JournalRepository
) {
    operator fun invoke() = repository.getAllEntries().map { entries ->
        val moodCounts = entries.groupBy { it.mood }.mapValues { it.value.size }
        val averageStress = entries.map { it.stressLevel }.average()
        val sentimentTrend = entries.take(7).map { it.sentimentScore } // Last 7 entries
        
        EmotionalTrends(
            moodDistribution = moodCounts,
            averageStressLevel = averageStress,
            recentSentimentTrend = sentimentTrend
        )
    }
}

data class EmotionalTrends(
    val moodDistribution: Map<String, Int>,
    val averageStressLevel: Double,
    val recentSentimentTrend: List<Float>
)
