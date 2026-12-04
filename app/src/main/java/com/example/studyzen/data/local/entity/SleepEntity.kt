package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sleep_records",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["dateString"])
    ]
)
data class SleepEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String,
    val hoursSlept: Float,
    val qualityRating: Int,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val dateString: String
)
