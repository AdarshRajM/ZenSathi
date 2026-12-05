package com.example.studyzen.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.studyzen.data.local.entity.StudyMaterialEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyMaterialDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterial(material: StudyMaterialEntity)

    @Update
    suspend fun updateMaterial(material: StudyMaterialEntity)

    @Query("DELETE FROM study_materials WHERE id = :id")
    suspend fun deleteMaterialById(id: Int)

    @Query("SELECT * FROM study_materials WHERE facultyEmail = :facultyEmail ORDER BY uploadDate DESC")
    fun getMaterialsByFaculty(facultyEmail: String): Flow<List<StudyMaterialEntity>>

    @Query("UPDATE study_materials SET isPublished = :isPublished WHERE id = :id")
    suspend fun updatePublishStatus(id: Int, isPublished: Boolean)

    @Query("UPDATE study_materials SET downloadCount = downloadCount + 1 WHERE id = :id")
    suspend fun incrementDownloadCount(id: Int)

    // For students to view published materials relevant to their course
    @Query("SELECT * FROM study_materials WHERE isPublished = 1 AND course = :course AND semester = :semester ORDER BY uploadDate DESC")
    fun getPublishedMaterialsForStudent(course: String, semester: String): Flow<List<StudyMaterialEntity>>
    
    // Global search for students across published materials
    @Query("SELECT * FROM study_materials WHERE isPublished = 1 AND (title LIKE '%' || :query || '%' OR subject LIKE '%' || :query || '%') ORDER BY uploadDate DESC")
    fun searchPublishedMaterials(query: String): Flow<List<StudyMaterialEntity>>
}
