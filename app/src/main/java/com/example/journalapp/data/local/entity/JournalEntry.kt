package com.example.journalapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: Long = System.currentTimeMillis(),
    val title: String,
    val content: String,
    val voiceFilePath: String? = null,
    val mood: String, // e.g., "Happy", "Sad", "Neutral"
    val moodIntensity: Int, // 1-10
    val stressLevel: Int = 5,
    val aiSuggestions: String = "",
    val aiSummary: String = "",
    val sentimentScore: Float = 0f,
    val burnoutRisk: Int = 0,
    val isFavorite: Boolean = false,
    val audioDuration: Long = 0, // Duration in milliseconds
    val isAiAnalyzed: Boolean = false,
    val attachmentsJson: String = "[]", // List of attachment paths or metadata
    val emotionTags: String, // Comma-separated or JSON
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
