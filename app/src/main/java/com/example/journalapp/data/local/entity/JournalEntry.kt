package com.example.journalapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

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
    val emotionTags: String, // Comma-separated or JSON
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
