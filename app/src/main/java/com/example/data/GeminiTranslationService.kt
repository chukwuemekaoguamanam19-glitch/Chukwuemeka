package com.example.data

import android.util.Log
import com.example.domain.LanguageDirection
import com.example.domain.TranslationResult
import com.example.domain.TranslationSource
import com.example.domain.WordBreakdown
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiTranslation"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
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

data class AiVoiceTranslation(
    val transcribedText: String,
    val translationResult: TranslationResult
)

class GeminiTranslationService {

    private val translationSchema = Schema.obj(
        properties = mapOf(
            "translatedText" to Schema.string(
                description = "Natural, accurate translation into the target language"
            ),
            "pronunciationHint" to Schema.string(
                description = "Easy syllable-by-syllable pronunciation guide for the Shona text"
            ),
            "literalGloss" to Schema.string(
                description = "Literal word-for-word gloss or structural meaning"
            ),
            "culturalNote" to Schema.string(
                description = "Brief grammar, tone, or cultural context note in English"
            ),
            "wordBreakdown" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "sourceWord" to Schema.string(description = "Word or morpheme in source phrase"),
                        "meaning" to Schema.string(description = "English or Shona meaning"),
                        "partOfSpeech" to Schema.string(description = "Part of speech (Noun, Verb, Greeting, etc.)")
                    )
                ),
                description = "Word-by-word breakdown of key words in the input"
            )
        ),
        optionalProperties = listOf("literalGloss", "culturalNote")
    )

    private val voiceTranslationSchema = Schema.obj(
        properties = mapOf(
            "transcribedSource" to Schema.string(
                description = "Exact verbatim transcription of the spoken audio in the source language"
            ),
            "translatedText" to Schema.string(
                description = "Natural, accurate translation into the target language"
            ),
            "pronunciationHint" to Schema.string(
                description = "Syllable-by-syllable pronunciation guide for the Shona phrase"
            ),
            "literalGloss" to Schema.string(
                description = "Literal word-for-word gloss"
            ),
            "culturalNote" to Schema.string(
                description = "Brief grammar or cultural note"
            ),
            "wordBreakdown" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "sourceWord" to Schema.string(),
                        "meaning" to Schema.string(),
                        "partOfSpeech" to Schema.string()
                    )
                )
            )
        ),
        optionalProperties = listOf("literalGloss", "culturalNote")
    )

    private val systemPrompt = content {
        text(
            """
            You are an expert ChiShona (Zimbabwean Shona) and English linguist and translator.
            Translate accurately and naturally, respecting Shona noun classes, subject concords,
            and polite plural/respectful forms (e.g. Makadii, Pamusoroi, Tatenda).
            Always provide a clear syllable-by-syllable pronunciation guide for Shona words
            (e.g. mah-ngwah-NAH-nee) and helpful word-by-word breakdowns.
            """.trimIndent()
        )
    }

    private fun buildConfig(schema: Schema, level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = schema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryTranslationModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(translationSchema, ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackTranslationModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(translationSchema, ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private val primaryVoiceModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(voiceTranslationSchema, ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackVoiceModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(voiceTranslationSchema, ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun translateText(
        sourceText: String,
        direction: LanguageDirection
    ): TranslationResult {
        val instruction = when (direction) {
            LanguageDirection.SHONA_TO_ENGLISH ->
                "Translate this ChiShona text into natural English:\n\"$sourceText\""
            LanguageDirection.ENGLISH_TO_SHONA ->
                "Translate this English text into natural, polite ChiShona:\n\"$sourceText\""
        }

        val jsonString = runWithFallback(
            primary = primaryTranslationModel,
            fallback = fallbackTranslationModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(instruction).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Translation service returned an empty response.")
        }

        val json = JSONObject(jsonString)
        return TranslationResult(
            sourceText = sourceText,
            translatedText = json.getString("translatedText"),
            direction = direction,
            source = TranslationSource.GEMINI_AI,
            pronunciationHint = json.optString("pronunciationHint", ""),
            literalGloss = json.optString("literalGloss", ""),
            culturalNote = json.optString("culturalNote", ""),
            wordBreakdowns = parseBreakdowns(json)
        )
    }

    suspend fun transcribeAndTranslateAudio(
        audioBytes: ByteArray,
        mimeType: String,
        direction: LanguageDirection
    ): AiVoiceTranslation {
        val promptText = when (direction) {
            LanguageDirection.SHONA_TO_ENGLISH ->
                "Listen carefully to this spoken ChiShona audio. Transcribe the exact Shona words into 'transcribedSource' and translate them into natural English in 'translatedText'."
            LanguageDirection.ENGLISH_TO_SHONA ->
                "Listen carefully to this spoken English audio. Transcribe the exact English words into 'transcribedSource' and translate them into natural ChiShona in 'translatedText'."
        }

        val promptContent = content {
            inlineData(audioBytes, mimeType)
            text(promptText)
        }

        val jsonString = runWithFallback(
            primary = primaryVoiceModel,
            fallback = fallbackVoiceModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Voice transcription returned an empty response.")
        }

        val json = JSONObject(jsonString)
        val transcribed = json.getString("transcribedSource")
        val result = TranslationResult(
            sourceText = transcribed,
            translatedText = json.getString("translatedText"),
            direction = direction,
            source = TranslationSource.GEMINI_AI,
            pronunciationHint = json.optString("pronunciationHint", ""),
            literalGloss = json.optString("literalGloss", ""),
            culturalNote = json.optString("culturalNote", ""),
            wordBreakdowns = parseBreakdowns(json)
        )
        return AiVoiceTranslation(transcribedText = transcribed, translationResult = result)
    }

    private fun parseBreakdowns(json: JSONObject): List<WordBreakdown> {
        val array = json.optJSONArray("wordBreakdown") ?: return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                add(
                    WordBreakdown(
                        sourceWord = item.optString("sourceWord", ""),
                        meaning = item.optString("meaning", ""),
                        partOfSpeech = item.optString("partOfSpeech", "")
                    )
                )
            }
        }.filter { it.sourceWord.isNotBlank() }
    }
}
