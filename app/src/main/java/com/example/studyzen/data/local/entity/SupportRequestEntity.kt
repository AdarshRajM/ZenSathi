package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.studyzen.data.model.SupportStatus
import com.example.studyzen.data.model.SupportCategory
import com.example.studyzen.data.model.SupportFacultyStatus

@Entity(
    tableName = "support_requests",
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
    ]
)
data class SupportRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentEmail: String,
    val facultyEmail: String,
    val status: SupportStatus,
    val category: SupportCategory,
    val preferredCommunication: String, // "In-Person", "Video Call", "Chat"
    val appointmentSlot: String,
    val requestMessage: String,
    val facultyNotes: String = "",
    val facultyStatus: SupportFacultyStatus = SupportFacultyStatus.PENDING,
    val requestedAt: Long = System.currentTimeMillis()
)
