package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stress_records",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["dateString"]),
        Index(value = ["timestamp"])
    ]
)
data class StressEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String,
    val stressPercentage: Int, // 0 to 100
    val status: String, // Lower Stress Range, Moderate Stress Range, Higher Stress Range
    val examAnxietyScore: Int = 1,
    val academicPressureScore: Int = 1,
    val concentrationScore: Int = 1,
    val sleepQualityScore: Int = 1,
    val mentalExhaustionScore: Int = 1,
    val workloadScore: Int = 1,
    val totalScore: Int = 6, // Sum 6 to 30
    val triggers: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val dateString: String
)
