package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "agent_profiles")
data class AgentProfile(
    @PrimaryKey val id: String,
    val name: String,
    val agencyName: String,
    val email: String,
    val phone: String,
    val imageUrl: String,
    val rating: Float,
    val isVerified: Boolean,
    val listingsCount: Int
) {
    companion object {
        val SAMPLE_AGENTS = listOf(
            AgentProfile(
                id = "agent_1",
                name = "Alexander Mercer",
                agencyName = "Mercer & Co. Luxury Portfolios",
                email = "alexander@mercerluxury.com",
                phone = "+44 20 7946 0881",
                imageUrl = "https://images.unsplash.com/photo-1560250097-0b93528c311a?auto=format&fit=crop&w=300&q=80",
                rating = 4.9f,
                isVerified = true,
                listingsCount = 14
            ),
            AgentProfile(
                id = "agent_2",
                name = "Evelyn Sterling",
                agencyName = "Sterling & Hampstead Estates",
                email = "e.sterling@sterlingestates.co.uk",
                phone = "+44 20 7946 0192",
                imageUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=300&q=80",
                rating = 4.8f,
                isVerified = true,
                listingsCount = 9
            ),
            AgentProfile(
                id = "agent_3",
                name = "Samantha Ward",
                agencyName = "Docklands Residential Rental Group",
                email = "samantha.ward@docklandsrentals.com",
                phone = "+44 20 7946 0542",
                imageUrl = "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=300&q=80",
                rating = 4.6f,
                isVerified = true,
                listingsCount = 22
            )
        )
    }
}
