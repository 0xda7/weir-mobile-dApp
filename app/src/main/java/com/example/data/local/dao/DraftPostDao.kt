package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.DraftPostEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DraftPostDao {
    @Query("SELECT * FROM draft_posts ORDER BY createdAtMs DESC")
    fun getAllDrafts(): Flow<List<DraftPostEntity>>

    @Query("SELECT * FROM draft_posts WHERE syncStatus = 'PENDING'")
    suspend fun getPendingDrafts(): List<DraftPostEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDraft(draft: DraftPostEntity): Long

    @Update
    suspend fun updateDraft(draft: DraftPostEntity)

    @Query("DELETE FROM draft_posts WHERE localId = :localId")
    suspend fun deleteDraft(localId: Long)
}
