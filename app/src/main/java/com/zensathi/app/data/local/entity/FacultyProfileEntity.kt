package com.example.studyzen.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "faculty_profiles",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["email"],
            childColumns = ["userEmail"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class FacultyProfileEntity(
    @PrimaryKey val userEmail: String,
    val facultyId: String,
    val institution: String,
    val department: String,
    val designation: String,
    val subjectsTaught: String, // comma separated for simplicity
    val contactInfo: String? = null
)
