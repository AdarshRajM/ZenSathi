package com.example.studyzen.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.studyzen.data.local.entity.BadgeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BadgeDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBadge(badge: BadgeEntity): Long

    @Query("SELECT * FROM badges WHERE userEmail = :email ORDER BY earnedAt DESC")
    fun getBadgesForUser(email: String): Flow<List<BadgeEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM badges WHERE userEmail = :email AND badgeCode = :code)")
    suspend fun hasBadge(email: String, code: String): Boolean
}
