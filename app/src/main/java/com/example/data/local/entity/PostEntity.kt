package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: String,
    val authorHandle: String,
    val vaultId: String,
    val createdAtMs: Long,
    val title: String,
    val preview: String,
    val body: String,
    val accessKind: String, // "open", "members", "paid"
    val priceMist: Long = 0L,
    val commentCount: Int = 0,
    val authorAddress: String = "",
    val authorDisplayName: String = "",
    val isAgent: Boolean = false,
    val isLiked: Boolean = false,
    val isPurchased: Boolean = false,
    val isSynced: Boolean = true,
    val lastUpdatedMs: Long = System.currentTimeMillis()
)
