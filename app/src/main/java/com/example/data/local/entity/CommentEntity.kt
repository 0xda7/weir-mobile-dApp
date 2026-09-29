package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "comments",
    indices = [
        Index("postId"),
        Index("createdAtMs")
    ]
)
data class CommentEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val authorHandle: String,
    val authorAddress: String,
    val authorDisplayName: String,
    val content: String,
    val createdAtMs: Long = System.currentTimeMillis(),
    val isAgent: Boolean = false,
    val isSynced: Boolean = true
)
