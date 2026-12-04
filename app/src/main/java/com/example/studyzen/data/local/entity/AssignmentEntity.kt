package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.studyzen.data.model.AssessmentType

@Entity(
    tableName = "assignments",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["email"],
            childColumns = ["facultyEmail"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["facultyEmail"]),
        Index(value = ["course", "semester"])
    ]
)
data class AssignmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val subject: String,
    val unit: String,
    val course: String,
    val semester: String,
    val dueDate: Long,
    val totalMarks: Int,
    val type: AssessmentType,
    val facultyEmail: String,
    val referenceFileUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
