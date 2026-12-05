package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exams",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["examDateTimestamp"])
    ]
)
data class ExamEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String,
    val subject: String,
    val topic: String = "",
    val examDateTimestamp: Long,
    val examDateString: String,
    val timeString: String = "14:00",
    val prepProgressPercentage: Int = 50,
    val targetGrade: String = "A",
    val notes: String = "",
    val accentColorHex: String = "#E91E63",
    val isCompleted: Boolean = false
)
