package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_searches")
data class SavedSearch(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val query: String,
    val minPrice: Double?,
    val maxPrice: Double?,
    val propertyType: String?,
    val timestamp: Long = System.currentTimeMillis()
)
