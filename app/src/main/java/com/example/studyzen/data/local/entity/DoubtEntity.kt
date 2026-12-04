package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "doubts",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["email"],
            childColumns = ["studentEmail"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["studentEmail"])
    ]
)
data class DoubtEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentEmail: String,
    val question: String,
    val inputMode: String = "TEXT", // TEXT, IMAGE, PDF, VOICE, CODE
    val attachmentUrl: String? = null,
    val codeSnippet: String? = null,
    val language: String = "English", // English, Hindi, Hinglish
    val level: String = "Intermediate", // Beginner, Intermediate, Advanced
    val solutionOverview: String,
    val stepByStepExplanation: String,
    val sourceReference: String? = null,
    val similarQuestion: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
