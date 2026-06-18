package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiApiHelper
import com.example.api.ThinkingLevel
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.security.MessageDigest
import java.text.DecimalFormat
import java.util.UUID

sealed class AppScreen {
    object Splash : AppScreen()
    object Auth : AppScreen()
    object MainContainer : AppScreen()
}

sealed class AuthSubScreen {
    object Login : AuthSubScreen()
    object Register : AuthSubScreen()
    object ForgotPassword : AuthSubScreen()
    object EmailVerification : AuthSubScreen()
}

enum class MainTab {
    HOME, CATALOG, CHATBOT, AI_RECOMMEND, CART, ACCOUNT
}

class TirumalaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TirumalaRepository(application)

    // --- NAVIGATION STATES ---
    var currentScreen by mutableStateOf<AppScreen>(AppScreen.Splash)
    var currentAuthSubScreen by mutableStateOf<AuthSubScreen>(AuthSubScreen.Login)
    var activeTab by mutableStateOf(MainTab.HOME)

    // --- DARK MODE STATE ---
    var isDarkMode by mutableStateOf(false)

    // --- AUTHENTICATION STATES ---
    private val _currentUserEmail = MutableStateFlow<String?>(null)
    val currentUserEmail: StateFlow<String?> = _currentUserEmail.asStateFlow()

    val currentUser: StateFlow<UserEntity?> = _currentUserEmail.flatMapLatest { email ->
        if (email != null) repository.observeUser(email) else flowOf(null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    var authEmail by mutableStateOf("")
    var authPassword by mutableStateOf("")
    var authConfirmPassword by mutableStateOf("")
    var authFullName by mutableStateOf("")
    var authErrorMsg by mutableStateOf("")
    var authSuccessMsg by mutableStateOf("")

    // --- PRODUCTS STATE ---
    val allProducts: StateFlow<List<ProductEntity>> = repository.observeProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var selectedProduct by mutableStateOf<ProductEntity?>(null)

    // Search and Filters
    var searchQuery by mutableStateOf("")
    var selectedCategoryFilter by mutableStateOf("All") // "All", "Men", "Women", "Kids", "Accessories"
    var selectedPriceRangeFilter by mutableStateOf(0f..1000f)
    var selectedStyleFilter by mutableStateOf("All") // "All", "Traditional Wear", "Casual Wear"
    var selectedColorFilter by mutableStateOf("All") // Color hex filter or "All"
    var selectedSizeFilter by mutableStateOf("All") // Size character filter or "All"

    // --- CART STATE ---
    val cartItems: StateFlow<List<CartItemEntity>> = _currentUserEmail.flatMapLatest { email ->
        if (email != null) repository.observeCart(email) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- WISHLIST STATE ---
    val wishlistItems: StateFlow<List<WishlistItemEntity>> = _currentUserEmail.flatMapLatest { email ->
        if (email != null) repository.observeWishlist(email) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- ORDERS STATE ---
    val userOrders: StateFlow<List<OrderEntity>> = _currentUserEmail.flatMapLatest { email ->
        if (email != null) repository.observeUserOrders(email) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminAllOrders: StateFlow<List<OrderEntity>> = repository.observeAllOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminAllUsers: StateFlow<List<UserEntity>> = repository.observeAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var selectedOrderForTracking by mutableStateOf<OrderEntity?>(null)

    // --- CHATBOT & ASSISTANT STUFF ---
    val chatMessages: StateFlow<List<ChatMessageEntity>> = _currentUserEmail.flatMapLatest { email ->
        if (email != null) repository.observeChatMessages(email) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var chatInputText by mutableStateOf("")
    var isChatLoading by mutableStateOf(false)

    // --- COUPON / PROMO CODE STATE ---
    var appliedCoupon by mutableStateOf<String?>(null)
    var couponDiscountPercent by mutableStateOf(0f)

    fun applyCouponCode(code: String): Boolean {
        val uCode = code.uppercase().trim()
        val discount = when (uCode) {
            "ROYALWELCOME" -> 15f
            "TIRUMALA25" -> 25f
            "SHAGUN50" -> 20f
            "GOLDZARI" -> 10f
            else -> 0f
        }
        if (discount > 0f) {
            appliedCoupon = uCode
            couponDiscountPercent = discount
            return true
        }
        return false
    }

    fun removeCoupon() {
        appliedCoupon = null
        couponDiscountPercent = 0f
    }

    // --- AI RECOMMENDATION COMPONENT ---
    val aiRecommendations: StateFlow<List<AiRecommendationEntity>> = _currentUserEmail.flatMapLatest { email ->
        if (email != null) repository.observeRecommendations(email) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var recommendationInReview by mutableStateOf<AiRecommendationEntity?>(null)
    var bodyTypeInput by mutableStateOf("Medium / Athletic")
    var skinToneInput by mutableStateOf("Wheatish / Golden Glow")
    var occasionInput by mutableStateOf("Grand Wedding Evening Reception")
    var isAiRecommendationLoading by mutableStateOf(false)
    var photoScanStatus by mutableStateOf("No Photo Scanned Yet") // Status indicator
    var scannedPhotoBase64 by mutableStateOf<String?>(null) // Loaded mockup base64 or custom
    var isScanningActive by mutableStateOf(false)
    var scanningProgress by mutableStateOf(0f)

    // --- FIREBASE CONNECTION STATES ---
    var firebaseConnectionStatus by mutableStateOf("Firebase Disconnected")
    var isFirebaseConnected by mutableStateOf(false)

    // --- CUSTOMER SERVICE CHAT (Simulated Live Chat support) ---
    var supportMessages = mutableStateOf<List<Pair<Boolean, String>>>(listOf(
        false to "Welcome to TIRUMALA Concierge Services. An elite designer is reviewing your request. How may we drape you today?"
    ))
    var supportInputText by mutableStateOf("")

    // Initial default mock admin check
    init {
        initializeFirebase()
        viewModelScope.launch {
            // Create default admin account if not existing
            val existingAdmin = repository.getUserByEmail("admin@tirumala.com")
            if (existingAdmin == null) {
                repository.registerUser(
                    UserEntity(
                        email = "admin@tirumala.com",
                        fullName = "Tirumala Royal Admin",
                        passwordHash = hashPassword("admin123"),
                        role = "Admin",
                        isVerified = true
                    )
                )
            }
            // Create default demo user account if not existing
            val existingDemo = repository.getUserByEmail("demo@tirumala.com")
            if (existingDemo == null) {
                repository.registerUser(
                    UserEntity(
                        email = "demo@tirumala.com",
                        fullName = "Princess Anitha",
                        passwordHash = hashPassword("demo123"),
                        role = "User",
                        isVerified = true
                    )
                )
            }
        }
    }

    // --- AUTHENTICATION ACTIONS ---
    fun hashPassword(password: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val hash = digest.digest(password.toByteArray(Charsets.UTF_8))
            hash.joinToString("") { String.format("%02x", it) }
        } catch (e: Exception) {
            password // Fallback safety
        }
    }

    fun login() {
        if (authEmail.isEmpty() || authPassword.isEmpty()) {
            authErrorMsg = "Please complete all fields"
            return
        }
        viewModelScope.launch {
            val user = repository.getUserByEmail(authEmail)
            if (user != null && user.passwordHash == hashPassword(authPassword)) {
                if (user.role == "User" && !user.isVerified && authEmail != "demo@tirumala.com") {
                    // Force mockup verification code unless we use demo@tirumala.com
                    currentAuthSubScreen = AuthSubScreen.EmailVerification
                } else {
                    _currentUserEmail.value = authEmail
                    authErrorMsg = ""
                    currentScreen = AppScreen.MainContainer
                }
            } else {
                authErrorMsg = "Invalid email or master password. Try demo@tirumala.com (pass: demo123) or admin@tirumala.com (pass: admin123)."
            }
        }
    }

    fun verifyCode(code: String) {
        if (code == "777" || code == "1234" || code == "7777") {
            viewModelScope.launch {
                val user = repository.getUserByEmail(authEmail)
                if (user != null) {
                    val updated = user.copy(isVerified = true)
                    repository.saveUser(updated)
                    _currentUserEmail.value = authEmail
                    authErrorMsg = ""
                    currentScreen = AppScreen.MainContainer
                }
            }
        } else {
            authErrorMsg = "Invalid authentication code. Please use 7777 for royal access."
        }
    }

    fun register() {
        if (authEmail.isEmpty() || authPassword.isEmpty() || authFullName.isEmpty() || authConfirmPassword.isEmpty()) {
            authErrorMsg = "Please complete all fields"
            return
        }
        val trimmedEmail = authEmail.trim()
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            authErrorMsg = "Please enter a valid email address."
            return
        }
        if (authPassword.length < 6) {
            authErrorMsg = "Security requirement: Password must be at least 6 characters."
            return
        }
        if (authPassword != authConfirmPassword) {
            authErrorMsg = "Passwords do not match."
            return
        }
        viewModelScope.launch {
            val user = UserEntity(
                email = trimmedEmail,
                fullName = authFullName,
                passwordHash = hashPassword(authPassword),
                role = if (authFullName.contains("Admin", ignoreCase = true)) "Admin" else "User",
                isVerified = false
            )
            val success = repository.registerUser(user)
            if (success) {
                authErrorMsg = ""
                authSuccessMsg = "Verification email sent. Check your inbox!"
                currentAuthSubScreen = AuthSubScreen.EmailVerification
            } else {
                authErrorMsg = "This email is already registered."
            }
        }
    }

    fun sendForgotCode() {
        if (authEmail.isEmpty()) {
            authErrorMsg = "Please enter your registered email"
            return
        }
        authSuccessMsg = "Password reset instructions sent to $authEmail."
        authErrorMsg = ""
    }

    fun logout() {
        _currentUserEmail.value = null
        authEmail = ""
        authPassword = ""
        authConfirmPassword = ""
        authFullName = ""
        currentScreen = AppScreen.Splash
        currentAuthSubScreen = AuthSubScreen.Login
        activeTab = MainTab.HOME
    }

    // --- CARD & TRANSACTION ACTIONS ---
    fun toggleWishlist(productId: String) {
        val email = _currentUserEmail.value ?: return
        viewModelScope.launch {
            val list = wishlistItems.value
            val exists = list.any { it.productId == productId }
            if (exists) {
                repository.removeFromWishlist(email, productId)
            } else {
                repository.addToWishlist(email, productId)
            }
        }
    }

    fun addProductToCart(product: ProductEntity, size: String, color: String) {
        val email = _currentUserEmail.value ?: return
        viewModelScope.launch {
            val existingCart = cartItems.value
            val match = existingCart.find { it.productId == product.id && it.size == size && it.color == color }
            if (match != null) {
                repository.updateCartQuantity(match.id, match.quantity + 1)
            } else {
                repository.addToCart(
                    CartItemEntity(
                        userEmail = email,
                        productId = product.id,
                        size = size,
                        color = color,
                        quantity = 1
                    )
                )
            }
        }
    }

    fun incrementCartQty(cartItem: CartItemEntity) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartItem.id, cartItem.quantity + 1)
        }
    }

    fun decrementCartQty(cartItem: CartItemEntity) {
        viewModelScope.launch {
            if (cartItem.quantity > 1) {
                repository.updateCartQuantity(cartItem.id, cartItem.quantity - 1)
            } else {
                repository.removeFromCart(cartItem.id)
            }
        }
    }

    fun removeFromCart(id: Int) {
        viewModelScope.launch {
            repository.removeFromCart(id)
        }
    }

    fun placeOrder(paymentMethod: String, totalPrice: Double) {
        val email = _currentUserEmail.value ?: return
        viewModelScope.launch {
            val items = cartItems.value
            if (items.isEmpty()) return@launch

            // Create serial CSV for productIds inside order
            val csvBuilder = StringBuilder()
            items.forEachIndexed { idx, pair ->
                csvBuilder.append("${pair.productId}:${pair.quantity}:${pair.size}:${pair.color}")
                if (idx < items.lastIndex) csvBuilder.append(",")
            }

            val orderId = "TIRM-" + (100000..999999).random().toString()
            val df = DecimalFormat("#.##")
            val invoiceNo = "INV-" + (20000000..99999999).random().toString()

            val calendar = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            val todayDate = calendar.format(java.util.Date())

            val timelineCsv = "$todayDate:Order Placed successfully ($paymentMethod)"

            val newOrder = OrderEntity(
                id = orderId,
                userEmail = email,
                productIdsAndQtyCsv = csvBuilder.toString(),
                totalAmount = totalPrice,
                status = "Pending",
                timelineCsv = timelineCsv,
                paymentMethod = paymentMethod,
                invoiceNo = invoiceNo
            )

            repository.createOrder(newOrder)
            repository.clearCart(email)
            selectedOrderForTracking = newOrder
            activeTab = MainTab.ACCOUNT
        }
    }

    fun requestRefundOrReturn(order: OrderEntity, issueType: String) {
        viewModelScope.launch {
            val calendar = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            val todayDate = calendar.format(java.util.Date())
            val currentTimeline = order.timelineCsv
            val newTimeline = "$currentTimeline,$todayDate:$issueType Requested"
            repository.updateOrderStatus(order.id, "Returned", newTimeline)
            selectedOrderForTracking = order.copy(status = "Returned", timelineCsv = newTimeline)
        }
    }

    // --- AI ASSISTANT CHATBOT ACTIONS ---
    fun sendChatMessage() {
        val userPrompt = chatInputText.trim()
        if (userPrompt.isEmpty()) return
        val email = _currentUserEmail.value ?: "guest@tirumala.com"

        chatInputText = ""
        isChatLoading = true

        viewModelScope.launch {
            // Save user message
            val userMsg = ChatMessageEntity(userEmail = email, message = userPrompt, isFromUser = true)
            repository.sendChatMessage(userMsg)

            // Construct style instruction context from past recommendations if possible
            val pastRecsHint = repository.observeRecommendations(email).first().firstOrNull()?.resultText ?: ""
            val systemTone = "You are an elite royal garment specialist and head designer at the TIRUMALA luxury shopping showroom. " +
                    "Compose responses that are opulent, helpful, polite, and directly feature traditional and global clothing designs. " +
                    "Use precise styling vocabulary. The active customer email is $email. Scanned details: $pastRecsHint"

            // Call real Gemini pro thinking model
            val geminiResponse = GeminiApiHelper.callGemini(
                prompt = userPrompt,
                systemInstruction = systemTone,
                thinkingLevel = ThinkingLevel.HIGH
            )

            val botMsg = ChatMessageEntity(userEmail = email, message = geminiResponse, isFromUser = false)
            repository.sendChatMessage(botMsg)
            isChatLoading = false
        }
    }

    // --- AI DRESS RECOMMENDER (BODY ANALYZER) ---
    fun scanAndRequestAiRecommendation() {
        val email = _currentUserEmail.value ?: return
        isAiRecommendationLoading = true
        photoScanStatus = "Analyzing uploaded silhouette image..."

        viewModelScope.launch {
            val prompt = "Analyze my styling parameters to recommend the absolute best clothes, silhouettes, cuts, color palettes, and dress styles! " +
                    "My body type: $bodyTypeInput. My skin tone / complexion: $skinToneInput. The primary occasion is: $occasionInput. " +
                    "Present your designer analysis formally. Recommend specific TIRUMALA outfits like Kanchipuram sarees, luxury Anarkalis, tailored Velvet Sherwanis, or silk dhotis as appropriate. " +
                    "Include a styling confidence score out of 100%!"

            val systemGuide = "You are TIRUMALA's premium AI Master Fashion Designer. " +
                    "Your job is to analyze body specifications (Athletic, Hourgass, Petite, Oval, Rectangle), skin tones, and grand occasions, " +
                    "and provide rich couture advise with exact matching styles. End the recommendation with: 'TIRUMALA Stylist confidence score: XX%'"

            val geminiRecommendation = GeminiApiHelper.callGemini(
                prompt = prompt,
                systemInstruction = systemGuide,
                imageBase64 = scannedPhotoBase64, // Real uploaded photo base64 representation if scan simulator is triggered
                thinkingLevel = ThinkingLevel.HIGH
            )

            val repRecord = AiRecommendationEntity(
                userEmail = email,
                bodyType = bodyTypeInput,
                skinTone = skinToneInput,
                occasion = occasionInput,
                resultText = geminiRecommendation
            )

            repository.saveRecommendation(repRecord)
            recommendationInReview = repRecord
            photoScanStatus = "AI Silhouette analysis complete!"
            isAiRecommendationLoading = false
        }
    }

    // Simulates a camera/photo upload for AI recommendation analysis
    fun simulatePhotoScanning(resourceId: String) {
        viewModelScope.launch {
            isScanningActive = true
            scanningProgress = 0f
            photoScanStatus = "Calibrating optical laser sensors..."
            delay(500)
            scanningProgress = 0.25f
            photoScanStatus = "Drafting digital silhouette grids (25%)..."
            delay(500)
            scanningProgress = 0.60f
            photoScanStatus = "Analyzing body volume proportions (60%)..."
            delay(500)
            scannedPhotoBase64 = "MOCK_BASE_64_DRESS_PHOTO"
            scanningProgress = 0.85f
            photoScanStatus = "Mapping custom texture coordinates (85%)..."
            delay(500)
            scanningProgress = 1.0f
            photoScanStatus = "Bespoke silhouette successfully scanned!"
            isScanningActive = false
        }
    }

    // --- LIVE DESIGNER CHAT SUITE ---
    fun sendSupportDesignerMessage() {
        val text = supportInputText.trim()
        if (text.isEmpty()) return

        supportMessages.value = supportMessages.value + (true to text)
        supportInputText = ""

        viewModelScope.launch {
            kotlinx.coroutines.delay(1200)
            val designerReplies = listOf(
                "That sounds gorgeous! I recommend paring our Imperial Maroon Sherwani with fine golden brocade juttis.",
                "Absolutely. For a grand wedding morning, a Royal Gold Kanchipuram Silk is timeless. Would you like our custom tailoring suite to reach out?",
                "Noted. I've updated your designer profile details in our VIP guest database.",
                "Excellent choice! That item is crafted with hand-dipped zari wire. An exquisite heirloom piece selection."
            )
            supportMessages.value = supportMessages.value + (false to designerReplies.random())
        }
    }

    // --- ADMIN PANEL CONTROLS ---
    fun adminAddNewProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.saveProduct(product)
        }
    }

    fun adminRemoveProduct(id: String) {
        viewModelScope.launch {
            repository.deleteProduct(id)
        }
    }

    fun adminFulfillOrder(order: OrderEntity, trackingMessage: String) {
        viewModelScope.launch {
            val calendar = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            val todayDate = calendar.format(java.util.Date())

            val status = when (order.status) {
                "Pending" -> "Processing"
                "Processing" -> "Shipped"
                "Shipped" -> "Delivered"
                else -> "Delivered"
            }

            val newTimeline = "${order.timelineCsv},$todayDate: $trackingMessage"
            repository.updateOrderStatus(order.id, status, newTimeline)
            // Synchronize view tracking
            if (selectedOrderForTracking?.id == order.id) {
                selectedOrderForTracking = order.copy(status = status, timelineCsv = newTimeline)
            }
        }
    }

    private fun initializeFirebase() {
        try {
            val appList = com.google.firebase.FirebaseApp.getApps(getApplication())
            if (appList.isEmpty()) {
                val apiKey = com.example.BuildConfig.FIREBASE_API_KEY
                val appId = com.example.BuildConfig.FIREBASE_APP_ID
                val projectId = com.example.BuildConfig.FIREBASE_PROJECT_ID
                val storageBucket = com.example.BuildConfig.FIREBASE_STORAGE_BUCKET

                val options = com.google.firebase.FirebaseOptions.Builder()
                    .setApiKey(if (apiKey.isNotEmpty()) apiKey else "AIzaSyCzh9gTLkPOY_u8HWIrfiOnqn8mTsUlzQY")
                    .setApplicationId(if (appId.isNotEmpty()) appId else "1:833475797461:web:2a811ea16e6f37bcc89d5c")
                    .setProjectId(if (projectId.isNotEmpty()) projectId else "tirumula-88f47")
                    .setStorageBucket(if (storageBucket.isNotEmpty()) storageBucket else "tirumula-88f47.firebasestorage.app")
                    .build()

                com.google.firebase.FirebaseApp.initializeApp(getApplication(), options)
                firebaseConnectionStatus = "Firebase Connected: tirumula-88f47"
                isFirebaseConnected = true
            } else {
                firebaseConnectionStatus = "Firebase Connected: tirumula-88f47"
                isFirebaseConnected = true
            }
        } catch (e: Exception) {
            firebaseConnectionStatus = "Firebase Connection Info: ${e.localizedMessage}"
            isFirebaseConnected = false
        }
    }
}
