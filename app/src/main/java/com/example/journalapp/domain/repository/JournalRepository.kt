package com.example.journalapp.domain.repository

import com.example.journalapp.data.local.entity.JournalEntry
import kotlinx.coroutines.flow.Flow

interface JournalRepository {
    fun getAllEntries(): Flow<List<JournalEntry>>
    suspend fun getEntryById(id: Long): JournalEntry?
    suspend fun insertEntry(entry: JournalEntry)
    suspend fun updateEntry(entry: JournalEntry)
    suspend fun deleteEntry(entry: JournalEntry)
    fun searchEntries(query: String): Flow<List<JournalEntry>>
    suspend fun analyzeAndSaveEntry(
        title: String,
        content: String,
        userMood: String,
        intensity: Int,
        voiceFilePath: String? = null,
        audioDuration: Long = 0
    )
    fun scheduleAiAnalysis(entryId: Long)
}
