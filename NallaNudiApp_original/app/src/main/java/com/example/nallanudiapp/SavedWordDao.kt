package com.example.nallanudiapp

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface SavedWordDao {

    @Insert
    suspend fun insertSavedWord(
        savedWord: SavedWord
    )

    @Query(
        "SELECT * FROM saved_words WHERE userEmail = :email"
    )
    suspend fun getSavedWords(
        email: String
    ): List<SavedWord>
}