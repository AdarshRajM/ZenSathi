package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "moods",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["dateString"]),
        Index(value = ["timestamp"])
    ]
)
data class MoodEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String,
    val moodType: String, // Happy, Good, Neutral, Anxious, Sad, Overwhelmed
    val rating: Int, // 1 to 5
    val stressLevel: Int = 5, // 1 to 10
    val energyLevel: Int = 5, // 1 to 10
    val reason: String = "", // Reason for mood
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val dateString: String = "2026-12-01"
)
