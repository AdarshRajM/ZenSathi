package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val action: String,
    val actorEmail: String,
    val targetEmail: String? = null,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)
