package com.editing.ai.data.gemini

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.editing.ai.data.ChatMessage
import com.editing.ai.data.MessageRole
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Minimal client for the Google Gemini `generateContent` endpoint.
 *
 * Documentation: https://ai.google.dev/api/generate-content
 */
class GeminiClient(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()
) {

    fun generateContent(
        apiKey: String,
        model: String,
        prompt: String,
        history: List<ChatMessage> = emptyList()
    ): Result<String> {
        if (apiKey.isBlank()) {
            return Result.failure(IllegalArgumentException("API key is empty"))
        }

        val contents = buildList {
            history.forEach { add(it.toGeminiContent()) }
            add(ChatMessage(role = MessageRole.USER, text = prompt).toGeminiContent())
        }

        val payload = Gson().toJson(GeminiRequest(model = model, contents = contents))

        val request = Request.Builder()
            .url("$BASE_URL/v1beta/models/$model:generateContent")
            .header("x-goog-api-key", apiKey)
            .post(JSON.toRequestBody(payload))
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string()
                if (!response.isSuccessful || body.isNullOrBlank()) {
                    return Result.failure(
                        IOException("Gemini request failed (${response.code}): $body")
                    )
                }
                Result.success(parseResponse(body))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseResponse(body: String): String {
        val root = JsonParser.parseString(body)?.asJsonObject
            ?: throw IOException("Malformed response from Gemini")

        val promptFeedback = root.getAsJsonObject("promptFeedback")
        promptFeedback?.get("blockReason")?.takeIf { it.asString.isNotBlank() }
            ?.let { reason -> throw IOException("Prompt was blocked: $reason") }

        val candidate = root.getAsJsonArray("candidates")?.firstOrNull()?.asJsonObject
            ?: throw IOException("No candidates in Gemini response")

        val parts = candidate.getAsJsonObject("content")?.getAsJsonArray("parts")
            ?: throw IOException("Empty content in Gemini response")

        return parts.firstOrNull()?.asJsonObject?.get("text")?.asString
            ?: throw IOException("No text in Gemini response")
    }

    private fun ChatMessage.toGeminiContent(): GeminiContent =
        GeminiContent(
            role = if (role == MessageRole.USER) "user" else "model",
            parts = listOf(GeminiPart(text))
        )

    private companion object {
        const val BASE_URL = "https://generativelanguage.googleapis.com"
        val JSON = "application/json; charset=utf-8".toMediaType()
    }
}

private data class GeminiRequest(
    val model: String,
    val contents: List<GeminiContent>
)

private data class GeminiContent(
    val role: String,
    val parts: List<GeminiPart>
)

private data class GeminiPart(
    val text: String
)
