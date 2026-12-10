package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "dictionary_entries",
    indices = [
        Index(value = ["shonaNormalized"]),
        Index(value = ["englishNormalized"]),
        Index(value = ["category"])
    ]
)
data class DictionaryEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val shona: String,
    val shonaNormalized: String,
    val english: String,
    val englishNormalized: String,
    val partOfSpeech: String,
    val category: String,
    val pronunciation: String,
    val exampleShona: String,
    val exampleEnglish: String,
    val culturalNote: String,
    val isFavorite: Boolean = false
)

@Entity(tableName = "translation_history")
data class TranslationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sourceText: String,
    val translatedText: String,
    val sourceLanguage: String,
    val targetLanguage: String,
    val pronunciationHint: String,
    val translationSource: String,
    val breakdownJson: String = "",
    val culturalNote: String = "",
    val isSaved: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
