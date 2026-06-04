package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BibleDao {

    // --- Verses ---
    @Query("SELECT * FROM verses ORDER BY book ASC, chapter ASC, verseNum ASC")
    fun getAllVerses(): Flow<List<Verse>>

    @Query("SELECT * FROM verses WHERE id = :id LIMIT 1")
    suspend fun getVerseById(id: Int): Verse?

    @Query("""
        SELECT * FROM verses 
        WHERE searchText LIKE '%' || :query || '%' 
        OR text LIKE '%' || :query || '%'
        OR book LIKE '%' || :query || '%'
    """)
    suspend fun searchVerses(query: String): List<Verse>

    @Query("SELECT * FROM verses WHERE category = :category")
    fun getVersesByCategory(category: String): Flow<List<Verse>>

    @Query("SELECT * FROM verses WHERE book = :book AND chapter = :chapter ORDER BY verseNum ASC")
    suspend fun getChapterVerses(book: String, chapter: Int): List<Verse>

    @Query("SELECT * FROM verses WHERE isRedLetter = 1 ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomRedLetterVerse(): Verse?

    @Query("SELECT * FROM verses WHERE isRedLetter = 1 AND category = :category ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomRedLetterVerseByCategory(category: String): Verse?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerses(verses: List<Verse>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerse(verse: Verse)

    // --- Favorites ---
    @Query("SELECT * FROM favorites WHERE verseId = :verseId LIMIT 1")
    suspend fun getFavorite(verseId: Int): Favorite?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: Favorite)

    @Query("DELETE FROM favorites WHERE verseId = :verseId")
    suspend fun deleteFavorite(verseId: Int)

    @Query("""
        SELECT v.* FROM verses v
        INNER JOIN favorites f ON v.id = f.verseId
        ORDER BY f.timestamp DESC
    """)
    fun getFavoriteVerses(): Flow<List<Verse>>

    // --- History ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: ReadingHistory)

    @Query("""
        SELECT h.id as historyId, h.timestamp, v.* FROM reading_history h
        INNER JOIN verses v ON h.verseId = v.id
        ORDER BY h.timestamp DESC
    """)
    fun getReadingHistory(): Flow<List<HistoryVerse>>

    @Query("DELETE FROM reading_history")
    suspend fun clearHistory()
}

// Projection class for Reading History Join
data class HistoryVerse(
    val historyId: Int,
    val timestamp: Long,
    val id: Int,
    val book: String,
    val chapter: Int,
    val verseNum: Int,
    val text: String,
    val searchText: String,
    val isRedLetter: Boolean,
    val context: String,
    val commentary: String,
    val category: String
)
