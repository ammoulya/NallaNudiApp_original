package com.example.nallanudiapp

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface WordDao {

    @Insert
    suspend fun insertWord(
        word: Word
    )

    @Query("SELECT * FROM words")
    suspend fun getAllWords(): List<Word>
}