package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SoftCream
import com.example.viewmodel.MainTab
import com.example.viewmodel.TirumalaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainer(viewModel: TirumalaViewModel) {
    val cart by viewModel.cartItems.collectAsState()
    val user by viewModel.currentUser.collectAsState()

    var showAdminView by remember { mutableStateOf(false) }

    // Overlaid route layout if product is actively selected
    if (viewModel.selectedProduct != null) {
        ProductDetailScreen(viewModel = viewModel)
    } else {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = if (showAdminView) "TIRUMALA CONSOLE" else "TIRUMALA",
                            fontSize = 20.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepMaroon,
                            letterSpacing = 4.sp
                        )
                    },
                    navigationIcon = {
                        // Golden crown insignia brand logo
                        Box(
                            modifier = Modifier
                                .padding(start = 16.dp)
                                .size(32.dp)
                                .clip(CircleShape)
                                .border(1.2.dp, RoyalGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.ic_logo),
                                contentDescription = "Tirumala Crest Logo",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    },
                    actions = {
                        // Admin Mode toggle for admin profiles
                        if (user?.role == "Admin") {
                            IconButton(
                                onClick = { showAdminView = !showAdminView },
                                modifier = Modifier.testTag("admin_toggle_icon")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = "Admin View",
                                    tint = if (showAdminView) RoyalGold else DeepMaroon
                                )
                            }
                        }

                        // Live Firebase connection badge
                        Box(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (viewModel.isFirebaseConnected) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                                .border(1.dp, if (viewModel.isFirebaseConnected) Color(0xFF81C784) else Color(0xFFE57373), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (viewModel.isFirebaseConnected) Color(0xFF4CAF50) else Color(0xFFF44336))
                            )
                        }

                        // Theme Mode Switch icon picker
                        IconButton(onClick = { viewModel.isDarkMode = !viewModel.isDarkMode }) {
                            Icon(
                                imageVector = if (viewModel.isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle Dark Mode",
                                tint = DeepMaroon
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = SoftCream
                    )
                )
            },
            bottomBar = {
                if (!showAdminView) {
                    NavigationBar(
                        containerColor = Color.White,
                        tonalElevation = 8.dp,
                        modifier = Modifier.testTag("main_navigation_bar")
                    ) {
                        val items = listOf(
                            Triple(MainTab.HOME, "Home", Icons.Default.Home),
                            Triple(MainTab.CATALOG, "Exhibition", Icons.Default.Category),
                            Triple(MainTab.CHATBOT, "Stylist Bot", Icons.Default.AutoAwesome),
                            Triple(MainTab.AI_RECOMMEND, "AI Frame", Icons.Default.CameraAlt),
                            Triple(MainTab.CART, "Trunk", Icons.Default.ShoppingCart),
                            Triple(MainTab.ACCOUNT, "Couture VIP", Icons.Default.Person)
                        )

                        items.forEach { (tab, label, icon) ->
                            val isSelected = viewModel.activeTab == tab
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { viewModel.activeTab = tab },
                                icon = {
                                    Box {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = label,
                                            tint = if (isSelected) DeepMaroon else Color.Gray
                                        )

                                        // Render shopping numeric counter tag if cart isn't empty on CART tab
                                        if (tab == MainTab.CART && cart.isNotEmpty()) {
                                            val qtyCount = cart.sumOf { it.quantity }
                                            Box(
                                                modifier = Modifier
                                                    .offset(x = 12.dp, y = (-10).dp)
                                                    .size(17.dp)
                                                    .clip(CircleShape)
                                                    .background(RoyalGold)
                                                    .border(0.8.dp, DeepMaroon, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = qtyCount.toString(),
                                                    color = Color.Black,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) DeepMaroon else Color.Gray
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = RoyalGold.copy(alpha = 0.35f)
                                )
                            )
                        }
                    }
                }
            },
            containerColor = SoftCream,
            modifier = Modifier.testTag("root_main_scaffold")
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showAdminView) {
                    AdminScreen(viewModel = viewModel)
                } else {
                    when (viewModel.activeTab) {
                        MainTab.HOME -> HomeScreen(viewModel = viewModel)
                        MainTab.CATALOG -> CatalogScreen(viewModel = viewModel)
                        MainTab.CHATBOT -> ChatbotScreen(viewModel = viewModel)
                        MainTab.AI_RECOMMEND -> AiRecommenderScreen(viewModel = viewModel)
                        MainTab.CART -> CartScreen(viewModel = viewModel)
                        MainTab.ACCOUNT -> AccountScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
