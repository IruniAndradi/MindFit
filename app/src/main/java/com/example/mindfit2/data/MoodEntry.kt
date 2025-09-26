package com.example.mindfit2.data

import androidx.room.Entity

@Entity(tableName = "mood_entries", primaryKeys = ["year", "month", "day"])
data class MoodEntry(
    val year: Int,
    val month: Int, // 0-based to match Calendar.MONTH
    val day: Int,
    val emoji: String
)
