package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TirumalaDao {
    // --- USER CRUD ---
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    fun observeUserByEmail(email: String): Flow<UserEntity?>

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    // --- PRODUCT CRUD ---
    @Query("SELECT * FROM products")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Query("DELETE FROM products")
    suspend fun clearProducts()

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProductById(id: String)

    // --- CART ---
    @Query("SELECT * FROM cart_items WHERE userEmail = :email")
    fun observeCart(email: String): Flow<List<CartItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(item: CartItemEntity)

    @Query("UPDATE cart_items SET quantity = :qty WHERE id = :id")
    suspend fun updateCartQuantity(id: Int, qty: Int)

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun deleteCartItem(id: Int)

    @Query("DELETE FROM cart_items WHERE userEmail = :email")
    suspend fun clearCart(email: String)

    // --- WISHLIST ---
    @Query("SELECT * FROM wishlist_items WHERE userEmail = :email")
    fun observeWishlist(email: String): Flow<List<WishlistItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWishlistItem(item: WishlistItemEntity)

    @Query("DELETE FROM wishlist_items WHERE userEmail = :email AND productId = :productId")
    suspend fun deleteWishlistItem(email: String, productId: String)

    // --- ORDERS ---
    @Query("SELECT * FROM orders WHERE userEmail = :email ORDER BY timestamp DESC")
    fun observeUserOrders(email: String): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun observeAllOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Query("UPDATE orders SET status = :status, timelineCsv = :timelineCsv WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: String, status: String, timelineCsv: String)

    // --- CHAT MESSAGE ---
    @Query("SELECT * FROM chat_messages WHERE userEmail = :email ORDER BY timestamp ASC")
    fun observeChatMessages(email: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(msg: ChatMessageEntity)

    // --- AI RECOMMENDATIONS ---
    @Query("SELECT * FROM ai_recommendations WHERE userEmail = :email ORDER BY timestamp DESC")
    fun observeRecommendations(email: String): Flow<List<AiRecommendationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecommendation(rec: AiRecommendationEntity)
}
