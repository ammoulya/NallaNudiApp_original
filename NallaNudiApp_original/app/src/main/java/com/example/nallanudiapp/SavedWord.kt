package com.example.nallanudiapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_words")

data class SavedWord(

    @PrimaryKey(autoGenerate = true)

    val id: Int = 0,

    val userEmail: String,

    val word: String,

    val meaning: String
)