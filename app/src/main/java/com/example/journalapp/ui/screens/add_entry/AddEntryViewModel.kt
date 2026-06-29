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
import com.example.journalapp.util.AudioRecorder
import com.example.journalapp.util.SpeechToTextParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.Timer
import java.util.TimerTask
import javax.inject.Inject

@HiltViewModel
class AddEntryViewModel @Inject constructor(
    application: Application,
    private val repository: JournalRepository,
    private val geminiService: GeminiService,
    private val audioRecorder: AudioRecorder
) : AndroidViewModel(application) {

    private val speechParser = SpeechToTextParser(application)

    private val _uiState = MutableStateFlow(AddEntryUiState())
    val uiState = _uiState.asStateFlow()

    private val _aiPreview = MutableStateFlow<SentimentResult?>(null)
    val aiPreview = _aiPreview.asStateFlow()

    val speechState = speechParser.state

    private var currentAudioFile: File? = null
    private var durationTimer: Timer? = null
    private var startTime: Long = 0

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
        val audioDir = File(getApplication<Application>().filesDir, "audio")
        if (!audioDir.exists()) audioDir.mkdirs()
        
        val file = File(audioDir, "recording_${System.currentTimeMillis()}.m4a")
        currentAudioFile = file
        
        try {
            audioRecorder.start(file)
            speechParser.startListening()
            
            _uiState.update { it.copy(recordingState = RecordingState.RECORDING) }
            startDurationTimer()
        } catch (e: Exception) {
            _uiState.update { it.copy(error = "Failed to start recording: ${e.message}") }
        }
    }

    fun pauseRecording() {
        audioRecorder.pause()
        _uiState.update { it.copy(recordingState = RecordingState.PAUSED) }
        stopDurationTimer()
    }

    fun resumeRecording() {
        audioRecorder.resume()
        _uiState.update { it.copy(recordingState = RecordingState.RECORDING) }
        startDurationTimer()
    }

    fun stopListening() {
        speechParser.stopListening()
        audioRecorder.stop()
        stopDurationTimer()
        
        _uiState.update { it.copy(recordingState = RecordingState.IDLE) }
        
        // Append spoken text to content when stopped
        val currentSpoken = speechState.value.spokenText
        if (currentSpoken.isNotEmpty()) {
            val newContent = if (_uiState.value.content.isEmpty()) currentSpoken else "${_uiState.value.content} $currentSpoken"
            _uiState.update { it.copy(content = newContent) }
            analyzeContent(newContent)
        }
    }

    private fun startDurationTimer() {
        startTime = System.currentTimeMillis() - _uiState.value.recordingDurationMillis
        durationTimer = Timer()
        durationTimer?.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                _uiState.update { it.copy(recordingDurationMillis = System.currentTimeMillis() - startTime) }
            }
        }, 0, 100)
    }

    private fun stopDurationTimer() {
        durationTimer?.cancel()
        durationTimer = null
    }

    fun cancelRecording() {
        stopListening()
        currentAudioFile?.delete()
        currentAudioFile = null
        _uiState.update { it.copy(recordingDurationMillis = 0) }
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
                intensity = _uiState.value.moodIntensity,
                voiceFilePath = currentAudioFile?.absolutePath,
                audioDuration = _uiState.value.recordingDurationMillis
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
    val recordingState: RecordingState = RecordingState.IDLE,
    val recordingDurationMillis: Long = 0,
    val error: String? = null
)

enum class RecordingState {
    IDLE, RECORDING, PAUSED
}
