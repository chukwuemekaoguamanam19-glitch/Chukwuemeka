package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.local.DictionaryDao
import com.example.data.local.DictionaryEntry
import com.example.data.local.HistoryDao
import com.example.data.local.ShonaDatabase
import com.example.data.local.ShonaDictionarySeed
import com.example.data.local.TranslationHistoryEntity
import com.example.domain.LanguageDirection
import com.example.domain.TranslationMode
import com.example.domain.TranslationResult
import com.example.domain.TranslationSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class TranslationOutcome(
    val result: TranslationResult?,
    val historyId: Int? = null,
    val errorMessage: String? = null
)

class ShonaRepository(
    private val context: Context,
    private val database: ShonaDatabase = ShonaDatabase.getInstance(context),
    private val geminiService: GeminiTranslationService = GeminiTranslationService()
) {
    private val dictionaryDao: DictionaryDao = database.dictionaryDao()
    private val historyDao: HistoryDao = database.historyDao()
    private val offlineEngine = OfflineTranslationEngine(dictionaryDao)

    suspend fun ensureDictionarySeeded() = withContext(Dispatchers.IO) {
        if (dictionaryDao.getEntryCount() == 0) {
            dictionaryDao.insertAll(ShonaDictionarySeed.entries)
        }
    }

    fun observeCategories(): Flow<List<String>> = dictionaryDao.observeCategories()

    fun searchDictionary(query: String, category: String): Flow<List<DictionaryEntry>> {
        val normalized = ShonaDictionarySeed.normalizeTerm(query)
        return dictionaryDao.searchEntries(normalized, category)
    }

    fun observeFavoriteEntries(): Flow<List<DictionaryEntry>> = dictionaryDao.observeFavoriteEntries()

    fun observeHistory(): Flow<List<TranslationHistoryEntity>> = historyDao.observeHistory()

    fun observeSavedTranslations(): Flow<List<TranslationHistoryEntity>> =
        historyDao.observeSavedTranslations()

    suspend fun toggleDictionaryFavorite(id: Int, currentlyFavorite: Boolean) =
        withContext(Dispatchers.IO) {
            dictionaryDao.setFavorite(id, !currentlyFavorite)
        }

    suspend fun toggleHistorySaved(id: Int, currentlySaved: Boolean) =
        withContext(Dispatchers.IO) {
            historyDao.setSaved(id, !currentlySaved)
        }

    suspend fun deleteHistoryItem(id: Int) = withContext(Dispatchers.IO) {
        historyDao.deleteById(id)
    }

    suspend fun clearUnsavedHistory() = withContext(Dispatchers.IO) {
        historyDao.clearUnsavedHistory()
    }

    fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    suspend fun translate(
        rawText: String,
        direction: LanguageDirection,
        mode: TranslationMode,
        forceAi: Boolean = false
    ): TranslationOutcome = withContext(Dispatchers.IO) {
        ensureDictionarySeeded()
        val trimmed = rawText.trim()
        if (trimmed.isBlank()) {
            return@withContext TranslationOutcome(null, errorMessage = "Enter or speak a phrase to translate.")
        }

        val offlineOutcome = offlineEngine.translateOffline(trimmed, direction)

        // If strictly offline or if we have an exact offline phrase match and AI isn't forced
        if (mode == TranslationMode.OFFLINE_ONLY) {
            val offlineResult = offlineOutcome.result
            return@withContext if (offlineResult != null) {
                val id = saveToHistory(offlineResult)
                TranslationOutcome(result = offlineResult, historyId = id)
            } else {
                TranslationOutcome(
                    result = null,
                    errorMessage = "No match found in the offline dictionary. Switch to Smart mode when online to translate full sentences."
                )
            }
        }

        val online = isNetworkAvailable()
        if (!forceAi && offlineOutcome.isCompleteMatch && offlineOutcome.result != null && trimmed.split(" ").size <= 4) {
            val id = saveToHistory(offlineOutcome.result)
            return@withContext TranslationOutcome(result = offlineOutcome.result, historyId = id)
        }

        if (!online) {
            val fallback = offlineOutcome.result
            return@withContext if (fallback != null) {
                val id = saveToHistory(fallback)
                TranslationOutcome(result = fallback, historyId = id)
            } else {
                TranslationOutcome(
                    result = null,
                    errorMessage = "You are offline and this phrase is not in the local dictionary."
                )
            }
        }

        // Online Smart mode: call Gemini via Firebase AI Logic and enrich with offline dictionary entries
        try {
            val aiResult = geminiService.translateText(trimmed, direction)
            val matchedFromOffline = offlineOutcome.result?.matchedEntries.orEmpty()
            val merged = aiResult.copy(
                source = if (matchedFromOffline.isNotEmpty()) TranslationSource.HYBRID else TranslationSource.GEMINI_AI,
                matchedEntries = matchedFromOffline
            )
            val id = saveToHistory(merged)
            TranslationOutcome(result = merged, historyId = id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val message = e.localizedMessage ?: "AI translation failed."
            val fallback = offlineOutcome.result
            if (fallback != null) {
                TranslationOutcome(
                    result = null,
                    errorMessage = "AI translation unavailable ($message). Showing offline dictionary match.",
                    historyId = saveToHistory(fallback)
                ).let {
                    // Surface both the error notice and offline fallback cleanly
                    TranslationOutcome(result = fallback, historyId = it.historyId, errorMessage = it.errorMessage)
                }
            } else {
                TranslationOutcome(result = null, errorMessage = message)
            }
        }
    }

    suspend fun transcribeAndTranslateAudio(
        audioBytes: ByteArray,
        mimeType: String,
        direction: LanguageDirection
    ): AiVoiceTranslation = withContext(Dispatchers.IO) {
        ensureDictionarySeeded()
        val voiceResult = geminiService.transcribeAndTranslateAudio(audioBytes, mimeType, direction)
        val offlineCheck = offlineEngine.translateOffline(voiceResult.transcribedText, direction)
        val merged = voiceResult.translationResult.copy(
            matchedEntries = offlineCheck.result?.matchedEntries.orEmpty()
        )
        voiceResult.copy(translationResult = merged)
    }

    suspend fun saveTranslationToHistory(result: TranslationResult): Int = withContext(Dispatchers.IO) {
        saveToHistory(result)
    }

    private suspend fun saveToHistory(result: TranslationResult): Int {
        val breakdownArray = JSONArray().apply {
            result.wordBreakdowns.forEach { item ->
                put(
                    JSONObject().apply {
                        put("sourceWord", item.sourceWord)
                        put("meaning", item.meaning)
                        put("partOfSpeech", item.partOfSpeech)
                    }
                )
            }
        }
        val rowId = historyDao.insertHistory(
            TranslationHistoryEntity(
                sourceText = result.sourceText,
                translatedText = result.translatedText,
                sourceLanguage = result.direction.sourceLabel,
                targetLanguage = result.direction.targetLabel,
                pronunciationHint = result.pronunciationHint,
                translationSource = result.source.label,
                breakdownJson = breakdownArray.toString(),
                culturalNote = result.culturalNote
            )
        )
        return rowId.toInt()
    }
}
