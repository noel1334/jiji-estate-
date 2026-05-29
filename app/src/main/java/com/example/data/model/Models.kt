package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val email: String,
    val role: String, // "Buyer", "Agent", "Admin"
    val isVerified: Boolean = false,
    val walletBalance: Double = 0.0,
    val subscriptionPlan: String = "Free" // "Free", "Standard Agent", "Premium Broker"
) : Serializable

@Entity(tableName = "properties")
data class Property(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val price: Double,
    val type: String, // "Apartment", "House", "Land", "Commercial"
    val bedrooms: Int,
    val bathrooms: Int,
    val location: String,
    val imagesJson: String, // JSON list of image/drawable resource names or URLs
    val videoUrl: String = "",
    val status: String, // "For Sale", "To Rent"
    val isApproved: Boolean = false, // Must be approved by Admin
    val isFeatured: Boolean = false, // Featured listing (requires payment)
    val isFavorite: Boolean = false,
    val isFurnished: Boolean = false,
    val sizeSqFt: Int = 0,
    val agentId: Long = 0,
    val agentName: String = "Elite Agent",
    val agentPhone: String = "+234 812 345 6789",
    val dateAdded: Long = System.currentTimeMillis()
) : Serializable {
    fun getImages(): List<String> {
        return imagesJson.split("|").filter { it.isNotEmpty() }
    }
}

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chatId: String, // senderId_receiverId in standard sorted order
    val senderId: Long,
    val receiverId: Long,
    val senderName: String,
    val message: String,
    val imageUrl: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
) : Serializable
