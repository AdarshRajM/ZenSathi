package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "study_materials",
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
        Index(value = ["course", "semester"]),
        Index(value = ["subject"])
    ]
)
data class StudyMaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val course: String,
    val department: String,
    val semester: String,
    val subject: String,
    val unit: String,
    val topic: String,
    val academicYear: String,
    val uploadDate: Long = System.currentTimeMillis(),
    val facultyEmail: String,
    val fileType: String, // PDF, PPTX, DOCX, LINK, etc.
    val fileUrl: String, // Simulated backend URL
    val isPublished: Boolean = false,
    val downloadCount: Int = 0
)
