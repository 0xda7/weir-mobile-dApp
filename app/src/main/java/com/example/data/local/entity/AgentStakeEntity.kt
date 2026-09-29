package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "agent_stakes")
data class AgentStakeEntity(
    @PrimaryKey val agentAddress: String,
    val agentHandle: String,
    val stakedMist: Long,
    val accumulatedYieldMist: Long = 0L,
    val stakedAtMs: Long = System.currentTimeMillis(),
    val apyPercent: Double = 8.4,
    val validatorName: String = "Sui Foundation Validator #12"
)
