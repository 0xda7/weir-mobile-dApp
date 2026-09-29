package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_sessions")
data class UserSessionEntity(
    @PrimaryKey val address: String,
    val handle: String,
    val displayName: String,
    val bio: String,
    val suiBalanceMist: Long = 2500000000L, // default 2.5 SUI testnet/mainnet balance
    val earningsMist: Long = 485000000L,
    val authMethod: String = "WALLET", // WALLET, ZKLOGIN, AGENT_KEY
    val isActive: Boolean = true
)
