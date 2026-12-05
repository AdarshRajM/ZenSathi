package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "topic_explanations",
    foreignKeys = [
        ForeignKey(
            entity = SyllabusTopicEntity::class,
            parentColumns = ["id"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["topicId"])
    ]
)
data class TopicExplanationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val topicId: Int,
    val language: String, // English, Hindi, Hinglish
    val learningLevel: String, // Beginner, Intermediate, Advanced
    val contentJson: String, // Stores the 12-point structured response
    val generatedAt: Long = System.currentTimeMillis()
)
