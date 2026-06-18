package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CartItemEntity
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SoftCream
import com.example.viewmodel.TirumalaViewModel
import java.text.DecimalFormat
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale

@Composable
fun CartScreen(viewModel: TirumalaViewModel) {
    val cartItems by viewModel.cartItems.collectAsState()
    val allProducts by viewModel.allProducts.collectAsState()

    var isCheckoutShowing by remember { mutableStateOf(false) }
    var selectPaymentMethod by remember { mutableStateOf("UPI") }

    val decimalFormat = remember { DecimalFormat("#.##") }

    // Pricing maths
    val subtotal = cartItems.sumOf { item ->
        val prod = allProducts.find { it.id == item.productId }
        (prod?.price ?: 0.0) * item.quantity
    }
    val deliveryFee = if (subtotal > 0.0) 25.0 else 0.0
    val tax = subtotal * 0.12 // 12% luxury luxury goods tax
    val discountAmount = subtotal * (viewModel.couponDiscountPercent / 100.0)
    val totalAmount = (subtotal + deliveryFee + tax - discountAmount).coerceAtLeast(0.0)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftCream)
            .padding(bottom = 80.dp) // Leave safety cushion for bottom tabs
            .testTag("cart_screen_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            // Screen title
            Text(
                text = "YOUR COUTURE TRUNK",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepMaroon,
                letterSpacing = 2.sp,
                fontFamily = FontFamily.Serif,
                modifier = Modifier.padding(top = 20.dp, bottom = 10.dp)
            )

            if (cartItems.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.ShoppingBag,
                        contentDescription = null,
                        tint = DeepMaroon.copy(alpha = 0.3f),
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Your Trunk is Empty",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepMaroon
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Browse the custom catalogues to curate your wardrobe.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                if (!isCheckoutShowing) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        items(cartItems) { item ->
                            val prod = allProducts.find { it.id == item.productId }
                            if (prod != null) {
                                CartRowCard(
                                    item = item,
                                    prod = prod,
                                    onIncrement = { viewModel.incrementCartQty(item) },
                                    onDecrement = { viewModel.decrementCartQty(item) },
                                    onRemove = { viewModel.removeFromCart(item.id) }
                                )
                            }
                        }

                        // Reward / Coupon Box
                        item {
                            var promoText by remember { mutableStateOf("") }
                            var couponError by remember { mutableStateOf(false) }

                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth().testTag("promo_coupon_card")
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        "COUTURE RESERVED ENSEMBLES & REWARDS",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepMaroon,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    if (viewModel.appliedCoupon == null) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedTextField(
                                                value = promoText,
                                                onValueChange = {
                                                    promoText = it
                                                    couponError = false
                                                },
                                                placeholder = { Text("Enter Promo Code", fontSize = 12.sp) },
                                                singleLine = true,
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = RoyalGold,
                                                    unfocusedBorderColor = Color.LightGray
                                                ),
                                                modifier = Modifier.weight(1f).height(50.dp).testTag("promo_input")
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Button(
                                                onClick = {
                                                    val success = viewModel.applyCouponCode(promoText)
                                                    if (!success) {
                                                        couponError = true
                                                    } else {
                                                        promoText = ""
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.height(50.dp).testTag("promo_apply_btn")
                                            ) {
                                                Text("Apply", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        if (couponError) {
                                            Text(
                                                "Invalid or Expired Coupon",
                                                color = Color.Red,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(top = 4.dp)
                                            )
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(RoyalGold.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    "ACTIVE: ${viewModel.appliedCoupon}",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = DeepMaroon
                                                )
                                                Text(
                                                    "VIP ${viewModel.couponDiscountPercent.toInt()}% Discount Applied",
                                                    fontSize = 10.sp,
                                                    color = Color.DarkGray
                                                )
                                            }
                                            Text(
                                                "REMOVE",
                                                color = Color.Red,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                modifier = Modifier.clickable { viewModel.removeCoupon() }.testTag("promo_remove_btn")
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Pricing bill summary item
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth().testTag("billing_card")
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Receipt, contentDescription = null, tint = RoyalGold)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("ROYAL TAX INVOICE PROJECTION", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepMaroon)
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                        Text("Couture Subtotal", fontSize = 13.sp, color = Color.Gray)
                                        Text("$${decimalFormat.format(subtotal)}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                    if (viewModel.appliedCoupon != null) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                            Text("Couture Promo Discount (${viewModel.couponDiscountPercent.toInt()}%)", fontSize = 13.sp, color = DeepMaroon, fontWeight = FontWeight.Medium)
                                            Text("-$${decimalFormat.format(discountAmount)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DeepMaroon)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                        Text("Luxury Goods Tax (12%)", fontSize = 13.sp, color = Color.Gray)
                                        Text("$${decimalFormat.format(tax)}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                        Text("Insured Delivery Credit", fontSize = 13.sp, color = Color.Gray)
                                        Text("$${decimalFormat.format(deliveryFee)}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Divider(color = Color.LightGray.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 12.dp))
                                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                        Text("Estimated Bill Total", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DeepMaroon)
                                        Text("$${decimalFormat.format(totalAmount)}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = DeepMaroon)
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { isCheckoutShowing = true },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("checkout_button")
                            ) {
                                Text("PROCEED TO SECURE REGISTRY", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            }
                        }
                    }
                } else {
                    // Checkout Selection Form
                    CheckoutSelectionView(
                        totalAmount = totalAmount,
                        selectedMethod = selectPaymentMethod,
                        onMethodPicked = { selectPaymentMethod = it },
                        onPurchaseConfirmed = {
                            viewModel.placeOrder(selectPaymentMethod, totalAmount)
                        },
                        onBack = { isCheckoutShowing = false }
                    )
                }
            }
        }
    }
}

@Composable
fun CartRowCard(
    item: CartItemEntity,
    prod: com.example.data.ProductEntity,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cart_item_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail box representing visual
            Box(
                modifier = Modifier
                    .size(65.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SoftCream),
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
                    Text(text = iconSymbol, fontSize = 42.sp)
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = prod.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepMaroon
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Fit tag
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.LightGray.copy(alpha = 0.3f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(item.size, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Color indicator dots
                    if (item.color.startsWith("#")) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(item.color)))
                                .border(1.dp, Color.Gray, CircleShape)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$${prod.price} each",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Light,
                    color = Color.Gray
                )
            }

            // Quantity modify panel
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onDecrement, modifier = Modifier.size(28.dp).background(SoftCream, CircleShape)) {
                        Icon(Icons.Filled.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Text(text = item.quantity.toString(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    IconButton(onClick = onIncrement, modifier = Modifier.size(28.dp).background(SoftCream, CircleShape)) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }

                IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = null, tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun CheckoutSelectionView(
    totalAmount: Double,
    selectedMethod: String,
    onMethodPicked: (String) -> Unit,
    onPurchaseConfirmed: () -> Unit,
    onBack: () -> Unit
) {
    val decimalFormat = DecimalFormat("#.##")

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("checkout_form_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                "SECURE COUTURE RECONCILIATION",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = DeepMaroon,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Dynamic card details or UPI addresses
            Text("Select payment mechanism below:", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(10.dp))

            listOf("UPI (Instantly scanned)", "Credit / Debit Card", "Net Banking", "Cash on Delivery (COD)").forEach { method ->
                val code = when {
                    method.contains("UPI") -> "UPI"
                    method.contains("Card") -> "Card"
                    method.contains("Banking") -> "NetBanking"
                    else -> "COD"
                }
                val isSelected = selectedMethod == code

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) RoyalGold.copy(alpha = 0.15f) else Color.Transparent)
                        .border(1.dp, if (isSelected) RoyalGold else Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .clickable { onMethodPicked(code) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = isSelected, onClick = { onMethodPicked(code) })
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = method, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Method details input simulations
            if (selectedMethod == "Card") {
                OutlinedTextField(
                    value = "•••• •••• •••• 7777",
                    onValueChange = {},
                    label = { Text("Secure Card Number") },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = "07/29", onValueChange = {}, label = { Text("EXP") }, readOnly = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = "•••", onValueChange = {}, label = { Text("CVV") }, readOnly = true, modifier = Modifier.weight(1f))
                }
            } else if (selectedMethod == "UPI") {
                OutlinedTextField(
                    value = "patron@tirumala",
                    onValueChange = {},
                    label = { Text("UPI Virtual Payment Address (VPA)") },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Divider(color = Color.LightGray.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("TOTAL CHARGE", fontSize = 10.sp, color = Color.Gray)
                    Text("$${decimalFormat.format(totalAmount)}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DeepMaroon)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onBack) {
                        Text("BACK", color = Color.Gray, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onPurchaseConfirmed,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("place_order_button")
                    ) {
                        Text("PLACE ORDER", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
