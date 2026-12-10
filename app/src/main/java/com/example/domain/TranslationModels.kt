package com.example.domain

import com.example.data.local.DictionaryEntry

enum class LanguageDirection(
    val sourceLabel: String,
    val targetLabel: String,
    val speechLocaleTag: String
) {
    SHONA_TO_ENGLISH("ChiShona", "English", "sn-ZW"),
    ENGLISH_TO_SHONA("English", "ChiShona", "en-US");

    fun swapped(): LanguageDirection = when (this) {
        SHONA_TO_ENGLISH -> ENGLISH_TO_SHONA
        ENGLISH_TO_SHONA -> SHONA_TO_ENGLISH
    }
}

enum class TranslationMode {
    SMART_AUTO,
    OFFLINE_ONLY
}

enum class TranslationSource(val label: String) {
    OFFLINE_DICTIONARY("Offline Dictionary"),
    GEMINI_AI("Gemini AI"),
    HYBRID("Offline + AI")
}

data class WordBreakdown(
    val sourceWord: String,
    val meaning: String,
    val partOfSpeech: String
)

data class TranslationResult(
    val sourceText: String,
    val translatedText: String,
    val direction: LanguageDirection,
    val source: TranslationSource,
    val pronunciationHint: String = "",
    val literalGloss: String = "",
    val culturalNote: String = "",
    val wordBreakdowns: List<WordBreakdown> = emptyList(),
    val matchedEntries: List<DictionaryEntry> = emptyList()
)

sealed interface TranslationUiState {
    data object Idle : TranslationUiState
    data object Loading : TranslationUiState
    data class Success(
        val result: TranslationResult,
        val historyId: Int? = null,
        val isSaved: Boolean = false
    ) : TranslationUiState

    data class Error(
        val message: String,
        val offlineFallback: TranslationResult? = null
    ) : TranslationUiState
}

sealed interface VoiceInputState {
    data object Idle : VoiceInputState
    data class Listening(
        val partialText: String = "",
        val rmsLevel: Float = 0f,
        val isAiVoiceFallback: Boolean = false
    ) : VoiceInputState

    data object ProcessingAudio : VoiceInputState
    data class Error(val message: String) : VoiceInputState
}

data class BotAudioAttachment(
    val displayName: String,
    val mimeType: String,
    val bytes: ByteArray,
    val isMusicMode: Boolean = true
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BotAudioAttachment) return false
        return displayName == other.displayName &&
            mimeType == other.mimeType &&
            bytes.contentEquals(other.bytes) &&
            isMusicMode == other.isMusicMode
    }

    override fun hashCode(): Int {
        var result = displayName.hashCode()
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + bytes.contentHashCode()
        result = 31 * result + isMusicMode.hashCode()
        return result
    }
}

data class BotMessage(
    val id: String,
    val isFromUser: Boolean,
    val text: String,
    val attachmentLabel: String? = null,
    val isError: Boolean = false
)

