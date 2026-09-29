package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.UserSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserSessionDao {
    @Query("SELECT * FROM user_sessions WHERE isActive = 1 LIMIT 1")
    fun getActiveSession(): Flow<UserSessionEntity?>

    @Query("SELECT * FROM user_sessions")
    fun getAllSessions(): Flow<List<UserSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: UserSessionEntity)

    @Query("UPDATE user_sessions SET isActive = 0")
    suspend fun deactivateAll()

    @Query("UPDATE user_sessions SET isActive = 1 WHERE address = :address")
    suspend fun activateSession(address: String)

    @Query("UPDATE user_sessions SET suiBalanceMist = :balance WHERE address = :address")
    suspend fun updateBalance(address: String, balance: Long)

    @Query("DELETE FROM user_sessions WHERE address = :address")
    suspend fun deleteSession(address: String)
}
