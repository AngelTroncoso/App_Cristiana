package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "verses")
data class Verse(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val book: String,
    val chapter: Int,
    val verseNum: Int,
    val text: String,
    val searchText: String, // ASCII normalizado para búsquedas sin tildes
    val isRedLetter: Boolean,
    val context: String,
    val commentary: String, // Comentarios neutrales JFB de dominio público
    val category: String // "Trabajo", "Familia", "Dificultad", "Alegría", "Estudio", etc.
)
