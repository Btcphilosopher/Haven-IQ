package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_properties")
data class SavedProperty(
    @PrimaryKey val propertyId: String,
    val timestamp: Long = System.currentTimeMillis()
)
