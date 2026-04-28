package com.example.journalapp.ui.screens.add_entry

import android.app.Application
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.journalapp.data.local.entity.JournalEntry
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
    private val repository: JournalRepository
) : AndroidViewModel(application) {

    private val speechParser = SpeechToTextParser(application)

    private val _uiState = MutableStateFlow(AddEntryUiState())
    val uiState = _uiState.asStateFlow()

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
            _uiState.update {
                it.copy(content = if (it.content.isEmpty()) currentSpoken else "${it.content} $currentSpoken")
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
    val error: String? = null
)
