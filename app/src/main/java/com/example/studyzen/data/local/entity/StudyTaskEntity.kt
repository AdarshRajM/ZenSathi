package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "study_tasks",
    foreignKeys = [
        ForeignKey(
            entity = StudyPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["planId"]),
        Index(value = ["scheduledDate"])
    ]
)
data class StudyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val planId: Int,
    val title: String,
    val subjectName: String,
    val topicName: String,
    val scheduledDate: Long, // Start of the day timestamp
    val startTime: String, // e.g., "09:00 AM"
    val endTime: String, // e.g., "10:30 AM"
    val durationMinutes: Int,
    val isCompleted: Boolean = false,
    val isMissed: Boolean = false,
    val isRevision: Boolean = false,
    val difficulty: String = "Normal" // Easy, Normal, Hard
)
