package com.example.journalapp.data.remote.ai

import com.example.journalapp.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.RequestOptions
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiService @Inject constructor() {

    private val generativeModel by lazy {
        GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = BuildConfig.GEMINI_API_KEY,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
            },
            systemInstruction = content {
                text("You are a helpful assistant that analyzes journal entries. You always respond with valid JSON objects matching the requested schema.")
            },
            requestOptions = RequestOptions(apiVersion = "v1")
        )
    }

    suspend fun analyzeSentiment(text: String): SentimentResult = withContext(Dispatchers.IO) {
        if (BuildConfig.GEMINI_API_KEY.isBlank() || BuildConfig.GEMINI_API_KEY == "TODO") {
            return@withContext SentimentResult(
                mood = "Neutral",
                stressLevel = 5,
                suggestions = listOf("Please set your Gemini API key in local.properties for AI insights"),
                tags = listOf("Mindful", "Reflection")
            )
        }

        val prompt = """
            Analyze the following journal entry for sentiment and emotional tone.
            Return a JSON object with the following fields:
            - mood (String: "Happy", "Sad", "Anxious", "Neutral", "Angry", "Excited")
            - stressLevel (Integer from 1 to 10)
            - suggestions (List of strings with 2-3 wellness suggestions)
            - tags (List of strings representing key emotions or topics)

            Journal Entry:
            "$text"
        """.trimIndent()

        try {
            val response = generativeModel.generateContent(prompt)
            val jsonResponse = response.text ?: "{}"
            val jsonObject = JSONObject(jsonResponse)

            val aiMood = jsonObject.optString("mood", "Neutral")
            val validMoods = listOf("Happy", "Sad", "Anxious", "Neutral", "Angry", "Excited")

            SentimentResult(
                mood = if (aiMood in validMoods) aiMood else "Neutral",
                stressLevel = jsonObject.optInt("stressLevel", 5).coerceIn(1, 10),
                suggestions = mutableListOf<String>().apply {
                    val arr = jsonObject.optJSONArray("suggestions")
                    if (arr != null) {
                        for (i in 0 until arr.length()) add(arr.getString(i))
                    }
                },
                tags = mutableListOf<String>().apply {
                    val arr = jsonObject.optJSONArray("tags")
                    if (arr != null) {
                        for (i in 0 until arr.length()) add(arr.getString(i))
                    }
                }
            )
        } catch (e: Throwable) {
            val errorMessage = when {
                e is SerializationException -> "API response format error: ${e.message}"
                e.message?.contains("MissingFieldException") == true -> "AI service temporarily unavailable (Parsing Error)"
                else -> e.message ?: "Unknown error"
            }
            SentimentResult(
                mood = "Error",
                stressLevel = 0,
                suggestions = listOf("Failed to analyze sentiment: $errorMessage"),
                tags = emptyList()
            )
        }
    }
}

data class SentimentResult(
    val mood: String,
    val stressLevel: Int,
    val suggestions: List<String>,
    val tags: List<String>
)
