package com.example.journalapp.data.repository

import androidx.work.*
import com.example.journalapp.data.local.dao.JournalDao
import com.example.journalapp.data.local.entity.JournalEntry
import com.example.journalapp.data.remote.ai.GeminiService
import com.example.journalapp.data.remote.ai.worker.AiAnalysisWorker
import com.example.journalapp.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JournalRepositoryImpl @Inject constructor(
    private val journalDao: JournalDao,
    private val geminiService: GeminiService,
    private val workManager: WorkManager
) : JournalRepository {
    override fun getAllEntries(): Flow<List<JournalEntry>> = journalDao.getAllEntries()

    override suspend fun getEntryById(id: Long): JournalEntry? = journalDao.getEntryById(id)

    override suspend fun insertEntry(entry: JournalEntry) = journalDao.insertEntry(entry)

    override suspend fun updateEntry(entry: JournalEntry) = journalDao.updateEntry(entry)

    override suspend fun deleteEntry(entry: JournalEntry) = journalDao.deleteEntry(entry)

    override fun searchEntries(query: String): Flow<List<JournalEntry>> = journalDao.searchEntries(query)

    override suspend fun analyzeAndSaveEntry(
        title: String,
        content: String,
        userMood: String,
        intensity: Int,
        voiceFilePath: String?,
        audioDuration: Long
    ) {
        val aiResult = geminiService.analyzeSentiment(content)
        val entry = JournalEntry(
            title = title,
            content = content,
            voiceFilePath = voiceFilePath,
            audioDuration = audioDuration,
            mood = if (aiResult.mood != "Error" && aiResult.mood.isNotEmpty()) aiResult.mood else userMood,
            moodIntensity = intensity,
            stressLevel = if (aiResult.stressLevel > 0) aiResult.stressLevel else 5,
            aiSuggestions = if (aiResult.suggestions.isNotEmpty()) aiResult.suggestions.joinToString("\n") else "",
            aiSummary = aiResult.summary,
            sentimentScore = aiResult.sentimentScore,
            burnoutRisk = aiResult.burnoutRisk,
            emotionTags = if (aiResult.tags.isNotEmpty()) aiResult.tags.joinToString(",") else "",
            isAiAnalyzed = aiResult.mood != "Error"
        )
        val id = journalDao.insertEntry(entry)
        
        if (aiResult.mood == "Error") {
            scheduleAiAnalysis(id)
        }
    }

    override fun scheduleAiAnalysis(entryId: Long) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<AiAnalysisWorker>()
            .setConstraints(constraints)
            .setInputData(workDataOf(AiAnalysisWorker.KEY_ENTRY_ID to entryId))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, java.util.concurrent.TimeUnit.MINUTES)
            .build()

        workManager.enqueueUniqueWork(
            "ai_analysis_$entryId",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }
}
