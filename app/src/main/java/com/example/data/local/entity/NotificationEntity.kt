package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val category: String, // "mention", "sale", "agent", "system", "subscription"
    val timestampMs: Long,
    val isRead: Boolean = false,
    val actionData: String? = null
)
