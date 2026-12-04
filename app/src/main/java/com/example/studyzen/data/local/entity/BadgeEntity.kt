package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "badges",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["email"],
            childColumns = ["userEmail"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userEmail"]),
        Index(value = ["userEmail", "badgeCode"], unique = true)
    ]
)
data class BadgeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val badgeCode: String,
    val title: String,
    val description: String,
    val icon: String,
    val earnedAt: Long = System.currentTimeMillis()
)
