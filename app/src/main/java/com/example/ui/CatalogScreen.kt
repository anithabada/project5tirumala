package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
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
import com.example.viewmodel.TirumalaViewModel

@Composable
fun CatalogScreen(viewModel: TirumalaViewModel) {
    val allProducts by viewModel.allProducts.collectAsState()
    val wishlist by viewModel.wishlistItems.collectAsState()

    var showFilterSheet by remember { mutableStateOf(false) }
    var queryKidsSubcategory by remember { mutableStateOf("All") } // "All", "Boys", "Girls"

    LaunchedEffect(viewModel.selectedCategoryFilter) {
        queryKidsSubcategory = "All"
    }

    // Dynamic filtering calculus
    val filteredProducts = allProducts.filter { prod ->
        val matchesSearch = prod.name.contains(viewModel.searchQuery, ignoreCase = true) ||
                prod.description.contains(viewModel.searchQuery, ignoreCase = true) ||
                prod.brand.contains(viewModel.searchQuery, ignoreCase = true)

        val matchesCategory = viewModel.selectedCategoryFilter == "All" || prod.category == viewModel.selectedCategoryFilter

        val matchesPrice = prod.price >= viewModel.selectedPriceRangeFilter.start && prod.price <= viewModel.selectedPriceRangeFilter.endInclusive

        val matchesStyle = viewModel.selectedStyleFilter == "All" || prod.styleType == viewModel.selectedStyleFilter

        val matchesKidsSubcategory = if (viewModel.selectedCategoryFilter == "Kids") {
            when (queryKidsSubcategory) {
                "Boys" -> prod.name.contains("Boys", ignoreCase = true) || prod.name.contains("unisex", ignoreCase = true) || prod.name.contains("Dhoti", ignoreCase = true)
                "Girls" -> prod.name.contains("Girls", ignoreCase = true) || prod.name.contains("unisex", ignoreCase = true) || prod.name.contains("Lehenga", ignoreCase = true) || prod.name.contains("Frock", ignoreCase = true) || prod.name.contains("Parka", ignoreCase = true)
                else -> true
            }
        } else {
            true
        }

        matchesSearch && matchesCategory && matchesPrice && matchesStyle && matchesKidsSubcategory
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftCream)
            .padding(bottom = 80.dp) // Leave safety spaces for bottom tabs
            .testTag("catalog_screen_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            // Header
            Text(
                text = "TIRUMALA EXHIBITIONS",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepMaroon,
                letterSpacing = 2.sp,
                fontFamily = FontFamily.Serif,
                modifier = Modifier.padding(top = 20.dp, bottom = 4.dp)
            )

            // Search input card + Filter button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = viewModel.searchQuery,
                    onValueChange = { viewModel.searchQuery = it },
                    placeholder = { Text("Search handloom weaves, diamonds...") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("catalog_search_box")
                )

                Spacer(modifier = Modifier.width(10.dp))

                IconButton(
                    onClick = { showFilterSheet = true },
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White, RoundedCornerShape(8.dp))
                        .border(1.dp, RoyalGold, RoundedCornerShape(8.dp))
                        .testTag("show_filters_button")
                ) {
                    Icon(Icons.Default.FilterList, contentDescription = "Filters", tint = DeepMaroon)
                }
            }

            // Quick Horizontal Category Department chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Men", "Women", "Kids", "Accessories").forEach { cat ->
                    val isSelected = viewModel.selectedCategoryFilter == cat
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) DeepMaroon else Color.White)
                            .border(1.dp, if (isSelected) RoyalGold else Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            .clickable { viewModel.selectedCategoryFilter = cat }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Color.Black
                        )
                    }
                }
            }

            // Kids Wear subcategory selector
            AnimatedVisibility(visible = viewModel.selectedCategoryFilter == "Kids") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All Kids", "Boys Wear", "Girls Wear").forEach { kidsSub ->
                        val subValue = when (kidsSub) {
                            "Boys Wear" -> "Boys"
                            "Girls Wear" -> "Girls"
                            else -> "All"
                        }
                        val isSelected = queryKidsSubcategory == subValue
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) RoyalGold.copy(alpha = 0.15f) else Color.White)
                                .border(1.dp, if (isSelected) RoyalGold else Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .clickable { queryKidsSubcategory = subValue }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = kidsSub,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) DeepMaroon else Color.DarkGray
                            )
                        }
                    }
                }
            }

            // Products grid column
            if (filteredProducts.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "No Matches Found",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepMaroon
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Try relaxing your pricing or style filtration rules.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(filteredProducts) { prod ->
                        ProductGridCard(
                            prod = prod,
                            isWishlisted = wishlist.any { it.productId == prod.id },
                            onProductClick = { viewModel.selectedProduct = prod },
                            onWishlistToggle = { viewModel.toggleWishlist(prod.id) }
                        )
                    }
                }
            }
        }

        // Custom filter overlay modal bottom sheet or dialog
        if (showFilterSheet) {
            AlertDialog(
                onDismissRequest = { showFilterSheet = false },
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("SORT & FILTER ARCHIVES", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DeepMaroon, letterSpacing = 1.sp)
                        IconButton(onClick = { showFilterSheet = false }) {
                            Icon(Icons.Default.Close, contentDescription = null)
                        }
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Style code selection
                        Text("DESIGN CODES (CLOTHES TYPES)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                listOf("All", "Traditional Wear", "Casual Wear"),
                                listOf("Western Wear", "Jeans", "Seasonal Wear")
                            ).forEach { rowList ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowList.forEach { styleOption ->
                                        val isSelected = viewModel.selectedStyleFilter == styleOption
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) DeepMaroon else SoftCream)
                                                .clickable { viewModel.selectedStyleFilter = styleOption }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = styleOption.replace(" Wear", ""),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else Color.Black
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Price Slider
                        Column {
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Text("ESTIMATED LIMITS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                                Text("$${viewModel.selectedPriceRangeFilter.start.toInt()} - $${viewModel.selectedPriceRangeFilter.endInclusive.toInt()}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            RangeSlider(
                                value = viewModel.selectedPriceRangeFilter,
                                onValueChange = { range ->
                                    viewModel.selectedPriceRangeFilter = range
                                },
                                valueRange = 0f..1000f,
                                colors = SliderDefaults.colors(
                                    thumbColor = RoyalGold,
                                    activeTrackColor = DeepMaroon
                                )
                            )
                        }

                        // Reset buttons
                        TextButton(
                            onClick = {
                                viewModel.selectedStyleFilter = "All"
                                viewModel.selectedPriceRangeFilter = 0f..1000f
                                viewModel.selectedCategoryFilter = "All"
                                viewModel.searchQuery = ""
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("CLEAR ALL SHOWROOM FILTERS", color = Color.Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showFilterSheet = false },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                        modifier = Modifier.testTag("apply_filters")
                    ) {
                        Text("APPLY FILTERS")
                    }
                }
            )
        }
    }
}
