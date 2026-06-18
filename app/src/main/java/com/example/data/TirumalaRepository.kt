package com.example.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class TirumalaRepository(context: Context) {
    private val database = TirumalaDatabase.getDatabase(context)
    private val dao = database.tirumalaDao()
    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        // Preload default elegant luxury products if database is empty or not fully seeded with Men and Kids wear
        scope.launch {
            val existing = dao.observeAllProducts().first()
            if (existing.size < 15) {
                // Clear any outdated catalog items so the showroom refreshes perfectly
                dao.clearProducts()

                val defaultProducts = listOf(
                    ProductEntity(
                        id = "prod_saree",
                        name = "Royal Gold Kanchipuram Silk Saree",
                        category = "Women",
                        styleType = "Traditional Wear",
                        description = "An exquisite handwoven masterpiece featuring pure mulberry silk dyed in deep royal crimson, overlaid with shimmering 24-karat gold-dipped zari threads. Perfect for weddings and sacred celebrations.",
                        price = 499.00,
                        rating = 4.9f,
                        sizesCsv = "Free Size",
                        colorsCsv = "#D4AF37,#800020,#FCF9F6",
                        imageUrlsCsv = "https://images.unsplash.com/photo-1610030469668-93535c17b6b3?auto=format&fit=crop&q=80&w=800",
                        brand = "TIRUMALA Heritage",
                        isFeatured = true,
                        isTrending = true,
                        stockCount = 5
                    ),
                    ProductEntity(
                        id = "prod_sherwani",
                        name = "Imperial Maroon Velvet Sherwani",
                        category = "Men",
                        styleType = "Traditional Wear",
                        description = "Carved from premium plush velvet, this knee-length royal maroon sherwani features hand-stitched zardozi embroidery on the high collar and cuffs. Complete with matching golden churidar trousers and a silk stole.",
                        price = 599.00,
                        rating = 4.8f,
                        sizesCsv = "S,M,L,XL,XXL",
                        colorsCsv = "#800020,#D4AF37",
                        imageUrlsCsv = "https://images.unsplash.com/photo-1597983073493-88cd35cf93b0?auto=format&fit=crop&q=80&w=800",
                        brand = "TIRUMALA Heritage",
                        isFeatured = true,
                        isTrending = false,
                        stockCount = 3
                    ),
                    ProductEntity(
                        id = "prod_kundan",
                        name = "Maharani Kundan Choker Necklace Set",
                        category = "Accessories",
                        styleType = "Traditional Wear",
                        description = "A magnificent wedding jewelry set hand-crafted with precious Kundan stones, pearls, and red ruby beads, dip-plated in 24K gold. Includes a matching set of cascading jhumkas.",
                        price = 199.00,
                        rating = 4.7f,
                        sizesCsv = "Adjustable",
                        colorsCsv = "#D4AF37,#800020",
                        imageUrlsCsv = "https://images.unsplash.com/photo-1599643478518-a784e5dc4c8f?auto=format&fit=crop&q=80&w=800",
                        brand = "TIRUMALA Adornments",
                        isFeatured = false,
                        isTrending = true,
                        stockCount = 12
                    ),
                    ProductEntity(
                        id = "prod_kurta",
                        name = "Shagun Cream Linen Kurta Set",
                        category = "Men",
                        styleType = "Traditional Wear",
                        description = "An elegant, lightweight linen-silk blended kurta in rich cream, featuring gold lining buttons and a comfortable soft mandarin collar. Includes straight-fit cream pajama pants.",
                        price = 89.00,
                        rating = 4.6f,
                        sizesCsv = "M,L,XL",
                        colorsCsv = "#FFF8E7,#D4AF37",
                        imageUrlsCsv = "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?auto=format&fit=crop&q=80&w=800",
                        brand = "TIRUMALA Heritage",
                        isFeatured = false,
                        isTrending = true,
                        stockCount = 15
                    ),
                    ProductEntity(
                        id = "prod_anarkali",
                        name = "Golden Aura Organza Anarkali Suite",
                        category = "Women",
                        styleType = "Traditional Wear",
                        description = "A luxurious, floor-sweeping organza gown in cream-yellow adorned with meticulous digital gold floral sprays, featuring heavy georgette lining and a deep maroon chiffon dupatta with lace borders.",
                        price = 149.00,
                        rating = 4.5f,
                        sizesCsv = "S,M,L,XL",
                        colorsCsv = "#FCF9F6,#D4AF37,#800020",
                        imageUrlsCsv = "https://images.unsplash.com/photo-1617627143750-d86bc21e42bb?auto=format&fit=crop&q=80&w=800",
                        brand = "TIRUMALA Couture",
                        isFeatured = true,
                        isTrending = false,
                        stockCount = 8
                    ),
                    ProductEntity(
                        id = "prod_dhoti",
                        name = "Bal Gopal Silk Dhoti-Kurta (Boys)",
                        category = "Kids",
                        styleType = "Traditional Wear",
                        description = "Ultra-soft silk blend ethnic outfit for little princes. Mustard yellow buttoned kurta with rich maroon pre-stitched silk dhoti pants. Comfortable and skin-friendly elastic waistband.",
                        price = 59.00,
                        rating = 4.7f,
                        sizesCsv = "2-3Y,3-4Y,5-6Y",
                        colorsCsv = "#FFF8E7,#800020",
                        imageUrlsCsv = "https://images.unsplash.com/photo-1618244972963-dbee1a7edc95?auto=format&fit=crop&q=80&w=800",
                        brand = "TIRUMALA Little",
                        isFeatured = false,
                        isTrending = true,
                        stockCount = 10
                    ),
                    ProductEntity(
                        id = "prod_lehenga",
                        name = "Rajkumari Brocade Miniature Lehenga (Girls)",
                        category = "Kids",
                        styleType = "Traditional Wear",
                        description = "A miniature lehenga skirt crafted from crimson Banarasi brocade, paired with a royal gold choli blouse and lightweight golden dupatta. Inner liner is hypoallergenic and extremely soft.",
                        price = 79.00,
                        rating = 4.8f,
                        sizesCsv = "4-5Y,6-7Y,8-9Y",
                        colorsCsv = "#800020,#D4AF37",
                        imageUrlsCsv = "https://images.unsplash.com/photo-1595777457583-95e059d581b8?auto=format&fit=crop&q=80&w=800",
                        brand = "TIRUMALA Little",
                        isFeatured = true,
                        isTrending = false,
                        stockCount = 6
                    ),
                    ProductEntity(
                        id = "prod_kolhapuri",
                        name = "Royal Gilded Leather Kolhapuris",
                        category = "Accessories",
                        styleType = "Casual Wear",
                        description = "Genuine handcrafted leather footwear featuring beautiful gold tilla braided straps, flat cushioned soles, and elegant design accents originating from Kolhapur artisans.",
                        price = 49.00,
                        rating = 4.4f,
                        sizesCsv = "6,7,8,9,10,11",
                        colorsCsv = "#FCF9F6,#D4AF37",
                        imageUrlsCsv = "https://images.unsplash.com/photo-1543163521-1bf539c55dd2?auto=format&fit=crop&q=80&w=800",
                        brand = "TIRUMALA Adornments",
                        isFeatured = false,
                        isTrending = false,
                        stockCount = 20
                    ),
                    ProductEntity(
                        id = "prod_shirt",
                        name = "Urban Heritage Gold Button Shirt",
                        category = "Men",
                        styleType = "Casual Wear",
                        description = "A contemporary slim-fit casual shirt tailored from ultra-premium organic cotton thread. Designed in soft crimson maroon with signature polished solid gold buttons.",
                        price = 69.00,
                        rating = 4.5f,
                        sizesCsv = "M,L,XL,XXL",
                        colorsCsv = "#800020,#FCF9F6",
                        imageUrlsCsv = "https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?auto=format&fit=crop&q=80&w=800",
                        brand = "TIRUMALA Couture",
                        isFeatured = false,
                        isTrending = true,
                        stockCount = 24
                    ),
                    ProductEntity(
                        id = "prod_gown",
                        name = "Sunset Cream Draped Cocktail Gown",
                        category = "Women",
                        styleType = "Casual Wear",
                        description = "A modern asymmetrical cowl-neck formal gown, draped beautifully in pure cream crepe silk with a golden embroidered shoulder strap. A breathtaking transition of global modernism and eastern royal heritage.",
                        price = 249.00,
                        rating = 4.9f,
                        sizesCsv = "S,M,L",
                        colorsCsv = "#FFF8E7,#D4AF37",
                        imageUrlsCsv = "https://images.unsplash.com/photo-1566174053879-31528523f8ae?auto=format&fit=crop&q=80&w=800",
                        brand = "TIRUMALA Couture",
                        isFeatured = true,
                        isTrending = true,
                        stockCount = 4
                    ),
                    // -- NEW SELECTION: MEN --
                    ProductEntity(
                        id = "prod_men_jeans",
                        name = "Royal Indigo Slim-Fit Jeans",
                        category = "Men",
                        styleType = "Jeans",
                        description = "Premium hand-dyed indigo denim jeans featuring rich gold rivets and customized classic stitched pocket detailing. Offers both style and peak durability.",
                        price = 119.00,
                        rating = 4.7f,
                        sizesCsv = "30,32,34,36",
                        colorsCsv = "#1e293b,#0f172a",
                        imageUrlsCsv = "https://images.unsplash.com/photo-1542272604-787c3835535d?auto=format&fit=crop&q=80&w=800",
                        brand = "TIRUMALA Denim",
                        isFeatured = true,
                        isTrending = true,
                        stockCount = 15
                    ),
                    ProductEntity(
                        id = "prod_men_jacket",
                        name = "Crimson Velvet Bomber Jacket",
                        category = "Men",
                        styleType = "Seasonal Wear",
                        description = "Insulated plush velvet quilted bomber jacket featuring real heavy brass zipper curves. Ideal royal outerwear for cool, stylish winter evenings.",
                        price = 229.00,
                        rating = 4.8f,
                        sizesCsv = "M,L,XL",
                        colorsCsv = "#800020,#000000",
                        imageUrlsCsv = "https://images.unsplash.com/photo-1551028719-00167b16eac5?auto=format&fit=crop&q=80&w=800",
                        brand = "TIRUMALA Outerwear",
                        isFeatured = true,
                        isTrending = false,
                        stockCount = 8
                    ),
                    ProductEntity(
                        id = "prod_men_western",
                        name = "Milano Ivory Linen Blazer",
                        category = "Men",
                        styleType = "Western Wear",
                        description = "Impeccably tailored unstructured ivory-linen blazer for warm seasonal galas. Comfortable, ultra-breathable, and styled with gold inner lining margins.",
                        price = 189.00,
                        rating = 4.6f,
                        sizesCsv = "S,M,L,XL",
                        colorsCsv = "#FCF9F6,#D4AF37",
                        imageUrlsCsv = "https://images.unsplash.com/photo-1507679799987-c73779587ccf?auto=format&fit=crop&q=80&w=800",
                        brand = "TIRUMALA Modern",
                        isFeatured = false,
                        isTrending = true,
                        stockCount = 12
                    ),
                    // -- NEW SELECTION: KIDS (GIRLS & BOYS) --
                    ProductEntity(
                        id = "prod_kids_girls_floral",
                        name = "Princess Flora Organza Frock (Girls)",
                        category = "Kids",
                        styleType = "Western Wear",
                        description = "Delicate floral pink organza pastel dress with multi-layered volume. Fully lined with 100% organic combed cotton to preserve soft comfort.",
                        price = 75.00,
                        rating = 4.7f,
                        sizesCsv = "2-4Y,5-7Y,8-10Y",
                        colorsCsv = "#F472B6,#FDF2F8",
                        imageUrlsCsv = "https://images.unsplash.com/photo-1503919545889-aef636e10ad4?auto=format&fit=crop&q=80&w=800",
                        brand = "TIRUMALA Little",
                        isFeatured = true,
                        isTrending = true,
                        stockCount = 10
                    ),
                    ProductEntity(
                        id = "prod_kids_boys_velvet",
                        name = "Junior Royal Velvet Nehru Jacket (Boys)",
                        category = "Kids",
                        styleType = "Traditional Wear",
                        description = "A royal children's waist jacket cut from rich indigo blue velvet, ornamented with beautiful brass crest buttons. Complements traditional kurtas.",
                        price = 85.00,
                        rating = 4.9f,
                        sizesCsv = "3-4Y,5-6Y,7-8Y",
                        colorsCsv = "#1e3a8a,#D4AF37",
                        imageUrlsCsv = "https://images.unsplash.com/photo-1621452773781-0f992fd1f5cb?auto=format&fit=crop&q=80&w=800",
                        brand = "TIRUMALA Little",
                        isFeatured = false,
                        isTrending = true,
                        stockCount = 8
                    ),
                    ProductEntity(
                        id = "prod_kids_unisex_denim",
                        name = "Chhota Prince Denim Dungarees (Boys & Girls)",
                        category = "Kids",
                        styleType = "Jeans",
                        description = "Heavy-wash robust soft blue cotton denim overalls with shining golden metal snaps and adjustable shoulder slides. Extremely durable and playful.",
                        price = 49.00,
                        rating = 4.5f,
                        sizesCsv = "1-2Y,2-3Y,4-5Y",
                        colorsCsv = "#3b82f6,#1d4ed8",
                        imageUrlsCsv = "https://images.unsplash.com/photo-1519457431-44ccd64a579b?auto=format&fit=crop&q=80&w=800",
                        brand = "TIRUMALA Little",
                        isFeatured = true,
                        isTrending = false,
                        stockCount = 14
                    ),
                    ProductEntity(
                        id = "prod_kids_girls_parka",
                        name = "Cozy Teddy Velvet Parka Coat (Girls)",
                        category = "Kids",
                        styleType = "Seasonal Wear",
                        description = "Ultra-plush fleece lined outer parka designed with cute cartoon ears on the hood. Guaranteed to keep youngsters incredibly cozy, warm, and highly fashionable.",
                        price = 95.00,
                        rating = 4.8f,
                        sizesCsv = "4-5Y,6-7Y,8-9Y",
                        colorsCsv = "#f59e0b,#78350f",
                        imageUrlsCsv = "https://images.unsplash.com/photo-1515488042361-404e9250afef?auto=format&fit=crop&q=80&w=800",
                        brand = "TIRUMALA Little",
                        isFeatured = false,
                        isTrending = true,
                        stockCount = 6
                    )
                )
                dao.insertProducts(defaultProducts)
            }
        }
    }

    // --- AUTHENTICATION & USERS ---
    suspend fun getUserByEmail(email: String): UserEntity? = withContext(Dispatchers.IO) {
        dao.getUserByEmail(email)
    }

    fun observeUser(email: String): Flow<UserEntity?> {
        return dao.observeUserByEmail(email)
    }

    fun observeAllUsers(): Flow<List<UserEntity>> {
        return dao.getAllUsers()
    }

    suspend fun registerUser(user: UserEntity): Boolean = withContext(Dispatchers.IO) {
        if (dao.getUserByEmail(user.email) != null) {
            false // already registered
        } else {
            dao.insertUser(user)
            true
        }
    }

    suspend fun saveUser(user: UserEntity) = withContext(Dispatchers.IO) {
        dao.insertUser(user)
    }

    // --- PRODUCTS ---
    fun observeProducts(): Flow<List<ProductEntity>> {
        return dao.observeAllProducts()
    }

    suspend fun getProductById(id: String): ProductEntity? = withContext(Dispatchers.IO) {
        dao.getProductById(id)
    }

    suspend fun saveProduct(product: ProductEntity) = withContext(Dispatchers.IO) {
        dao.insertProduct(product)
    }

    suspend fun deleteProduct(id: String) = withContext(Dispatchers.IO) {
        dao.deleteProductById(id)
    }

    // --- CART ---
    fun observeCart(email: String): Flow<List<CartItemEntity>> {
        return dao.observeCart(email)
    }

    suspend fun addToCart(item: CartItemEntity) = withContext(Dispatchers.IO) {
        dao.insertCartItem(item)
    }

    suspend fun updateCartQuantity(id: Int, quantity: Int) = withContext(Dispatchers.IO) {
        dao.updateCartQuantity(id, quantity)
    }

    suspend fun removeFromCart(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteCartItem(id)
    }

    suspend fun clearCart(email: String) = withContext(Dispatchers.IO) {
        dao.clearCart(email)
    }

    // --- WISHLIST ---
    fun observeWishlist(email: String): Flow<List<WishlistItemEntity>> {
        return dao.observeWishlist(email)
    }

    suspend fun addToWishlist(email: String, productId: String) = withContext(Dispatchers.IO) {
        dao.insertWishlistItem(WishlistItemEntity(userEmail = email, productId = productId))
    }

    suspend fun removeFromWishlist(email: String, productId: String) = withContext(Dispatchers.IO) {
        dao.deleteWishlistItem(email, productId)
    }

    // --- ORDERS ---
    fun observeUserOrders(email: String): Flow<List<OrderEntity>> {
        return dao.observeUserOrders(email)
    }

    fun observeAllOrders(): Flow<List<OrderEntity>> {
        return dao.observeAllOrders()
    }

    suspend fun createOrder(order: OrderEntity) = withContext(Dispatchers.IO) {
        dao.insertOrder(order)
    }

    suspend fun updateOrderStatus(id: String, status: String, timelineCsv: String) = withContext(Dispatchers.IO) {
        dao.updateOrderStatus(id, status, timelineCsv)
    }

    // --- CHAT SYSTEM ---
    fun observeChatMessages(email: String): Flow<List<ChatMessageEntity>> {
        return dao.observeChatMessages(email)
    }

    suspend fun sendChatMessage(msg: ChatMessageEntity) = withContext(Dispatchers.IO) {
        dao.insertChatMessage(msg)
    }

    // --- AI RECOMMENDATIONS ---
    fun observeRecommendations(email: String): Flow<List<AiRecommendationEntity>> {
        return dao.observeRecommendations(email)
    }

    suspend fun saveRecommendation(rec: AiRecommendationEntity) = withContext(Dispatchers.IO) {
        dao.insertRecommendation(rec)
    }
}
