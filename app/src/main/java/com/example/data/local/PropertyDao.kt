package com.example.data.local

import androidx.room.*
import com.example.data.model.Property
import com.example.data.model.SavedProperty
import kotlinx.coroutines.flow.Flow

@Dao
interface PropertyDao {
    @Query("SELECT * FROM properties")
    fun getAllProperties(): Flow<List<Property>>

    @Query("SELECT * FROM properties WHERE id = :id")
    suspend fun getPropertyById(id: String): Property?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProperties(properties: List<Property>)

    // Saved properties (Favorites)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProperty(saved: SavedProperty)

    @Query("DELETE FROM saved_properties WHERE propertyId = :propertyId")
    suspend fun unsaveProperty(propertyId: String)

    @Query("SELECT propertyId FROM saved_properties")
    fun getSavedPropertyIds(): Flow<List<String>>

    @Query("SELECT * FROM properties WHERE id IN (SELECT propertyId FROM saved_properties)")
    fun getSavedProperties(): Flow<List<Property>>
}
