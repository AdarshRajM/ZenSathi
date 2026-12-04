package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "meditation_history",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["timestamp"])
    ]
)
data class MeditationHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String,
    val sessionTitle: String,
    val durationMinutes: Int,
    val type: String = "Mindfulness",
    val timestamp: Long = System.currentTimeMillis(),
    val dateString: String
)
