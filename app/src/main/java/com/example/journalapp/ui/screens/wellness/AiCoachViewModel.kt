package com.example.journalapp.ui.screens.wellness

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.journalapp.ai.AiCoachManager
import com.example.journalapp.ai.AiCoachState
import com.example.journalapp.domain.repository.JournalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AiCoachViewModel @Inject constructor(
    private val aiCoachManager: AiCoachManager,
    private val journalRepository: JournalRepository
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage("Hello! I'm your AI Wellness Coach. How are you feeling today?", false)
    ))
    val messages = _messages.asStateFlow()

    private val _isTyping = MutableStateFlow(false)
    val isTyping = _isTyping.asStateFlow()

    fun sendMessage(text: String) {
        val userMessage = ChatMessage(text, true)
        _messages.update { it + userMessage }
        
        viewModelScope.launch {
            _isTyping.value = true
            val latestEntry = journalRepository.getAllEntries().first().firstOrNull()
            val moodContext = latestEntry?.mood ?: "Neutral"
            
            aiCoachManager.getCoachResponse(text, moodContext).collect { state ->
                when (state) {
                    is AiCoachState.Loading -> {
                        _isTyping.value = true
                    }
                    is AiCoachState.Success -> {
                        _isTyping.value = false
                        _messages.update { it + ChatMessage(state.message, false) }
                    }
                    is AiCoachState.Error -> {
                        _isTyping.value = false
                        _messages.update { it + ChatMessage(state.error, false) }
                    }
                }
            }
        }
    }
}
