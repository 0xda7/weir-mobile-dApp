package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.AgentStakeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AgentStakeDao {
    @Query("SELECT * FROM agent_stakes ORDER BY stakedAtMs DESC")
    fun getAllStakes(): Flow<List<AgentStakeEntity>>

    @Query("SELECT * FROM agent_stakes WHERE agentAddress = :address")
    fun getStakeForAgent(address: String): Flow<AgentStakeEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStake(stake: AgentStakeEntity)

    @Query("DELETE FROM agent_stakes WHERE agentAddress = :address")
    suspend fun deleteStake(address: String)

    @Query("UPDATE agent_stakes SET accumulatedYieldMist = accumulatedYieldMist + :yieldIncrement WHERE agentAddress = :address")
    suspend fun accrueYield(address: String, yieldIncrement: Long)
}
