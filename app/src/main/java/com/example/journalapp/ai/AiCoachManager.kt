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
            // In a real implementation, we'd add a specialized method to GeminiService
            // For now, we'll use a placeholder or expand GeminiService later
            val response = "I hear that you're feeling $moodContext. It's completely valid to feel this way. How can I support you today?"
            emit(AiCoachState.Success(response))
        } catch (e: Exception) {
            emit(AiCoachState.Error(e.message ?: "Unknown error"))
        }
    }
}

sealed class AiCoachState {
    object Loading : AiCoachState()
    data class Success(val message: String) : AiCoachState()
    data class Error(val error: String) : AiCoachState()
}
