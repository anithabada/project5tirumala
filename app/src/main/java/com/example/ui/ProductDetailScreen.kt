package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Inventory
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProductEntity
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SoftCream
import com.example.viewmodel.MainTab
import com.example.viewmodel.TirumalaViewModel
import kotlinx.coroutines.launch
import androidx.compose.ui.text.style.TextAlign
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale

@Composable
fun ProductDetailScreen(viewModel: TirumalaViewModel) {
    val prod = viewModel.selectedProduct ?: return
    val scrollState = rememberScrollState()
    val wishlist by viewModel.wishlistItems.collectAsState()
    val isWishlisted = wishlist.any { it.productId == prod.id }

    val sizes = prod.getSizes()
    val colors = prod.getColors()

    var selectedSize by remember { mutableStateOf(sizes.firstOrNull() ?: "Free") }
    var selectedColor by remember { mutableStateOf(colors.firstOrNull() ?: "#FFFFFF") }
    var showAddedMessage by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftCream)
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("detail_screen_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 100.dp) // Leave blank space for bottom dock
        ) {
            // Header actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.selectedProduct = null },
                    modifier = Modifier.background(Color.White, CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = DeepMaroon)
                }

                Text(
                    text = prod.brand,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalGold,
                    letterSpacing = 2.sp,
                    fontFamily = FontFamily.Serif
                )

                Row {
                    IconButton(
                        onClick = { viewModel.toggleWishlist(prod.id) },
                        modifier = Modifier.background(Color.White, CircleShape).testTag("detail_wishlist_toggle")
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = DeepMaroon
                        )
                    }
                }
            }

            // Featured visual showcase card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(RoyalGold.copy(alpha = 0.15f), Color.Transparent)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (prod.imageUrlsCsv.startsWith("http")) {
                        AsyncImage(
                            model = prod.imageUrlsCsv,
                            contentDescription = prod.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        // Symbol icon
                        val iconSymbol = when (prod.id) {
                            "prod_saree" -> "🥻"
                            "prod_sherwani" -> "🤵"
                            "prod_kundan" -> "📿"
                            "prod_kurta" -> "🧥"
                            "prod_anarkali" -> "👗"
                            "prod_dhoti" -> "👶"
                            "prod_lehenga" -> "👧"
                            "prod_kolhapuri" -> "👞"
                            "prod_shirt" -> "👔"
                            "prod_gown" -> "👗"
                            else -> "🛍️"
                        }
                        Text(text = iconSymbol, fontSize = 120.sp)
                    }

                    // Stock marker
                    if (prod.stockCount <= 5) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(DeepMaroon)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "ONLY ${prod.stockCount} HEIRLOOMS LEFT",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
            }

            // Product Details Block
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Sizing and price Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = prod.category.uppercase() + " / " + prod.styleType.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalGold,
                        letterSpacing = 1.sp
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(RoyalGold.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(prod.rating.toString(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepMaroon)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Name
                Text(
                    text = prod.name,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = DeepMaroon,
                    lineHeight = 32.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Price display
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$${prod.price}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "VAT & Tailoring charges included",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Description
                Text(
                    text = "THE ARTISTRY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepMaroon,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = prod.description,
                    fontSize = 13.sp,
                    color = Color.DarkGray,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Size Select Header
                Text(
                    text = "SELECT PATRON FIT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepMaroon,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    sizes.forEach { size ->
                        val isSelected = size == selectedSize
                        Box(
                            modifier = Modifier
                                .size(width = 65.dp, height = 40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) DeepMaroon else Color.White)
                                .border(
                                    1.2.dp,
                                    if (isSelected) RoyalGold else Color.LightGray,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedSize = size }
                                .testTag("size_$size"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = size,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else Color.Black
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Color Select Header
                Text(
                    text = "SELECT DRAPE TINT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepMaroon,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    colors.forEach { hexColor ->
                        val isSelected = hexColor == selectedColor
                        val isHex = hexColor.startsWith("#")
                        val displayColor = if (isHex) Color(android.graphics.Color.parseColor(hexColor)) else Color.Gray

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(displayColor)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) RoyalGold else Color.LightGray,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = hexColor }
                                .testTag("color_$hexColor")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // AI stylist assistant quick consultation button
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalGold.copy(alpha = 0.12f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.chatInputText = "How should I accessorize the ${prod.name} in $selectedSize? Give me customized advice."
                            viewModel.activeTab = MainTab.CHATBOT
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Chat, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "Consult AI Stylists on how to drape this outfit",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepMaroon
                        )
                    }
                }
            }
        }

        // Bottom dock floating banner notification
        AnimatedVisibility(
            visible = showAddedMessage,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 90.dp)
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E7B34)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    "Outfit added to your Royal Trunk",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                )
            }
        }

        // Bottom sticky dock control
        Surface(
            color = Color.White,
            tonalElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(80.dp)
                .border(width = 0.8.dp, color = Color.LightGray.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Price indicator
                Column {
                    Text("ESTIMATED VALUE", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Light, letterSpacing = 1.sp)
                    Text("$${prod.price}", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                }

                // Add to Trunk trigger
                Button(
                    onClick = {
                        viewModel.addProductToCart(prod, selectedSize, selectedColor)
                        showAddedMessage = true
                        scope.launch {
                            kotlinx.coroutines.delay(2000)
                            showAddedMessage = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .width(200.dp)
                        .height(48.dp)
                        .testTag("add_to_cart_button")
                ) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ADD TO COUTURE TRUNK", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }
        }
    }
}
