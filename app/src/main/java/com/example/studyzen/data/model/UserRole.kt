package com.example.studyzen.data.model

enum class UserRole {
    STUDENT,
    FACULTY,
    ADMIN
}

enum class ApprovalStatus {
    PENDING,
    APPROVED,
    REJECTED,
    N_A // Not Applicable (e.g., for Students and Admins)
}
