package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "study_sessions",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["dateString"]),
        Index(value = ["timestamp"])
    ]
)
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String,
    val subjectName: String,
    val durationMinutes: Int,
    val techniqueUsed: String = "Pomodoro",
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val dateString: String
)
