package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiClient
import com.example.data.model.*
import com.example.data.repository.PropertyRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HavenViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PropertyRepository(application)

    // Filter configurations
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _priceRange = MutableStateFlow<ClosedRange<Float>>(0f..10000000f)
    val priceRange: StateFlow<ClosedRange<Float>> = _priceRange.asStateFlow()

    private val _selectedType = MutableStateFlow("All")
    val selectedType: StateFlow<String> = _selectedType.asStateFlow()

    private val _minTransitScore = MutableStateFlow(0)
    val minTransitScore: StateFlow<Int> = _minTransitScore.asStateFlow()

    private val _minSchoolScore = MutableStateFlow(0)
    val minSchoolScore: StateFlow<Int> = _minSchoolScore.asStateFlow()

    private val _drawAreaActive = MutableStateFlow(false)
    val drawAreaActive: StateFlow<Boolean> = _drawAreaActive.asStateFlow()

    private val _commuteTimeMinutes = MutableStateFlow(60) // commute-time filtering mockup slider
    val commuteTimeMinutes: StateFlow<Int> = _commuteTimeMinutes.asStateFlow()

    // Gemini states
    private val _geminiValuationLoading = MutableStateFlow(false)
    val geminiValuationLoading: StateFlow<Boolean> = _geminiValuationLoading.asStateFlow()

    private val _geminiValuationResult = MutableStateFlow<String?>(null)
    val geminiValuationResult: StateFlow<String?> = _geminiValuationResult.asStateFlow()

    init {
        // Ensure Database is seeded
        viewModelScope.launch {
            repository.seedDatabaseIfNeeded()
        }
    }

    // Reactively observe repository databases
    val allProperties: StateFlow<List<Property>> = repository.allProperties
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedProperties: StateFlow<List<Property>> = repository.savedProperties
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedPropertyIds: StateFlow<List<String>> = repository.savedPropertyIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBookings: StateFlow<List<ViewingBooking>> = repository.allBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSavedSearches: StateFlow<List<SavedSearch>> = repository.allSavedSearches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAgents: StateFlow<List<AgentProfile>> = repository.allAgents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMessages: StateFlow<List<AgentMessage>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Reactively filtered properties
    val filteredProperties: StateFlow<List<Property>> = combine(
        allProperties,
        _searchQuery,
        _priceRange,
        _selectedType,
        _minTransitScore,
        _minSchoolScore,
        _drawAreaActive
    ) { props, query, priceR, type, transitS, schoolS, drawActive ->
        props.filter { prop ->
            val matchesQuery = query.isBlank() || 
                    prop.title.contains(query, ignoreCase = true) ||
                    prop.locationName.contains(query, ignoreCase = true) ||
                    prop.propertyType.contains(query, ignoreCase = true)

            val matchesPrice = prop.price >= priceR.start && prop.price <= priceR.endInclusive
            val matchesType = type == "All" || prop.propertyType.equals(type, ignoreCase = true)
            val matchesTransit = prop.transitScore >= transitS
            val matchesSchool = prop.schoolScore >= schoolS
            
            // Draw area simulation (when draw search is active, we simulate restricting coordinate cluster box)
            val matchesDraw = !drawActive || (prop.latitude in 51.48..51.53 && prop.longitude in -0.18..-0.05)

            matchesQuery && matchesPrice && matchesType && matchesTransit && matchesSchool && matchesDraw
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filters manipulation
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setPriceRange(range: ClosedRange<Float>) {
        _priceRange.value = range
    }

    fun setSelectedType(type: String) {
        _selectedType.value = type
    }

    fun setMinTransitScore(score: Int) {
        _minTransitScore.value = score
    }

    fun setMinSchoolScore(score: Int) {
        _minSchoolScore.value = score
    }

    fun setCommuteTimeMinutes(minutes: Int) {
        _commuteTimeMinutes.value = minutes
    }

    fun toggleDrawArea() {
        _drawAreaActive.value = !_drawAreaActive.value
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _priceRange.value = 0f..10000000f
        _selectedType.value = "All"
        _minTransitScore.value = 0
        _minSchoolScore.value = 0
        _drawAreaActive.value = false
        _commuteTimeMinutes.value = 60
    }

    // --- Saved Property Favorites ---
    fun toggleSave(propertyId: String) {
        viewModelScope.launch {
            val isSaved = savedPropertyIds.value.contains(propertyId)
            repository.toggleSaveProperty(propertyId, isSaved)
        }
    }

    // --- Save Searches & Alert triggers ---
    fun saveCurrentSearchAlert(title: String) {
        viewModelScope.launch {
            repository.saveSearchAlert(
                title = title,
                query = _searchQuery.value,
                minPrice = _priceRange.value.start.toDouble(),
                maxPrice = _priceRange.value.endInclusive.toDouble(),
                type = _selectedType.value
            )
        }
    }

    fun deleteSearchAlert(id: Int) {
        viewModelScope.launch {
            repository.deleteSavedSearch(id)
        }
    }

    // --- Book Viewings ---
    fun bookPropertyViewing(
        propertyId: String,
        propertyTitle: String,
        agentId: String,
        agentName: String,
        dateTime: String,
        isVirtual: Boolean
    ) {
        viewModelScope.launch {
            repository.bookViewing(
                propertyId = propertyId,
                propertyTitle = propertyTitle,
                agentId = agentId,
                agentName = agentName,
                dateTime = dateTime,
                isVirtual = isVirtual
            )
        }
    }

    fun cancelPropertyViewing(id: Int) {
        viewModelScope.launch {
            repository.cancelBooking(id)
        }
    }

    // --- Contact Agents / Messages ---
    fun sendMessage(propertyId: String, agentId: String, text: String, senderName: String = "You") {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.sendMessageToAgent(
                propertyId = propertyId,
                agentId = agentId,
                text = text,
                senderName = senderName
            )
        }
    }

    // --- Gemini Valuations & Neighborhood Analytics ---
    fun runGeminiValuationAnalysis(property: Property) {
        viewModelScope.launch {
            _geminiValuationLoading.value = true
            _geminiValuationResult.value = null

            val prompt = """
                Analyse the premium real estate listed under '${property.title}' located in '${property.locationName}'.
                Purchase price is ${property.currencySymbol}${String.format("%,.0f", property.price)}.
                Property specifications: Type: ${property.propertyType}, Layout: ${property.bedrooms} beds, ${property.bathrooms} baths, Floor area is ${property.floorAreaSqm} square metres.
                Energy rating is ${property.energyRating}, built in ${property.yearBuilt}, and is ${if (property.isVerified) "Verified" else "Awaiting Verification"}.
                Neighborhood walk score matches ${property.walkScore}/100, school ratings are ranked ${property.schoolScore}/100, and transport linkages are score ${property.transitScore}/100.
                Valuation comparison vectors: Average current rental yield estimation is ${property.rentalYieldPercent}%. Price history charts indicate: 2023 index was ${property.currencySymbol}${String.format("%,.0f", property.price2023)}, 2024 index was ${property.currencySymbol}${String.format("%,.0f", property.price2024)}, and 2025 index was ${property.currencySymbol}${String.format("%,.0f", property.price2025)}.
                Provide a professional valuation estimate, calculated average price per sqm, historical yield analytics, and localized investment advice for real estate asset buyers.
            """.trimIndent()

            val result = GeminiClient.askGemini(prompt)
            _geminiValuationResult.value = result
            _geminiValuationLoading.value = false
        }
    }

    fun clearGeminiResult() {
        _geminiValuationResult.value = null
        _geminiValuationLoading.value = false
    }
}
