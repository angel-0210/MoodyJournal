package com.example.journalapp.ai

import com.example.journalapp.data.remote.ai.GeminiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiCoachManager @Inject constructor(
    private val geminiService: GeminiService
) {
    fun getCoachResponse(userMessage: String, moodContext: String): Flow<AiCoachState> = flow {
        emit(AiCoachState.Loading)
        try {
            val prompt = """
                You are a supportive and empathetic AI Wellness Coach. 
                The user is currently feeling $moodContext.
                User says: "$userMessage"
                
                Provide a short (2-3 sentences), encouraging, and mindful response that helps them process their feelings.
                Focus on emotional intelligence and validation.
            """.trimIndent()
            
            // Re-using analyzeSentiment's model for now, but we could add a dedicated chat method
            val response = geminiService.generateResponse(prompt)
            emit(AiCoachState.Success(response))
        } catch (e: Exception) {
            emit(AiCoachState.Error(e.message ?: "I'm here for you, but I'm having trouble connecting right now."))
        }
    }
}

sealed class AiCoachState {
    object Loading : AiCoachState()
    data class Success(val message: String) : AiCoachState()
    data class Error(val error: String) : AiCoachState()
}
