package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.studyzen.data.model.FlashcardStatus

@Entity(
    tableName = "flashcards",
    foreignKeys = [
        ForeignKey(
            entity = SyllabusTopicEntity::class,
            parentColumns = ["id"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["topicId"])]
)
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val topicId: Int,
    val frontText: String,
    val backText: String,
    val status: FlashcardStatus = FlashcardStatus.NEW
)
