package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProductEntity
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SoftCream
import com.example.viewmodel.MainTab
import com.example.viewmodel.TirumalaViewModel
import kotlinx.coroutines.delay
import coil.compose.AsyncImage

@Composable
fun HomeScreen(viewModel: TirumalaViewModel) {
    val scrollState = rememberScrollState()
    val allProducts by viewModel.allProducts.collectAsState()
    val wishlist by viewModel.wishlistItems.collectAsState()
    val user by viewModel.currentUser.collectAsState()

    // Slide carousel states
    val banners = listOf(
        Triple("MAHARANI COUTURE COLLECTION", "Pure weaves of gold and silk, curated strictly for royal occasions.", "EXPLORE DRESSES"),
        Triple("IMPERIAL Groom’s Collection", "Premium velvet and brocade Sherwanis tailored for the majestic bridegroom.", "VIEW MENSWEAR"),
        Triple("GILDED FESTIVITY MINIATURES", "Hypoallergenic, exquisitely comfortable silk attire for younger royals.", "DISCOVER KIDS")
    )
    var activeBannerIdx by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(5000)
            activeBannerIdx = (activeBannerIdx + 1) % banners.size
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftCream)
            .verticalScroll(scrollState)
            .padding(bottom = 80.dp) // Cushion for bottom bar
            .testTag("home_screen_scroll")
    ) {
        // Welcome bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Pronam,",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 1.sp
                )
                Text(
                    text = user?.fullName ?: "Royal Patron",
                    fontSize = 18.sp,
                    color = DeepMaroon,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif
                )
            }

            // Small Gold outline badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.2.dp, RoyalGold, RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (user?.role == "Admin") "VIP ADMIN" else "VIP PATRON",
                    fontSize = 9.sp,
                    color = DeepMaroon,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }

        // Quick search bar card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clickable {
                    viewModel.activeTab = MainTab.CATALOG
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = DeepMaroon)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Search handlooms, jewels, traditional wear...",
                    fontSize = 13.sp,
                    color = Color.LightGray
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Banner Carousel
        val activeBanner = banners[activeBannerIdx]
        Card(
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(horizontal = 20.dp)
                .testTag("hero_banner_carousel")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(DeepMaroon, Color(0xFF2E010C))
                        )
                    )
                    .padding(20.dp)
            ) {
                // Background subtle graphic circles
                Box(
                    modifier = Modifier
                        .size(300.dp)
                        .offset(x = 120.dp, y = (-80).dp)
                        .clip(CircleShape)
                        .background(RoyalGold.copy(alpha = 0.08f))
                )

                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "TIRUMALA EXCLUSIVE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalGold,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = activeBanner.first,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Serif,
                            color = Color.White,
                            lineHeight = 26.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeBanner.second,
                            fontSize = 11.sp,
                            color = SoftCream.copy(alpha = 0.8f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(RoyalGold)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .clickable {
                                viewModel.activeTab = MainTab.CATALOG
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = activeBanner.third,
                            fontSize = 10.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            Icons.Default.ArrowForward,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }
        }

        // Custom carousel indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            banners.forEachIndexed { i, _ ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(height = 5.dp, width = if (i == activeBannerIdx) 16.dp else 5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (i == activeBannerIdx) DeepMaroon else Color.LightGray)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Elegant Categories Shortcut List
        Text(
            text = "ROYAL DEPARTMENTS",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = DeepMaroon,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf(
                "Women" to "💃",
                "Men" to "🤵",
                "Kids" to "👶",
                "Accessories" to "👑"
            ).forEach { pair ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            viewModel.selectedCategoryFilter = pair.first
                            viewModel.activeTab = MainTab.CATALOG
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.2.dp, RoyalGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = pair.second, fontSize = 24.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = pair.first,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepMaroon
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Highlight AI Feature Hook
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepMaroon),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clickable { viewModel.activeTab = MainTab.AI_RECOMMEND }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1.3f)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(RoyalGold)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("POWERED BY GEMINI 3.1 PRO", fontSize = 8.sp, color = Color.Black, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "AI SILHOUETTE SCANNER",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = RoyalGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Model deep reasoning body scan to match royal catalog drapes perfectly.",
                        fontSize = 11.sp,
                        color = SoftCream.copy(alpha = 0.9f)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🔮", fontSize = 42.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Available Boutique Offers Card Slider
        Column {
            Text(
                text = "TIRUMALA VIP REWARD COUPE & OFFERS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = DeepMaroon,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Text(
                text = "Tap to automatically select and apply discount code to your order.",
                fontSize = 10.sp,
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 2.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    listOf(
                        Triple("TIRUMALA25", "25% VIP LOYALTY", "Premium discount for elite patrons"),
                        Triple("SHAGUN50", "20% SHAGUN COUPE", "Traditional shagun wedding reward"),
                        Triple("ROYALWELCOME", "15% FIRST DRAPE", "Warm greeting reward for new accounts"),
                        Triple("GOLDZARI", "10% GOLD THREAD", "Special Zari handloom fabrics discount")
                    ).forEach { triple ->
                        val isApplied = viewModel.appliedCoupon == triple.first
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isApplied) RoyalGold.copy(alpha = 0.25f) else Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .width(170.dp)
                                .padding(end = 12.dp)
                                .clickable {
                                    viewModel.applyCouponCode(triple.first)
                                }
                                .border(
                                    width = 1.3.dp,
                                    color = if (isApplied) RoyalGold else Color.LightGray.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    text = triple.first,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepMaroon,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = triple.second,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isApplied) DeepMaroon else Color.Gray
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = triple.third,
                                    fontSize = 9.sp,
                                    color = Color.DarkGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Featured Collection Scroll
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "FEATURED HEIRLOOMS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = DeepMaroon,
                letterSpacing = 2.sp
            )
            Text(
                text = "Show All",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = RoyalGold,
                modifier = Modifier.clickable {
                    viewModel.selectedCategoryFilter = "All"
                    viewModel.activeTab = MainTab.CATALOG
                }
            )
        }

        val featuredItems = allProducts.filter { it.isFeatured }
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(featuredItems) { prod ->
                ProductGridCard(prod = prod, isWishlisted = wishlist.any { it.productId == prod.id }, onProductClick = {
                    viewModel.selectedProduct = prod
                }, onWishlistToggle = {
                    viewModel.toggleWishlist(prod.id)
                })
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Trending Masterpieces
        Text(
            text = "TRENDING MASTERPIECES",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = DeepMaroon,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        val trendingItems = allProducts.filter { it.isTrending }
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(trendingItems) { prod ->
                ProductGridCard(prod = prod, isWishlisted = wishlist.any { it.productId == prod.id }, onProductClick = {
                    viewModel.selectedProduct = prod
                }, onWishlistToggle = {
                    viewModel.toggleWishlist(prod.id)
                })
            }
        }
    }
}

@Composable
fun ProductGridCard(
    prod: ProductEntity,
    isWishlisted: Boolean,
    onProductClick: () -> Unit,
    onWishlistToggle: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .width(160.dp)
            .clickable { onProductClick() }
            .testTag("product_card_${prod.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(Color(0xFFFCF9F6))
            ) {
                // Beautiful procedural visual represent of dress inside bounding card
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (prod.imageUrlsCsv.startsWith("http")) 0.dp else 16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(RoyalGold.copy(alpha = 0.2f), Color.Transparent)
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
                        Text(text = iconSymbol, fontSize = 56.sp)
                    }
                }

                // Heart wishlist float
                IconButton(
                    onClick = onWishlistToggle,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(32.dp)
                        .background(Color.White.copy(alpha = 0.85f), CircleShape)
                        .testTag("wishlist_heart_${prod.id}")
                ) {
                    Icon(
                        imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = DeepMaroon,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Rating tag inside card
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White.copy(alpha = 0.9f))
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(10.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(prod.rating.toString(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = prod.brand,
                    fontSize = 8.sp,
                    color = RoyalGold,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = prod.name,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepMaroon,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$${prod.price}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black
                    )
                    
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(DeepMaroon),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
