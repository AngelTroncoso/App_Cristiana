package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reading_history")
data class ReadingHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val verseId: Int,
    val timestamp: Long = System.currentTimeMillis()
)
