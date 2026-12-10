package com.example.data

import com.example.data.local.DictionaryDao
import com.example.data.local.DictionaryEntry
import com.example.data.local.ShonaDictionarySeed
import com.example.domain.LanguageDirection
import com.example.domain.TranslationResult
import com.example.domain.TranslationSource
import com.example.domain.WordBreakdown

data class OfflineMatchOutcome(
    val result: TranslationResult?,
    val isCompleteMatch: Boolean
)

class OfflineTranslationEngine(
    private val dictionaryDao: DictionaryDao
) {
    suspend fun translateOffline(
        rawInput: String,
        direction: LanguageDirection
    ): OfflineMatchOutcome {
        val normalized = ShonaDictionarySeed.normalizeTerm(rawInput)
        if (normalized.isBlank()) {
            return OfflineMatchOutcome(null, false)
        }

        // 1. Check exact full-phrase match first
        val exactMatch = when (direction) {
            LanguageDirection.SHONA_TO_ENGLISH -> dictionaryDao.findExactShona(normalized)
            LanguageDirection.ENGLISH_TO_SHONA -> dictionaryDao.findExactEnglish(normalized)
        }

        if (exactMatch != null) {
            val translated = when (direction) {
                LanguageDirection.SHONA_TO_ENGLISH -> exactMatch.english
                LanguageDirection.ENGLISH_TO_SHONA -> exactMatch.shona
            }
            return OfflineMatchOutcome(
                result = TranslationResult(
                    sourceText = rawInput.trim(),
                    translatedText = translated,
                    direction = direction,
                    source = TranslationSource.OFFLINE_DICTIONARY,
                    pronunciationHint = exactMatch.pronunciation,
                    literalGloss = if (exactMatch.exampleShona.isNotBlank()) {
                        "${exactMatch.exampleShona} — ${exactMatch.exampleEnglish}"
                    } else "",
                    culturalNote = exactMatch.culturalNote,
                    wordBreakdowns = listOf(
                        WordBreakdown(
                            sourceWord = when (direction) {
                                LanguageDirection.SHONA_TO_ENGLISH -> exactMatch.shona
                                LanguageDirection.ENGLISH_TO_SHONA -> exactMatch.english
                            },
                            meaning = translated,
                            partOfSpeech = exactMatch.partOfSpeech
                        )
                    ),
                    matchedEntries = listOf(exactMatch)
                ),
                isCompleteMatch = true
            )
        }

        // 2. Greedy n-gram & prefix-aware word-by-word lookup across offline dictionary
        val allEntries = dictionaryDao.getAllEntriesOnce()
        val lookupMap = buildMap<String, DictionaryEntry> {
            for (entry in allEntries) {
                val key = when (direction) {
                    LanguageDirection.SHONA_TO_ENGLISH -> entry.shonaNormalized
                    LanguageDirection.ENGLISH_TO_SHONA -> entry.englishNormalized
                }
                putIfAbsent(key, entry)
            }
        }

        val tokens = normalized.split(" ").filter { it.isNotBlank() }
        if (tokens.isEmpty()) return OfflineMatchOutcome(null, false)

        val matchedWords = mutableListOf<String>()
        val breakdowns = mutableListOf<WordBreakdown>()
        val matchedEntries = mutableListOf<DictionaryEntry>()
        val pronunciations = mutableListOf<String>()
        var matchedTokenCount = 0

        var index = 0
        while (index < tokens.size) {
            var foundMatch = false
            val maxWindow = minOf(5, tokens.size - index)
            for (window in maxWindow downTo 1) {
                val phrase = tokens.subList(index, index + window).joinToString(" ")
                val directEntry = lookupMap[phrase]
                    ?: if (window == 1 && direction == LanguageDirection.SHONA_TO_ENGLISH) {
                        resolveShonaAffixMatch(phrase, lookupMap)
                    } else null

                if (directEntry != null) {
                    val targetWord = when (direction) {
                        LanguageDirection.SHONA_TO_ENGLISH -> directEntry.english
                        LanguageDirection.ENGLISH_TO_SHONA -> directEntry.shona
                    }
                    val affixNote = if (lookupMap[phrase] == null && direction == LanguageDirection.SHONA_TO_ENGLISH) {
                        resolvePrefixMeaning(phrase, directEntry.shonaNormalized)
                    } else ""

                    val renderedPart = if (affixNote.isNotBlank()) "$affixNote $targetWord" else targetWord
                    matchedWords.add(renderedPart)
                    breakdowns.add(
                        WordBreakdown(
                            sourceWord = phrase,
                            meaning = renderedPart,
                            partOfSpeech = directEntry.partOfSpeech
                        )
                    )
                    if (matchedEntries.none { it.id == directEntry.id }) {
                        matchedEntries.add(directEntry)
                    }
                    if (directEntry.pronunciation.isNotBlank()) {
                        pronunciations.add(directEntry.pronunciation)
                    }
                    matchedTokenCount += window
                    index += window
                    foundMatch = true
                    break
                }
            }

            if (!foundMatch) {
                val unmatched = tokens[index]
                matchedWords.add(unmatched)
                breakdowns.add(
                    WordBreakdown(
                        sourceWord = unmatched,
                        meaning = "(not in offline dictionary)",
                        partOfSpeech = "Unknown"
                    )
                )
                index += 1
            }
        }

        if (matchedEntries.isEmpty()) {
            val related = dictionaryDao.findRelatedEntries(tokens.first(), limit = 4)
            return OfflineMatchOutcome(
                result = if (related.isNotEmpty()) {
                    TranslationResult(
                        sourceText = rawInput.trim(),
                        translatedText = related.joinToString("; ") {
                            if (direction == LanguageDirection.SHONA_TO_ENGLISH) {
                                "${it.shona} → ${it.english}"
                            } else {
                                "${it.english} → ${it.shona}"
                            }
                        },
                        direction = direction,
                        source = TranslationSource.OFFLINE_DICTIONARY,
                        culturalNote = "Closest partial matches found in the offline dictionary.",
                        matchedEntries = related
                    )
                } else null,
                isCompleteMatch = false
            )
        }

        val allMatched = matchedTokenCount == tokens.size
        return OfflineMatchOutcome(
            result = TranslationResult(
                sourceText = rawInput.trim(),
                translatedText = matchedWords.joinToString(" "),
                direction = direction,
                source = TranslationSource.OFFLINE_DICTIONARY,
                pronunciationHint = pronunciations.joinToString(" · "),
                culturalNote = if (allMatched) {
                    "Translated offline using the built-in ShonaBridge dictionary."
                } else {
                    "Partial offline word-by-word match ($matchedTokenCount/${tokens.size} words found). Connect online for full grammar translation."
                },
                wordBreakdowns = breakdowns,
                matchedEntries = matchedEntries
            ),
            isCompleteMatch = allMatched
        )
    }

    private fun resolveShonaAffixMatch(
        token: String,
        lookupMap: Map<String, DictionaryEntry>
    ): DictionaryEntry? {
        val prefixes = listOf("ne", "na", "ku", "mu", "pa", "ma", "va", "chi", "zvi", "wa", "ndi", "ndiri")
        for (prefix in prefixes) {
            if (token.startsWith(prefix) && token.length > prefix.length + 2) {
                val stem = token.removePrefix(prefix)
                lookupMap[stem]?.let { return it }
            }
        }
        return null
    }

    private fun resolvePrefixMeaning(token: String, stem: String): String {
        val prefix = token.removeSuffix(stem)
        return when (prefix) {
            "ne", "na" -> "and / with"
            "ku" -> "to / at"
            "mu" -> "in"
            "pa" -> "at / on"
            else -> ""
        }
    }
}
