package com.example.mindfit2.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MoodDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: MoodEntry)

    @Query("SELECT * FROM mood_entries WHERE year = :year AND month = :month")
    suspend fun getMonth(year: Int, month: Int): List<MoodEntry>
}
