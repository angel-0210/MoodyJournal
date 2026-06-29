package com.example.journalapp.data.remote.ai.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.example.journalapp.data.local.dao.JournalDao
import com.example.journalapp.data.remote.ai.GeminiService
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class AiAnalysisWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val journalDao: JournalDao,
    private val geminiService: GeminiService
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val entryId = inputData.getLong(KEY_ENTRY_ID, -1L)
        if (entryId == -1L) return@withContext Result.failure()

        val entry = journalDao.getEntryById(entryId) ?: return@withContext Result.failure()

        // Skip if already analyzed by a successful foreground call
        if (entry.isAiAnalyzed) return@withContext Result.success()

        try {
            val result = geminiService.analyzeSentiment(entry.content)
            
            if (result.mood == "Error") {
                // If it's a transient error, retry
                if (runAttemptCount < 3) {
                    return@withContext Result.retry()
                }
            }

            val updatedEntry = entry.copy(
                mood = if (result.mood != "Error" && result.mood.isNotEmpty()) result.mood else entry.mood,
                stressLevel = if (result.stressLevel > 0) result.stressLevel else entry.stressLevel,
                aiSuggestions = if (result.suggestions.isNotEmpty()) result.suggestions.joinToString("\n") else entry.aiSuggestions,
                aiSummary = result.summary,
                sentimentScore = result.sentimentScore,
                burnoutRisk = result.burnoutRisk,
                emotionTags = if (result.tags.isNotEmpty()) result.tags.joinToString(",") else entry.emotionTags,
                isAiAnalyzed = result.mood != "Error"
            )
            
            journalDao.updateEntry(updatedEntry)
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }

    companion object {
        const val KEY_ENTRY_ID = "entry_id"
    }
}
