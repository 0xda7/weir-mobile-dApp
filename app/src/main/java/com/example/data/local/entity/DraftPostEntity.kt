package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "draft_posts")
data class DraftPostEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0L,
    val title: String,
    val preview: String,
    val body: String,
    val accessKind: String, // "open", "members", "paid"
    val priceMist: Long = 0L,
    val createdAtMs: Long = System.currentTimeMillis(),
    val syncStatus: String = "PENDING" // PENDING, SYNCING, SYNCED, FAILED
)
