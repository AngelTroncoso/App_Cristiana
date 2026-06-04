package com.example.data

import kotlinx.coroutines.flow.Flow

class BibleRepository(private val bibleDao: BibleDao) {

    val allVerses: Flow<List<Verse>> = bibleDao.getAllVerses()
    val favoriteVerses: Flow<List<Verse>> = bibleDao.getFavoriteVerses()
    val readingHistory: Flow<List<HistoryVerse>> = bibleDao.getReadingHistory()

    suspend fun getVerseById(id: Int): Verse? = bibleDao.getVerseById(id)

    suspend fun searchVerses(query: String): List<Verse> = bibleDao.searchVerses(query)

    suspend fun getChapterVerses(book: String, chapter: Int): List<Verse> = bibleDao.getChapterVerses(book, chapter)

    suspend fun insertVerses(verses: List<Verse>) = bibleDao.insertVerses(verses)

    fun getVersesByCategory(category: String): Flow<List<Verse>> = bibleDao.getVersesByCategory(category)

    suspend fun getRandomRedLetterVerse(): Verse? = bibleDao.getRandomRedLetterVerse()

    suspend fun getRandomRedLetterVerseByCategory(category: String): Verse? = 
        bibleDao.getRandomRedLetterVerseByCategory(category)

    suspend fun isFavorite(verseId: Int): Boolean {
        return bibleDao.getFavorite(verseId) != null
    }

    suspend fun toggleFavorite(verseId: Int) {
        val favorite = bibleDao.getFavorite(verseId)
        if (favorite != null) {
            bibleDao.deleteFavorite(verseId)
        } else {
            bibleDao.insertFavorite(Favorite(verseId = verseId))
        }
    }

    suspend fun addToHistory(verseId: Int) {
        bibleDao.insertHistory(ReadingHistory(verseId = verseId))
    }

    suspend fun clearHistory() {
        bibleDao.clearHistory()
    }
}
