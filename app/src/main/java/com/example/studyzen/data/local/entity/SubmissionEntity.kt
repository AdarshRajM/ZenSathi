package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.studyzen.data.model.SubmissionStatus

@Entity(
    tableName = "submissions",
    foreignKeys = [
        ForeignKey(
            entity = AssignmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["assignmentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["email"],
            childColumns = ["studentEmail"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["assignmentId"]),
        Index(value = ["studentEmail"]),
        Index(value = ["assignmentId", "studentEmail"], unique = true)
    ]
)
data class SubmissionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val assignmentId: Int,
    val studentEmail: String,
    val submittedAt: Long? = null,
    val fileUrl: String? = null,
    val answersJson: String? = null,
    val marksObtained: Int? = null,
    val feedback: String? = null,
    val status: SubmissionStatus = SubmissionStatus.PENDING
)
