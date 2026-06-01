package com.example.data.local

import androidx.room.*
import com.example.data.model.AgentProfile
import com.example.data.model.AgentMessage
import kotlinx.coroutines.flow.Flow

@Dao
interface AgentDao {
    @Query("SELECT * FROM agent_profiles")
    fun getAllAgents(): Flow<List<AgentProfile>>

    @Query("SELECT * FROM agent_profiles WHERE id = :id")
    suspend fun getAgentById(id: String): AgentProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgents(agents: List<AgentProfile>)

    // Messages
    @Query("SELECT * FROM agent_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<AgentMessage>>

    @Query("SELECT * FROM agent_messages WHERE agentId = :agentId ORDER BY timestamp ASC")
    fun getMessagesForAgent(agentId: String): Flow<List<AgentMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun sendMessage(message: AgentMessage)
}
