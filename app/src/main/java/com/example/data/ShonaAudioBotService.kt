package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "ShonaAudioBot"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

sealed interface BotStreamEvent {
    data class Chunk(val accumulatedText: String) : BotStreamEvent
    data class Completed(val fullText: String) : BotStreamEvent
}

class ShonaAudioBotService {

    private val botSystemInstruction = content {
        text(
            """
            You are ShonaBridge AI, a warm, knowledgeable ChiShona language, audio, and Zimbabwean music translator bot.
            Your specialties:
            1. Listening to uploaded or recorded ChiShona speech, voice notes, and Shona music (mbira, sungura, zimdancehall, jit, chimurenga, Shona gospel).
            2. Transcribing Shona lyrics or spoken dialogue accurately, then translating them verse-by-verse or line-by-line into natural English.
            3. Explaining proverbs (tsumo), idioms, cultural metaphors, tone, and rhythm in Shona songs and conversations.
            4. Helping users learn pronunciation syllable-by-syllable.
            Keep responses clearly structured with headings or bullet points when translating songs or audio.
            """.trimIndent()
        )
    }

    private fun createBotModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = botSystemInstruction
        )

    private val primaryBotModel by lazy {
        createBotModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackBotModel by lazy {
        createBotModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryBotModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary bot model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary bot model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackBotModel) }
    }

    fun sendMessageStream(
        history: List<Content>,
        promptText: String,
        audioBytes: ByteArray? = null,
        audioMimeType: String? = null
    ): Flow<BotStreamEvent> = flow {
        val userContent = content("user") {
            if (audioBytes != null && !audioMimeType.isNullOrBlank()) {
                inlineData(audioBytes, audioMimeType)
            }
            text(promptText)
        }

        val fullText = runWithFallback { model ->
            val chat = model.startChat(history = history)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(BotStreamEvent.Chunk(accumulated.toString()))
                }
            }
            accumulated.toString()
        }

        if (fullText.isBlank()) {
            throw IllegalStateException("AI Bot returned an empty response.")
        }
        emit(BotStreamEvent.Completed(fullText))
    }
}
