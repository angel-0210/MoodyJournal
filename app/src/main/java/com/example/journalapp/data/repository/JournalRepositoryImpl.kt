package com.example.journalapp.data.repository

import com.example.journalapp.data.local.dao.JournalDao
import com.example.journalapp.data.local.entity.JournalEntry
import com.example.journalapp.data.remote.ai.GeminiService
import com.example.journalapp.data.remote.ai.SentimentResult
import com.example.journalapp.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JournalRepositoryImpl @Inject constructor(
    private val journalDao: JournalDao,
    private val geminiService: GeminiService
) : JournalRepository {
    override fun getAllEntries(): Flow<List<JournalEntry>> = journalDao.getAllEntries()

    override suspend fun getEntryById(id: Long): JournalEntry? = journalDao.getEntryById(id)

    override suspend fun insertEntry(entry: JournalEntry) = journalDao.insertEntry(entry)

    override suspend fun updateEntry(entry: JournalEntry) = journalDao.updateEntry(entry)

    override suspend fun deleteEntry(entry: JournalEntry) = journalDao.deleteEntry(entry)

    override fun searchEntries(query: String): Flow<List<JournalEntry>> = journalDao.searchEntries(query)

    override suspend fun analyzeAndSaveEntry(title: String, content: String, userMood: String, intensity: Int) {
        val aiResult = geminiService.analyzeSentiment(content)
        val entry = JournalEntry(
            title = title,
            content = content,
            mood = if (aiResult.mood != "Error" && aiResult.mood != "Unknown") aiResult.mood else userMood,
            moodIntensity = intensity,
            stressLevel = aiResult.stressLevel,
            aiSuggestions = aiResult.suggestions.joinToString("\n"),
            emotionTags = aiResult.tags.joinToString(",")
        )
        journalDao.insertEntry(entry)
    }
}
