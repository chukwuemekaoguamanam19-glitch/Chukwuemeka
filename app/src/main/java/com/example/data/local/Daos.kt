package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DictionaryDao {
    @Query("SELECT COUNT(*) FROM dictionary_entries")
    suspend fun getEntryCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<DictionaryEntry>)

    @Query("SELECT * FROM dictionary_entries ORDER BY shona ASC")
    fun observeAllEntries(): Flow<List<DictionaryEntry>>

    @Query("SELECT * FROM dictionary_entries WHERE isFavorite = 1 ORDER BY shona ASC")
    fun observeFavoriteEntries(): Flow<List<DictionaryEntry>>

    @Query("SELECT DISTINCT category FROM dictionary_entries ORDER BY category ASC")
    fun observeCategories(): Flow<List<String>>

    @Query(
        """
        SELECT * FROM dictionary_entries
        WHERE (:category = 'All' OR category = :category)
          AND (
            :query = ''
            OR shonaNormalized LIKE '%' || :query || '%'
            OR englishNormalized LIKE '%' || :query || '%'
            OR culturalNote LIKE '%' || :query || '%'
          )
        ORDER BY
          CASE
            WHEN shonaNormalized = :query OR englishNormalized = :query THEN 0
            WHEN shonaNormalized LIKE :query || '%' OR englishNormalized LIKE :query || '%' THEN 1
            ELSE 2
          END,
          shona ASC
        """
    )
    fun searchEntries(query: String, category: String): Flow<List<DictionaryEntry>>

    @Query(
        """
        SELECT * FROM dictionary_entries
        WHERE shonaNormalized = :normalized
        LIMIT 1
        """
    )
    suspend fun findExactShona(normalized: String): DictionaryEntry?

    @Query(
        """
        SELECT * FROM dictionary_entries
        WHERE englishNormalized = :normalized
        LIMIT 1
        """
    )
    suspend fun findExactEnglish(normalized: String): DictionaryEntry?

    @Query(
        """
        SELECT * FROM dictionary_entries
        WHERE shonaNormalized LIKE '%' || :normalized || '%'
           OR englishNormalized LIKE '%' || :normalized || '%'
        ORDER BY LENGTH(shonaNormalized) ASC
        LIMIT :limit
        """
    )
    suspend fun findRelatedEntries(normalized: String, limit: Int = 8): List<DictionaryEntry>

    @Query("SELECT * FROM dictionary_entries")
    suspend fun getAllEntriesOnce(): List<DictionaryEntry>

    @Query("UPDATE dictionary_entries SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Int, isFavorite: Boolean)
}

@Dao
interface HistoryDao {
    @Query("SELECT * FROM translation_history ORDER BY timestamp DESC LIMIT 100")
    fun observeHistory(): Flow<List<TranslationHistoryEntity>>

    @Query("SELECT * FROM translation_history WHERE isSaved = 1 ORDER BY timestamp DESC")
    fun observeSavedTranslations(): Flow<List<TranslationHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(record: TranslationHistoryEntity): Long

    @Query("UPDATE translation_history SET isSaved = :isSaved WHERE id = :id")
    suspend fun setSaved(id: Int, isSaved: Boolean)

    @Query("DELETE FROM translation_history WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM translation_history WHERE isSaved = 0")
    suspend fun clearUnsavedHistory()
}
