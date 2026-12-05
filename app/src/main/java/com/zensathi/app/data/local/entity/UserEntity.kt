package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.studyzen.data.model.ApprovalStatus
import com.example.studyzen.data.model.UserRole

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val passwordHash: String,
    val name: String,
    val role: UserRole,
    val approvalStatus: ApprovalStatus = ApprovalStatus.N_A
)
