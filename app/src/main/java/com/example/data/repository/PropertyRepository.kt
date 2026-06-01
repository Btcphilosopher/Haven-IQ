package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.local.AppDatabase
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class PropertyRepository(context: Context) {
    private val database = AppDatabase.getDatabase(context)
    private val propertyDao = database.propertyDao()
    private val bookingDao = database.bookingDao()
    private val savedSearchDao = database.savedSearchDao()
    private val agentDao = database.agentDao()

    // Seeds
    suspend fun seedDatabaseIfNeeded() {
        try {
            // Seed Agents first so they exist for listing relationships
            val existingAgents = agentDao.getAllAgents().firstOrNull() ?: emptyList()
            if (existingAgents.isEmpty()) {
                Log.d("PropertyRepository", "Seeding agents database.")
                agentDao.insertAgents(AgentProfile.SAMPLE_AGENTS)
            }

            // Seed Properties
            val existingProperties = propertyDao.getAllProperties().firstOrNull() ?: emptyList()
            if (existingProperties.isEmpty()) {
                Log.d("PropertyRepository", "Seeding properties database with sample listings.")
                propertyDao.insertProperties(Property.SAMPLE_PROPERTIES)
            }
        } catch (e: Exception) {
            Log.e("PropertyRepository", "Seeding database error: ${e.message}", e)
        }
    }

    // --- Property Methods ---
    val allProperties: Flow<List<Property>> = propertyDao.getAllProperties()
    val savedProperties: Flow<List<Property>> = propertyDao.getSavedProperties()
    val savedPropertyIds: Flow<List<String>> = propertyDao.getSavedPropertyIds()

    suspend fun getPropertyById(id: String): Property? = propertyDao.getPropertyById(id)

    suspend fun toggleSaveProperty(propertyId: String, isCurrentlySaved: Boolean) {
        if (isCurrentlySaved) {
            propertyDao.unsaveProperty(propertyId)
        } else {
            propertyDao.saveProperty(SavedProperty(propertyId))
        }
    }

    // --- Saved Searches & Alerts ---
    val allSavedSearches: Flow<List<SavedSearch>> = savedSearchDao.getAllSavedSearches()

    suspend fun saveSearchAlert(title: String, query: String, minPrice: Double?, maxPrice: Double?, type: String?) {
        savedSearchDao.insertSavedSearch(
            SavedSearch(
                title = title,
                query = query,
                minPrice = minPrice,
                maxPrice = maxPrice,
                propertyType = type
            )
        )
    }

    suspend fun deleteSavedSearch(id: Int) {
        savedSearchDao.deleteSavedSearch(id)
    }

    // --- Booking & Visits ---
    val allBookings: Flow<List<ViewingBooking>> = bookingDao.getAllBookings()

    suspend fun bookViewing(
        propertyId: String,
        propertyTitle: String,
        agentId: String,
        agentName: String,
        dateTime: String,
        isVirtual: Boolean
    ) {
        bookingDao.insertBooking(
            ViewingBooking(
                propertyId = propertyId,
                propertyTitle = propertyTitle,
                agentId = agentId,
                agentName = agentName,
                dateTime = dateTime,
                isVirtual = isVirtual,
                status = "Confirmed"
            )
        )
    }

    suspend fun cancelBooking(id: Int) {
        bookingDao.cancelBooking(id)
    }

    // --- Agent Communication & Messaging ---
    val allAgents: Flow<List<AgentProfile>> = agentDao.getAllAgents()
    val allMessages: Flow<List<AgentMessage>> = agentDao.getAllMessages()

    suspend fun getAgentById(id: String): AgentProfile? = agentDao.getAgentById(id)

    fun getMessagesForAgent(agentId: String): Flow<List<AgentMessage>> = agentDao.getMessagesForAgent(agentId)

    suspend fun sendMessageToAgent(propertyId: String, agentId: String, text: String, senderName: String = "You") {
        val agent = agentDao.getAgentById(agentId)
        val agentName = agent?.name ?: "Agent"
        
        // 1. Send client message
        agentDao.sendMessage(
            AgentMessage(
                propertyId = propertyId,
                agentId = agentId,
                agentName = agentName,
                messageText = text,
                isFromUser = true
            )
        )

        // 2. Simulate broker automated response or smart reply
        val autoReplyText = getBrokerAutoReply(agentName, text)
        agentDao.sendMessage(
            AgentMessage(
                propertyId = propertyId,
                agentId = agentId,
                agentName = agentName,
                messageText = autoReplyText,
                isFromUser = false
            )
        )
    }

    private fun getBrokerAutoReply(agentName: String, query: String): String {
        val lowercaseQuery = query.lowercase()
        return when {
            lowercaseQuery.contains("view") || lowercaseQuery.contains("book") || lowercaseQuery.contains("visit") -> {
                "Hi there! This is $agentName. Thank you for requesting a physical booking. I've confirmed your calendar appointment. Shall we coordinate a telephone screening first?"
            }
            lowercaseQuery.contains("price") || lowercaseQuery.contains("offer") || lowercaseQuery.contains("buy") -> {
                "Thank you for your financial interest. Over 4 institutional developers are currently reviewing similar comps. Are you cash buyer or mortgage-ready? I will send over the broker contract files immediately."
            }
            else -> {
                "Hi! Thanks for reaching out about this premium listing. I am currently hosting a tour at other portfolios. I've read your message and will provide floorplan and energy compliance papers shortly."
            }
        }
    }
}
