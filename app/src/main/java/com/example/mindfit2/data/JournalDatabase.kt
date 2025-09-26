package com.example.mindfit2.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [JournalEntry::class, MoodEntry::class], version = 2, exportSchema = false)
abstract class JournalDatabase : RoomDatabase() {
    abstract fun journalDao(): JournalDao
    abstract fun moodDao(): MoodDao

    companion object {
        @Volatile private var INSTANCE: JournalDatabase? = null
        fun get(context: Context): JournalDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                JournalDatabase::class.java,
                "journal.db"
            ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
        }
    }
}
