package com.example.journalapp.util

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SpeechToTextParser(private val context: Context) : RecognitionListener {
    private var recognizer: SpeechRecognizer? = null

    private val _state = MutableStateFlow(SpeechState())
    val state = _state.asStateFlow()

    fun startListening() {
        _state.update { it.copy(spokenText = "", isSpeaking = true, error = null) }

        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _state.update { it.copy(isSpeaking = false, error = "Speech recognition not available") }
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }

        recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(this@SpeechToTextParser)
            startListening(intent)
        }
    }

    fun stopListening() {
        recognizer?.stopListening()
        _state.update { it.copy(isSpeaking = false) }
    }

    fun release() {
        recognizer?.destroy()
        recognizer = null
    }

    override fun onPartialResults(partialResults: Bundle?) {
        val data = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        _state.update { it.copy(spokenText = data?.getOrNull(0) ?: "") }
    }

    override fun onResults(results: Bundle?) {
        val data = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        _state.update { it.copy(spokenText = data?.getOrNull(0) ?: "", isSpeaking = false) }
    }

    override fun onError(error: Int) {
        val errorMessage = when (error) {
            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
            SpeechRecognizer.ERROR_CLIENT -> "Client side error"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
            SpeechRecognizer.ERROR_NETWORK -> "Network error"
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
            SpeechRecognizer.ERROR_NO_MATCH -> "No match"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "RecognitionService busy"
            SpeechRecognizer.ERROR_SERVER -> "Error from server"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech input"
            else -> "Unknown error"
        }
        _state.update { it.copy(isSpeaking = false, error = errorMessage) }
    }

    override fun onReadyForSpeech(params: Bundle?) {}
    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() {
        _state.update { it.copy(isSpeaking = false) }
    }
    override fun onEvent(eventType: Int, params: Bundle?) {}
}

data class SpeechState(
    val spokenText: String = "",
    val isSpeaking: Boolean = false,
    val error: String? = null
)
