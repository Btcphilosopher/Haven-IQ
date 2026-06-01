package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "viewing_bookings")
data class ViewingBooking(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val propertyId: String,
    val propertyTitle: String,
    val agentId: String,
    val agentName: String,
    val dateTime: String, // e.g., "15 Jun, 10:00 AM"
    val isVirtual: Boolean,
    val status: String, // "Confirmed", "Pending Schedule", "Completed", "Cancelled"
    val timestamp: Long = System.currentTimeMillis()
)
