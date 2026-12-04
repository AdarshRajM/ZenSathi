package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "doubt_followups",
    foreignKeys = [
        ForeignKey(
            entity = DoubtEntity::class,
            parentColumns = ["id"],
            childColumns = ["doubtId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["doubtId"])
    ]
)
data class DoubtFollowupEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val doubtId: Int,
    val sender: String, // STUDENT or AI
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
