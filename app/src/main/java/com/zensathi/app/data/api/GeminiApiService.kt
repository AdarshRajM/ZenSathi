package com.example.studyzen.data.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * Service Result wrapper for Gemini API operations.
 */
sealed class GeminiResult {
    data class Success(val responseText: String) : GeminiResult()
    data class SafetyEmergency(val emergencyText: String) : GeminiResult()
    data class Error(val message: String) : GeminiResult()
}

/**
 * Secure API Client communicating with Google Gemini API.
 */
class GeminiApiService {

    companion object {
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent"

        private const val SYSTEM_PROMPT = """You are CalmBot, an empathetic, friendly, and practical AI study wellness assistant for students during exam weeks. 
Your goal is to help students manage exam stress, organize study subjects, recommend breathing exercises, suggest sleep routines, and provide warm motivation.
Keep your responses warm, concise, and structured with clear bullet points.
DISCLAIMER: You are an AI study wellness assistant and not a medical doctor or mental health professional."""

        private val DISTRESS_KEYWORDS = listOf(
            "suicide", "kill myself", "end my life", "self harm", "want to die", "cut myself", "cannot go on living"
        )

        private const val EMERGENCY_HELPLINE_TEXT = """🆘 EMERGENCY SUPPORT HELPLINES 🆘

I hear how much pain you are in, and I want you to be safe. Please know you do not have to carry this alone. 

Immediate Free & Confidential Helplines:
• 📞 988 Suicide & Crisis Lifeline: Call or text 988 (Available 24/7)
• 📞 AASRA Helpline: Call +91 9820466726
• 💬 Crisis Text Line: Text HOME to 741741
• 📞 Vandrevala Foundation: Call +91 9999 666 555

Please reach out to one of these services right now, or contact a trusted friend, family member, or teacher who can support you."""
    }

    suspend fun generateResponse(prompt: String, apiKey: String): GeminiResult = withContext(Dispatchers.IO) {
        val lowerPrompt = prompt.lowercase()

        // 1. Safety Filter Interceptor
        if (DISTRESS_KEYWORDS.any { lowerPrompt.contains(it) }) {
            return@withContext GeminiResult.SafetyEmergency(EMERGENCY_HELPLINE_TEXT)
        }

        if (apiKey.isBlank()) {
            return@withContext GeminiResult.Error(
                "API Key is not configured. Please add an API key in CalmBot settings."
            )
        }

        // Support OpenAI API Key (sk-...)
        if (apiKey.startsWith("sk-")) {
            return@withContext generateOpenAiResponse(prompt, apiKey)
        }

        try {
            val urlString = "$BASE_URL?key=$apiKey"
            val url = URL(urlString)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
                connectTimeout = 12000
                readTimeout = 12000
            }

            // Build Gemini REST Payload
            val fullPromptText = "$SYSTEM_PROMPT\n\nStudent Query: $prompt"

            val jsonTextPart = JSONObject().put("text", fullPromptText)
            val jsonPartsArray = JSONArray().put(jsonTextPart)
            val jsonContentObject = JSONObject().put("parts", jsonPartsArray)
            val jsonContentsArray = JSONArray().put(jsonContentObject)
            val payload = JSONObject().put("contents", jsonContentsArray)

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val responseStr = reader.use { it.readText() }

                val responseJson = JSONObject(responseStr)
                val candidates = responseJson.optJSONArray("candidates")
                val firstCandidate = candidates?.optJSONObject(0)
                val content = firstCandidate?.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                val firstPart = parts?.optJSONObject(0)
                val replyText = firstPart?.optString("text", "") ?: ""

                if (replyText.isNotBlank()) {
                    GeminiResult.Success(replyText.trim())
                } else {
                    GeminiResult.Error("Received an empty response from CalmBot AI.")
                }
            } else {
                val errorReader = connection.errorStream?.let { BufferedReader(InputStreamReader(it)) }
                val errorStr = errorReader?.use { it.readText() } ?: ""
                GeminiResult.Error("API Error ($responseCode): ${parseErrorMessage(errorStr)}")
            }
        } catch (e: Exception) {
            GeminiResult.Error("Connection Error: ${e.localizedMessage ?: "Unable to reach Gemini AI service."}")
        }
    }

    private fun parseErrorMessage(errorJsonStr: String): String {
        return try {
            val json = JSONObject(errorJsonStr)
            val errorObj = json.optJSONObject("error")
            errorObj?.optString("message", "API Request failed") ?: "API Request failed"
        } catch (_: Exception) {
            "API Request failed. Please check network connection and API key."
        }
    }

    private fun generateOpenAiResponse(prompt: String, apiKey: String): GeminiResult {
        try {
            val url = URL("https://api.openai.com/v1/chat/completions")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $apiKey")
                doOutput = true
                connectTimeout = 15000
                readTimeout = 15000
            }

            val messagesArray = JSONArray()
                .put(JSONObject().put("role", "system").put("content", SYSTEM_PROMPT))
                .put(JSONObject().put("role", "user").put("content", prompt))

            val payload = JSONObject()
                .put("model", "gpt-4o-mini")
                .put("messages", messagesArray)

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val responseStr = reader.use { it.readText() }

                val responseJson = JSONObject(responseStr)
                val choices = responseJson.optJSONArray("choices")
                val firstChoice = choices?.optJSONObject(0)
                val messageObj = firstChoice?.optJSONObject("message")
                val replyText = messageObj?.optString("content", "") ?: ""

                if (replyText.isNotBlank()) {
                    return GeminiResult.Success(replyText.trim())
                } else {
                    return GeminiResult.Error("Received an empty response from OpenAI.")
                }
            } else {
                val errorReader = connection.errorStream?.let { BufferedReader(InputStreamReader(it)) }
                val errorStr = errorReader?.use { it.readText() } ?: ""
                return GeminiResult.Error("OpenAI API Error ($responseCode): ${parseErrorMessage(errorStr)}")
            }
        } catch (e: Exception) {
            return GeminiResult.Error("OpenAI Connection Error: ${e.localizedMessage ?: "Unable to reach OpenAI."}")
        }
    }
}
