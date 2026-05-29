package com.example.data.repository

import com.example.data.database.AppDatabase
import com.example.data.model.User
import com.example.data.model.Property
import com.example.data.model.ChatMessage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class RealEstateRepository(private val database: AppDatabase) {

    private val userDao = database.userDao()
    private val propertyDao = database.propertyDao()
    private val chatDao = database.chatDao()

    val approvedProperties: Flow<List<Property>> = propertyDao.getAllApprovedPropertiesFlow()
    val allProperties: Flow<List<Property>> = propertyDao.getAllPropertiesFlow()
    val allUsers: Flow<List<User>> = userDao.getAllUsersFlow()
    val allChatMessages: Flow<List<ChatMessage>> = chatDao.getAllMessagesFlow()

    suspend fun getUserById(id: Long): User? = userDao.getUserById(id)

    suspend fun registerUser(name: String, phone: String, email: String, role: String): User {
        val existing = userDao.getUserByEmail(email) ?: userDao.getUserByPhone(phone)
        if (existing != null) {
            return existing
        }
        val newUser = User(
            name = name,
            phone = phone,
            email = email,
            role = role,
            isVerified = true, // Auto verify for convenience
            walletBalance = if (role == "Agent") 25000.0 else 0.0 // Give agents some starter credit
        )
        val id = userDao.insertUser(newUser)
        return newUser.copy(id = id)
    }

    suspend fun loginUser(emailOrPhone: String): User? {
        // Simple mock authentication (allows matching password or auto success)
        var user = userDao.getUserByEmail(emailOrPhone) ?: userDao.getUserByPhone(emailOrPhone)
        
        // Quick seed of standard roles if no user found to make testing seamless
        if (user == null) {
            if (emailOrPhone.contains("admin")) {
                user = registerUser("Jiji Admin", "+234 900 000 0100", "admin@jiji.com", "Admin")
            } else if (emailOrPhone.contains("agent") || emailOrPhone.contains("seller")) {
                user = registerUser("Premium Agent Noel", "+234 812 345 6789", "agent@jiji.com", "Agent")
            } else {
                user = registerUser("John Buyer", "+234 701 112 2334", "buyer@jiji.com", "Buyer")
            }
        }
        return user
    }

    suspend fun addProperty(property: Property): Long {
        return propertyDao.insertProperty(property)
    }

    suspend fun updateProperty(property: Property) {
        propertyDao.updateProperty(property)
    }

    suspend fun deleteProperty(property: Property) {
        propertyDao.deleteProperty(property)
    }

    suspend fun getPropertyById(id: Long): Property? {
        return propertyDao.getPropertyById(id)
    }

    suspend fun toggleFavorite(propertyId: Long) {
        val p = propertyDao.getPropertyById(propertyId)
        if (p != null) {
            propertyDao.updateProperty(p.copy(isFavorite = !p.isFavorite))
        }
    }

    suspend fun approveProperty(propertyId: Long) {
        val p = propertyDao.getPropertyById(propertyId)
        if (p != null) {
            propertyDao.updateProperty(p.copy(isApproved = true))
        }
    }

    suspend fun updateSubscription(userId: Long, plan: String, cost: Double) {
        val user = userDao.getUserById(userId)
        if (user != null) {
            userDao.updateUser(user.copy(
                subscriptionPlan = plan,
                walletBalance = user.walletBalance - cost
            ))
        }
    }

    suspend fun topUpWallet(userId: Long, amount: Double) {
        val user = userDao.getUserById(userId)
        if (user != null) {
            userDao.updateUser(user.copy(walletBalance = user.walletBalance + amount))
        }
    }

    // Messaging support
    fun getMessagesForChat(chatId: String): Flow<List<ChatMessage>> {
        return chatDao.getMessagesForChatFlow(chatId)
    }

    suspend fun sendChatMessage(senderId: Long, receiverId: Long, senderName: String, message: String, imageUrl: String? = null): ChatMessage {
        val chatId = if (senderId < receiverId) "${senderId}_${receiverId}" else "${receiverId}_${senderId}"
        val chatMessage = ChatMessage(
            chatId = chatId,
            senderId = senderId,
            receiverId = receiverId,
            senderName = senderName,
            message = message,
            imageUrl = imageUrl
        )
        val id = chatDao.insertMessage(chatMessage)
        return chatMessage.copy(id = id)
    }

    // Seeding sample properties on app startup to give the user a rich experience right away.
    suspend fun seedSampleData() {
        val allProps = propertyDao.getAllPropertiesFlow().first()
        if (allProps.isEmpty()) {
            // Seed a standard agent and admin
            val agent = registerUser("Premium Agent Noel", "+234 812 345 6789", "agent@jiji.com", "Agent").copy(subscriptionPlan = "Premium Broker")
            userDao.updateUser(agent)
            
            registerUser("Jiji Admin", "+234 900 000 0100", "admin@jiji.com", "Admin")

            val samples = listOf(
                Property(
                    title = "Modern 4 Bedroom Detached Duplex",
                    description = "This elegant and luxurious brand new 4-bedroom detached duplex offers amazing design, top-tier sanitary wares, study room, fitted kitchen, stamped concrete floors, spacious family lounge, swimming pool, and gated estate security. Perfect for highly discerning homeowners looking for ultimate luxury.",
                    price = 180000000.0, // 180 Million Naira
                    type = "House",
                    bedrooms = 4,
                    bathrooms = 5,
                    location = "Lekki Phase 1, Lagos",
                    imagesJson = "prop_lekki_1|prop_lekki_2|prop_lekki_3",
                    status = "For Sale",
                    isApproved = true,
                    isFeatured = true,
                    agentId = agent.id,
                    agentName = agent.name,
                    agentPhone = agent.phone
                ),
                Property(
                    title = "Serviced 2 Bedroom Waterfront Apartment",
                    description = "A spacious, modern 2-bedroom waterfront apartment available for lease. Comes with standard facilities including 24/7 power supply, treated water, ocean breeze view, dedicated parking spaces, fitness center, and high-tech biometric security systems. Ideal for professional corporate tenants.",
                    price = 6500000.0, // 6.5M Rent
                    type = "Apartment",
                    bedrooms = 2,
                    bathrooms = 2,
                    location = "Ikoyi, Lagos",
                    imagesJson = "prop_ikoyi_1|prop_ikoyi_2",
                    status = "To Rent",
                    isApproved = true,
                    isFeatured = true,
                    isFurnished = true,
                    agentId = agent.id,
                    agentName = agent.name,
                    agentPhone = agent.phone
                ),
                Property(
                    title = "Mini 1 Bedroom Studio Loft",
                    description = "Stunning fully furnished 1-bedroom studio apartment. Located in the popular high-brow residential zone. Comes with pristine design work, flat-screen Smart TV, loaded kitchen, soft bedding and superfast fiber broadband. Immediate move-in ready.",
                    price = 2800000.0,
                    type = "Apartment",
                    bedrooms = 1,
                    bathrooms = 1,
                    location = "Surulere, Lagos",
                    imagesJson = "prop_sere_1|prop_sere_2",
                    status = "To Rent",
                    isApproved = true,
                    isFeatured = false,
                    isFurnished = true,
                    agentId = agent.id,
                    agentName = agent.name,
                    agentPhone = agent.phone
                ),
                Property(
                    title = "Premium Commercial Office Plaza",
                    description = "A standard, newly completed three-story plaza built to grade-A business requirements. Features high glass facades, fire detection security, high-load elevators, underground parking for up to 30 cars, and private power transformers. Positioned on a busy highway.",
                    price = 550000000.0,
                    type = "Commercial",
                    bedrooms = 0,
                    bathrooms = 8,
                    location = "Ikeja GRA, Lagos",
                    imagesJson = "prop_office_1|prop_office_2",
                    status = "For Sale",
                    isApproved = true,
                    isFeatured = false,
                    agentId = agent.id,
                    agentName = agent.name,
                    agentPhone = agent.phone
                ),
                Property(
                    title = "3 Bedroom Terraced Duplex with BQ",
                    description = "Splendid newly-built 3-bedroom terraced home situated within a lovely estate block. Includes fully fitted modular kitchen, high ceilings, wardrobes, water heaters, children playground and perimeter CCTV support. Excellent investment value with secure yield.",
                    price = 85000000.0,
                    type = "House",
                    bedrooms = 3,
                    bathrooms = 4,
                    location = "Gwarinpa, Abuja",
                    imagesJson = "prop_abuja_1",
                    status = "For Sale",
                    isApproved = true,
                    isFeatured = false,
                    agentId = agent.id,
                    agentName = agent.name,
                    agentPhone = agent.phone
                ),
                Property(
                    title = "Prime 2 Acres Land for Commercial Use",
                    description = "Fenced dry land in an extremely busy area, boasting high proximity to major highways, industrial developments and deep sea ports. Free from government acquisition. Suitable for factories, warehouses, estates or custom logistics hubs.",
                    price = 220000000.0,
                    type = "Land",
                    bedrooms = 0,
                    bathrooms = 0,
                    location = "Ibeju-Lekki, Lagos",
                    imagesJson = "prop_land_1",
                    status = "For Sale",
                    isApproved = true,
                    isFeatured = false,
                    agentId = agent.id,
                    agentName = agent.name,
                    agentPhone = agent.phone
                ),
                Property(
                    title = "Cosy 3 Bedroom Bungalow in Secured Estate",
                    description = "Newly listed fully detached 3-bedroom bungalow awaiting review. Nestled in a very kid-friendly, quiet, and secure estate layout with running water, paved streets and sports centers. Great family-centric pricing.",
                    price = 42000000.0,
                    type = "House",
                    bedrooms = 3,
                    bathrooms = 3,
                    location = "Mowe, Ogun",
                    imagesJson = "prop_mowe_1",
                    status = "For Sale",
                    isApproved = false, // Pending Admin Approval
                    isFeatured = false,
                    agentId = agent.id,
                    agentName = agent.name,
                    agentPhone = agent.phone
                )
            )

            for (p in samples) {
                propertyDao.insertProperty(p)
            }

            // Seed a few introductory chats
            val adminUser = userDao.getUserByEmail("admin@jiji.com")
            if (adminUser != null) {
                sendChatMessage(
                    senderId = adminUser.id,
                    receiverId = agent.id,
                    senderName = "Jiji Admin",
                    message = "Welcome to Jiji Estate, Agent Noel! You have been credited with 25,000 complimentary coins to promote your listings as featured. Feel free to list your properties."
                )
                sendChatMessage(
                    senderId = agent.id,
                    receiverId = adminUser.id,
                    senderName = "Premium Agent Noel",
                    message = "Thank you Admin! I have added some properties. Please review and feel free to approve them."
                )
            }
        }
    }
}
