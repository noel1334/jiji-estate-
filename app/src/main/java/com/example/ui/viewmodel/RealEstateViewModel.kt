package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.repository.RealEstateRepository
import com.example.data.model.User
import com.example.data.model.Property
import com.example.data.model.ChatMessage
import com.example.data.api.GeminiClient
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File

class RealEstateViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RealEstateRepository
    val allProperties: StateFlow<List<Property>>
    val approvedProperties: StateFlow<List<Property>>
    val allUsers: StateFlow<List<User>>

    // User session state
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Filters and Search state
    val currentFilters = MutableStateFlow(SearchFilters())

    // Filtered list of properties
    val filteredProperties: StateFlow<List<Property>>

    fun updateKeyword(keyword: String) {
        currentFilters.update { it.copy(keyword = keyword) }
    }
    fun updateType(type: String) {
        currentFilters.update { it.copy(type = type) }
    }
    fun updateStatus(status: String) {
        currentFilters.update { it.copy(status = status) }
    }
    fun updatePriceRange(min: Double, max: Double) {
        currentFilters.update { it.copy(minPrice = min, maxPrice = max) }
    }
    fun updateBedrooms(beds: Int) {
        currentFilters.update { it.copy(bedrooms = beds) }
    }
    fun updateSortBy(sort: String) {
        currentFilters.update { it.copy(sortBy = sort) }
    }

    // Favorite properties view
    val favoriteProperties: StateFlow<List<Property>>

    // Chat threads: all messages sorted to group threads
    private val _activeChatId = MutableStateFlow<String?>(null)
    val activeChatId: StateFlow<String?> = _activeChatId.asStateFlow()

    val chatMessages: StateFlow<List<ChatMessage>>

    // Users available for chatting (excluding currently logged-in user)
    val chatPartners: StateFlow<List<User>>

    // Selected Property for Details view
    private val _selectedPropertyId = MutableStateFlow<Long?>(null)
    val selectedPropertyId: StateFlow<Long?> = _selectedPropertyId.asStateFlow()

    val selectedProperty: StateFlow<Property?>

    // State for Gemini AI
    private val _aiRecommendationState = MutableStateFlow<String?>(null)
    val aiRecommendationState: StateFlow<String?> = _aiRecommendationState.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val _aiDescriptionState = MutableStateFlow<String?>(null)
    val aiDescriptionState: StateFlow<String?> = _aiDescriptionState.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = RealEstateRepository(database)

        // Seed sample properties
        viewModelScope.launch {
            repository.seedSampleData()
        }

        allProperties = repository.allProperties
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

        approvedProperties = repository.approvedProperties
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

        allUsers = repository.allUsers
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

        // Setup filter stream combining multiple flows safely
        filteredProperties = combine(approvedProperties, currentFilters) { properties, filters ->
            var list = properties

            if (filters.keyword.isNotEmpty()) {
                list = list.filter {
                    it.title.contains(filters.keyword, ignoreCase = true) ||
                    it.location.contains(filters.keyword, ignoreCase = true) ||
                    it.description.contains(filters.keyword, ignoreCase = true)
                }
            }

            if (filters.type != "All") {
                list = list.filter { it.type.equals(filters.type, ignoreCase = true) }
            }

            if (filters.status != "All") {
                list = list.filter { it.status.equals(filters.status, ignoreCase = true) }
            }

            list = list.filter { it.price in filters.minPrice..filters.maxPrice }

            if (filters.bedrooms > 0) {
                list = list.filter { it.bedrooms == filters.bedrooms }
            }

            if (filters.furnished != null) {
                list = list.filter { it.isFurnished == filters.furnished }
            }

            when (filters.sortBy) {
                "Newest" -> list.sortedBy { it.id }.reversed()
                "Price Low to High" -> list.sortedBy { it.price }
                "Price High to Low" -> list.sortedByDescending { it.price }
                else -> list
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Favorite properties list
        favoriteProperties = approvedProperties.map { list ->
            list.filter { it.isFavorite }
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

        // Selected Property
        selectedProperty = combine(approvedProperties, _selectedPropertyId) { list, id ->
            if (id == null) null else list.find { it.id == id }
        }.stateIn(viewModelScope, SharingStarted.Lazily, null)

        // Chat Partners
        chatPartners = combine(allUsers, _currentUser) { users, currentUser ->
            if (currentUser == null) emptyList()
            else users.filter { it.id != currentUser.id }
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

        // Live Chat message fetching
        chatMessages = _activeChatId.flatMapLatest { chatId ->
            if (chatId == null) flowOf(emptyList())
            else repository.getMessagesForChat(chatId)
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    }

    // AUTH METHODS
    fun login(emailOrPhone: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val user = repository.loginUser(emailOrPhone)
            if (user != null) {
                _currentUser.value = user
                onSuccess()
            } else {
                onError("Failed to login. User configuration failed.")
            }
        }
    }

    fun register(name: String, phone: String, email: String, role: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val user = repository.registerUser(name, phone, email, role)
            _currentUser.value = user
            onSuccess()
        }
    }

    fun logout() {
        _currentUser.value = null
        _activeChatId.value = null
    }

    // ACTIONS ON PROPERTIES
    fun toggleFavorite(propertyId: Long) {
        viewModelScope.launch {
            repository.toggleFavorite(propertyId)
        }
    }

    fun selectProperty(id: Long) {
        _selectedPropertyId.value = id
        _aiDescriptionState.value = null // clear for next gen
    }

    fun addListing(
        title: String,
        description: String,
        price: Double,
        type: String,
        bedrooms: Int,
        bathrooms: Int,
        location: String,
        status: String,
        isFurnished: Boolean,
        images: List<String>,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val imagesStr = images.ifEmpty { listOf("prop_default") }.joinToString("|")
            val newProperty = Property(
                title = title,
                description = description,
                price = price,
                type = type,
                bedrooms = bedrooms,
                bathrooms = bathrooms,
                location = location,
                status = status,
                isFurnished = isFurnished,
                imagesJson = imagesStr,
                agentId = user.id,
                agentName = user.name,
                agentPhone = user.phone,
                isApproved = (user.role == "Admin" || user.subscriptionPlan != "Free") // Auto-approve premium/admin
            )
            repository.addProperty(newProperty)
            onSuccess()
        }
    }

    // CHAT ACTIONS
    fun startChatWith(partnerId: Long) {
        val myId = _currentUser.value?.id ?: return
        val idVal = if (myId < partnerId) "${myId}_${partnerId}" else "${partnerId}_${myId}"
        _activeChatId.value = idVal
    }

    fun sendChatMessage(message: String, imageUrl: String? = null) {
        val myUser = _currentUser.value ?: return
        val activeIdStr = _activeChatId.value ?: return
        val ids = activeIdStr.split("_").mapNotNull { it.toLongOrNull() }
        if (ids.size == 2) {
            val receiverId = if (ids[0] == myUser.id) ids[1] else ids[0]
            viewModelScope.launch {
                repository.sendChatMessage(
                    senderId = myUser.id,
                    receiverId = receiverId,
                    senderName = myUser.name,
                    message = message,
                    imageUrl = imageUrl
                )
            }
        }
    }

    // ADMIN PANELS
    fun approveListing(propertyId: Long) {
        viewModelScope.launch {
            val p = repository.getPropertyById(propertyId)
            if (p != null) {
                repository.updateProperty(p.copy(isApproved = true))
            }
        }
    }

    fun rejectListing(propertyId: Long) {
        viewModelScope.launch {
            val p = repository.getPropertyById(propertyId)
            if (p != null) {
                repository.deleteProperty(p)
            }
        }
    }

    // PAYMENTS PROTOCOL
    fun makeListingFeatured(propertyId: Long, cost: Double, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            if (user.walletBalance >= cost) {
                val p = repository.getPropertyById(propertyId)
                if (p != null) {
                    repository.updateProperty(p.copy(isFeatured = true))
                    val updatedUser = user.copy(walletBalance = user.walletBalance - cost)
                    // Update user repository database
                    _currentUser.value = updatedUser
                    // Update user in DB
                    AppDatabase.getDatabase(getApplication()).userDao().updateUser(updatedUser)
                    onSuccess()
                } else {
                    onError("Property listing not found.")
                }
            } else {
                onError("Insufficient wallet balance. Please top up your wallet via Paystack/Flutterwave.")
            }
        }
    }

    fun upgradeSubscription(planName: String, cost: Double, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            if (user.walletBalance >= cost) {
                val updatedUser = user.copy(subscriptionPlan = planName, walletBalance = user.walletBalance - cost)
                _currentUser.value = updatedUser
                AppDatabase.getDatabase(getApplication()).userDao().updateUser(updatedUser)
                onSuccess()
            } else {
                onError("Insufficient funds. Please fund your wallet.")
            }
        }
    }

    fun fundWallet(amount: Double) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val updatedUser = user.copy(walletBalance = user.walletBalance + amount)
            _currentUser.value = updatedUser
            AppDatabase.getDatabase(getApplication()).userDao().updateUser(updatedUser)
        }
    }

    // AI INTEGRATION HELPERS
    fun getAIPromptRecommendations(userPrompt: String) {
        _aiLoading.value = true
        _aiRecommendationState.value = null
        viewModelScope.launch {
            val currentProps = approvedProperties.value
            val propsStr = currentProps.joinToString("\n") {
                "- [${it.id}] ${it.title} in ${it.location} listed for ${it.status}. Price: ₦${it.price}. Bed: ${it.bedrooms}, Type: ${it.type}."
            }
            val recommendation = GeminiClient.getPropertyRecommendations(propsStr, userPrompt)
            _aiRecommendationState.value = recommendation
            _aiLoading.value = false
        }
    }

    fun generateDescriptionWithAI(title: String, type: String, bedrooms: Int, location: String) {
        _aiLoading.value = true
        _aiDescriptionState.value = null
        viewModelScope.launch {
            val genDesc = GeminiClient.generatePropertyDescription(title, type, bedrooms, location)
            _aiDescriptionState.value = genDesc
            _aiLoading.value = false
        }
    }
}

data class SearchFilters(
    val keyword: String = "",
    val type: String = "All",
    val status: String = "All",
    val minPrice: Double = 0.0,
    val maxPrice: Double = 500000000.0,
    val bedrooms: Int = 0,
    val furnished: Boolean? = null,
    val sortBy: String = "Newest"
)
