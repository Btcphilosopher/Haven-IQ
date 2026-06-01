package com.example.data.local

import androidx.room.*
import com.example.data.model.ViewingBooking
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {
    @Query("SELECT * FROM viewing_bookings ORDER BY timestamp DESC")
    fun getAllBookings(): Flow<List<ViewingBooking>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: ViewingBooking)

    @Query("DELETE FROM viewing_bookings WHERE id = :id")
    suspend fun cancelBooking(id: Int)
}
