package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey
    val userId: String,
    val dailyStudyGoalMinutes: Int = 120,
    val dailyMeditationGoalMinutes: Int = 15,
    val notificationsEnabled: Boolean = true,
    val darkThemeEnabled: Boolean = false,
    val lastSyncTimestamp: Long = System.currentTimeMillis()
)
