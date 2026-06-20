package com.example.journalapp.ui.screens.add_entry

import android.app.Application
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.journalapp.data.local.entity.JournalEntry
import com.example.journalapp.data.remote.ai.GeminiService
import com.example.journalapp.data.remote.ai.SentimentResult
import com.example.journalapp.domain.repository.JournalRepository
import com.example.journalapp.util.SpeechToTextParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddEntryViewModel @Inject constructor(
    application: Application,
    private val repository: JournalRepository,
    private val geminiService: GeminiService
) : AndroidViewModel(application) {

    private val speechParser = SpeechToTextParser(application)

    private val _uiState = MutableStateFlow(AddEntryUiState())
    val uiState = _uiState.asStateFlow()

    private val _aiPreview = MutableStateFlow<SentimentResult?>(null)
    val aiPreview = _aiPreview.asStateFlow()

    val speechState = speechParser.state

    fun onTitleChange(newTitle: String) {
        _uiState.update { it.copy(title = newTitle) }
    }

    fun onContentChange(newContent: String) {
        _uiState.update { it.copy(content = newContent) }
    }

    fun onMoodChange(newMood: String) {
        _uiState.update { it.copy(mood = newMood) }
    }

    fun onIntensityChange(newIntensity: Int) {
        _uiState.update { it.copy(moodIntensity = newIntensity) }
    }

    fun startListening() {
        speechParser.startListening()
    }

    fun stopListening() {
        speechParser.stopListening()
        // Append spoken text to content when stopped
        val currentSpoken = speechState.value.spokenText
        if (currentSpoken.isNotEmpty()) {
            val newContent = if (_uiState.value.content.isEmpty()) currentSpoken else "${_uiState.value.content} $currentSpoken"
            _uiState.update { it.copy(content = newContent) }
            analyzeContent(newContent)
        }
    }

    private fun analyzeContent(content: String) {
        if (content.isBlank()) return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isAiAnalyzing = true) }
            try {
                val result = geminiService.analyzeSentiment(content)
                _aiPreview.value = result
                // Auto-update mood if AI is confident
                if (result.mood != "Error") {
                    _uiState.update { it.copy(mood = result.mood) }
                }
            } catch (e: Exception) {
                // Ignore errors for preview
            } finally {
                _uiState.update { it.copy(isAiAnalyzing = false) }
            }
        }
    }

    fun saveEntry(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.analyzeAndSaveEntry(
                title = _uiState.value.title.ifBlank { "Untitled" },
                content = _uiState.value.content,
                userMood = _uiState.value.mood,
                intensity = _uiState.value.moodIntensity
            )
            _uiState.update { it.copy(isLoading = false) }
            onSuccess()
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechParser.release()
    }
}

data class AddEntryUiState(
    val title: String = "",
    val content: String = "",
    val mood: String = "Neutral",
    val moodIntensity: Int = 5,
    val isLoading: Boolean = false,
    val isAiAnalyzing: Boolean = false,
    val error: String? = null
)
