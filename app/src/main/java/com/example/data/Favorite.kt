package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class Favorite(
    @PrimaryKey val verseId: Int,
    val timestamp: Long = System.currentTimeMillis()
)
