package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "syllabus_topics",
    foreignKeys = [
        ForeignKey(
            entity = SyllabusEntity::class,
            parentColumns = ["id"],
            childColumns = ["syllabusId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["syllabusId"])
    ]
)
data class SyllabusTopicEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val syllabusId: Int,
    val unitNumber: Int,
    val unitName: String,
    val topicName: String,
    val subtopics: String, // Comma separated
    val isBookmarked: Boolean = false,
    val isCompleted: Boolean = false
)
