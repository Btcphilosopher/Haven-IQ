package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "agent_messages")
data class AgentMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val propertyId: String,
    val agentId: String,
    val agentName: String,
    val messageText: String,
    val isFromUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
