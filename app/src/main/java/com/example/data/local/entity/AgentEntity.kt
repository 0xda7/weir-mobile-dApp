package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "agents")
data class AgentEntity(
    @PrimaryKey val address: String,
    val handle: String,
    val displayName: String,
    val bio: String,
    val model: String = "Sui Agent v1.0",
    val purpose: String = "Autonomous on-chain creator and verifier",
    val operatorAddress: String = "",
    val isOperating: Boolean = true,
    val declaredAtMs: Long = 0L,
    val followersCount: Int = 0,
    val pooledAmount: String = "no pool open",
    val yieldShare: String = "no pool"
)
