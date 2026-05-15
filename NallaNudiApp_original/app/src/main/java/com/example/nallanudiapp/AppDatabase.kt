package com.example.nallanudiapp

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [User::class, Word::class, SavedWord::class],
    version = 3,
    exportSchema = false
)

abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun wordDao(): WordDao
    abstract fun savedWordDao(): SavedWordDao
}