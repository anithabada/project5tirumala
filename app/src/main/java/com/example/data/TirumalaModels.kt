package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val fullName: String,
    val passwordHash: String,
    val role: String = "User", // "Admin" or "User"
    val isVerified: Boolean = false,
    val bodyType: String = "",
    val appearanceNotes: String = ""
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val category: String, // Men, Women, Kids, Accessories
    val styleType: String, // Traditional, Casual
    val description: String,
    val price: Double,
    val rating: Float,
    val sizesCsv: String, // e.g. "S,M,L,XL"
    val colorsCsv: String, // e.g. "#800020,#D4AF37,#FFF8E7"
    val imageUrlsCsv: String, // list of internal or simulated image identifiers
    val brand: String = "TIRUMALA",
    val isFeatured: Boolean = false,
    val isTrending: Boolean = false,
    val stockCount: Int = 10
) {
    fun getSizes(): List<String> = sizesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    fun getColors(): List<String> = colorsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    fun getImages(): List<String> = imageUrlsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val productId: String,
    val size: String,
    val color: String,
    val quantity: Int
)

@Entity(tableName = "wishlist_items")
data class WishlistItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val productId: String
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val userEmail: String,
    val productIdsAndQtyCsv: String, // "prodId1:qty:size:color,prodId2:qty:size:color"
    val totalAmount: Double,
    val status: String, // "Pending", "Processing", "Shipped", "Delivered", "Returned"
    val timelineCsv: String, // "2026-06-16:Order Placed,2026-06-17:Processing"
    val paymentMethod: String, // "UPI", "Card", "NetBanking", "COD"
    val invoiceNo: String,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun getTimeline(): List<Pair<String, String>> {
        if (timelineCsv.isEmpty()) return emptyList()
        return timelineCsv.split(",").map {
            val parts = it.split(":")
            val date = parts.getOrNull(0) ?: ""
            val statusText = parts.getOrNull(1) ?: ""
            date to statusText
        }
    }
}

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val message: String,
    val isFromUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_recommendations")
data class AiRecommendationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val bodyType: String,
    val skinTone: String,
    val occasion: String,
    val resultText: String,
    val timestamp: Long = System.currentTimeMillis()
)
