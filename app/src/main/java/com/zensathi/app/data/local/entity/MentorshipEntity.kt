package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "mentorships",
    primaryKeys = ["studentEmail", "facultyEmail"],
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["email"],
            childColumns = ["studentEmail"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["email"],
            childColumns = ["facultyEmail"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["facultyEmail"])
    ]
)
data class MentorshipEntity(
    val studentEmail: String,
    val facultyEmail: String,
    val consentGranted: Boolean = false,
    val assignedAt: Long = System.currentTimeMillis()
)
