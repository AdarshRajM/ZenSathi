package com.example.studyzen.util

object FileSecurityUtil {
    private const val MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024 // 10 MB limit
    private val ALLOWED_EXTENSIONS = listOf("pdf", "docx", "txt", "png", "jpg", "jpeg")

    fun validateFile(fileName: String, sizeInBytes: Long): ValidationResult {
        val extension = fileName.substringAfterLast('.', "").lowercase()
        if (extension !in ALLOWED_EXTENSIONS) {
            return ValidationResult.Invalid("Invalid file format '.$extension'. Allowed formats: PDF, DOCX, TXT, PNG, JPG.")
        }
        if (sizeInBytes > MAX_FILE_SIZE_BYTES) {
            val sizeMb = sizeInBytes.toDouble() / (1024 * 1024)
            return ValidationResult.Invalid("File size exceeds 10MB limit (Selected: ${"%.1f".format(sizeMb)}MB).")
        }
        return ValidationResult.Valid
    }

    sealed class ValidationResult {
        object Valid : ValidationResult()
        data class Invalid(val reason: String) : ValidationResult()
    }
}
