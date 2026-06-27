package com.example.journalapp.data.remote.ai

import com.example.journalapp.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.RequestOptions
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiService @Inject constructor(
    private val json: Json
) {

    private val generativeModel by lazy {
        GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = BuildConfig.GEMINI_API_KEY,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
            },
            systemInstruction = content {
                text("""
                    You are a professional Mental Wellness AI specializing in journal analysis. 
                    Your goal is to provide deep emotional insights, detect signs of burnout, and offer actionable wellness suggestions.
                    Always respond with a valid JSON object. Be precise with the sentiment score (0.0 to 1.0) and burnout risk (1 to 10).
                """.trimIndent())
            },
            requestOptions = RequestOptions(apiVersion = "v1beta")
        )
    }

    private val chatModel by lazy {
        GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = BuildConfig.GEMINI_API_KEY,
            systemInstruction = content {
                text("""
                    You are a supportive and empathetic AI Wellness Coach. 
                    Provide encouraging, mindful, and short responses (under 3 sentences). 
                    Speak directly to the user as a human-like companion. 
                    If the user expresses severe distress or self-harm, gently provide resources like the National Suicide Prevention Lifeline.
                    Do NOT respond in JSON format.
                """.trimIndent())
            },
            requestOptions = RequestOptions(apiVersion = "v1beta")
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
            - mood (String: "Happy", "Sad", "Anxious", "Neutral", "Angry", "Inspired", "Grateful")
            - stressLevel (Integer from 1 to 10)
            - suggestions (List of strings with 2-3 wellness suggestions)
            - tags (List of strings representing key emotions or topics)
            - summary (A concise 1-sentence summary of the entry)
            - sentimentScore (Float from 0.0 to 1.0, where 1.0 is most positive)
            - burnoutRisk (Integer from 1 to 10 based on signs of exhaustion or overwork)

            Journal Entry:
            START_ENTRY
            $text
            END_ENTRY
        """.trimIndent()

        try {
            val response = generativeModel.generateContent(prompt)
            val jsonResponse = response.text ?: "{}"
            
            // Robust JSON extraction
            val cleanedJson = when {
                jsonResponse.contains("```json") -> {
                    jsonResponse.substringAfter("```json").substringBeforeLast("```").trim()
                }
                jsonResponse.contains("```") -> {
                    jsonResponse.substringAfter("```").substringBeforeLast("```").trim()
                }
                jsonResponse.contains("{") && jsonResponse.contains("}") -> {
                    jsonResponse.substring(jsonResponse.indexOf("{"), jsonResponse.lastIndexOf("}") + 1).trim()
                }
                else -> jsonResponse.trim()
            }

            val result = if (cleanedJson.isBlank()) SentimentResult() else {
                json.decodeFromString<SentimentResult>(cleanedJson)
            }
            
            val validMoods = listOf("Happy", "Sad", "Anxious", "Neutral", "Angry")
            val normalizedMood = result.mood.trim().replaceFirstChar { it.uppercase() }
            
            result.copy(
                mood = if (normalizedMood in validMoods) normalizedMood else "Neutral",
                stressLevel = result.stressLevel.coerceIn(1, 10)
            )
        } catch (e: Throwable) {
            if (e is CancellationException) throw e
            
            val friendlyError = when {
                e.message?.contains("NOT_FOUND") == true || e.message?.contains("404") == true -> 
                    "AI service configuration error (Model not found). Your entry is saved."
                e is SerializationException || e.message?.contains("MissingFieldException") == true -> 
                    "AI service temporarily unavailable (Parsing Error). Your entry is saved."
                else -> "AI analysis is currently unavailable. Your entry is saved."
            }
            SentimentResult(
                mood = "Error",
                stressLevel = 0,
                suggestions = listOf(friendlyError),
                tags = emptyList()
            )
        }
    }

    suspend fun generateResponse(prompt: String): String = withContext(Dispatchers.IO) {
        if (BuildConfig.GEMINI_API_KEY.isBlank() || BuildConfig.GEMINI_API_KEY == "TODO") {
            return@withContext "I'm here to listen, but I need an API key to provide personalized guidance."
        }
        try {
            val response = chatModel.generateContent(prompt)
            val responseText = response.text ?: return@withContext "I'm not sure how to respond to that, but I'm here for you."
            
            // If the model still returns JSON (due to system instruction or other bias), parse it
            if (responseText.trim().startsWith("{") && responseText.contains("\"response\"")) {
                try {
                    val jsonElement = json.parseToJsonElement(responseText)
                    val extracted = jsonElement.jsonObject["response"]?.jsonPrimitive?.content
                    if (extracted != null) return@withContext extracted
                } catch (e: Exception) {
                    // Fallback to original text if parsing fails
                }
            }
            
            responseText
        } catch (e: Exception) {
            "I'm here for you, even if I'm having a bit of trouble connecting right now."
        }
    }
}

@Serializable
data class SentimentResult(
    val mood: String = "Neutral",
    val stressLevel: Int = 5,
    val suggestions: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val summary: String = "",
    val sentimentScore: Float = 0.5f,
    val burnoutRisk: Int = 0 // 1-10
)
