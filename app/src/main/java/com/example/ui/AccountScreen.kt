package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.animation.animateContentSize
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.HelpCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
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
import com.example.data.OrderEntity
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SoftCream
import com.example.viewmodel.TirumalaViewModel
import java.text.DecimalFormat
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.filled.Favorite

@Composable
fun AccountScreen(viewModel: TirumalaViewModel) {
    val user by viewModel.currentUser.collectAsState()
    val orders by viewModel.userOrders.collectAsState()
    val allProducts by viewModel.allProducts.collectAsState()
    val wishlist by viewModel.wishlistItems.collectAsState()

    var showInvoiceDialog by remember { mutableStateOf<OrderEntity?>(null) }
    var activeSubView by remember { mutableStateOf("HISTORY") } // "HISTORY", "SUPPORT"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftCream)
            .padding(bottom = 80.dp) // Safety cusions
            .testTag("account_screen_root")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile banner
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = DeepMaroon,
                        modifier = Modifier.size(60.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user?.fullName ?: "VIP Patron",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepMaroon,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            text = user?.email ?: "",
                            fontSize = 12.sp,
                            color = Color.LightGray
                        )
                    }

                    IconButton(onClick = { viewModel.logout() }, modifier = Modifier.testTag("logout_button")) {
                        Icon(Icons.Default.Logout, contentDescription = "Log Out", tint = Color.Red.copy(alpha = 0.8f))
                    }
                }
            }

            // Firebase Status Dashboard Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().animateContentSize(),
                    colors = CardDefaults.cardColors(containerColor = if (viewModel.isFirebaseConnected) Color(0xFFF1FDF5) else Color(0xFFFFFBEB)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, if (viewModel.isFirebaseConnected) Color(0xFF81C784) else Color(0xFFFFB74D))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cloud,
                                contentDescription = null,
                                tint = if (viewModel.isFirebaseConnected) Color(0xFF2E7D32) else Color(0xFFD84315),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Firebase Integration",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (viewModel.isFirebaseConnected) Color(0xFF1B5E20) else Color(0xFFBF360C)
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (viewModel.isFirebaseConnected) Color(0xFF4CAF50) else Color(0xFFF44336))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (viewModel.isFirebaseConnected) "ACTIVE" else "INACTIVE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                        Text(
                            text = viewModel.firebaseConnectionStatus,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                        HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Project ID", fontSize = 10.sp, color = Color.Gray)
                                Text("tirumula-88f47", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Bucket", fontSize = 10.sp, color = Color.Gray)
                                Text("tirumula-88f47.firebasestorage.app", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("App Link ID", fontSize = 10.sp, color = Color.Gray)
                                Text("1:833475797461:web:2a811...", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                            }
                        }
                    }
                }
            }

            // Quick sub-view tabs (History vs Live support)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { activeSubView = "HISTORY" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activeSubView == "HISTORY") DeepMaroon else Color.White,
                            contentColor = if (activeSubView == "HISTORY") Color.White else Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Orders", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { activeSubView = "WISHLIST" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activeSubView == "WISHLIST") DeepMaroon else Color.White,
                            contentColor = if (activeSubView == "WISHLIST") Color.White else Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1.1f).testTag("account_wishlist_tab")
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (activeSubView == "WISHLIST") Color.White else Color.Red)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Wishlist", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { activeSubView = "SUPPORT" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activeSubView == "SUPPORT") DeepMaroon else Color.White,
                            contentColor = if (activeSubView == "SUPPORT") Color.White else Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1.1f).testTag("live_designer_support_tab")
                    ) {
                        Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Stylist", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (activeSubView == "HISTORY") {
                // Tracking Timeline display if there is a pending active track
                val trackingOrder = viewModel.selectedOrderForTracking
                if (trackingOrder != null) {
                    item {
                        OrderTrackingTimelineCard(order = trackingOrder, onRefundRequest = {
                            viewModel.requestRefundOrReturn(trackingOrder, "Refund & Return")
                        })
                    }
                }

                // Header list title
                item {
                    Text(
                        text = "YOUR HISTORIC PURCHASES",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepMaroon,
                        letterSpacing = 1.5.sp
                    )
                }

                if (orders.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "No prior order logs found in our couture registry.",
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                color = Color.Gray,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp)
                            )
                        }
                    }
                } else {
                    items(orders) { order ->
                        OrderHistoryRowCard(
                            order = order,
                            productsList = allProducts,
                            onTrackClicked = {
                                viewModel.selectedOrderForTracking = order
                            },
                            onDownloadInvoice = {
                                showInvoiceDialog = order
                            }
                        )
                    }
                }
            } else if (activeSubView == "WISHLIST") {
                val favoritedProducts = allProducts.filter { prod -> wishlist.any { it.productId == prod.id } }

                item {
                    Text(
                        text = "YOUR WISHLISTED COUTURE WARDROBE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepMaroon,
                        letterSpacing = 1.5.sp
                    )
                }

                if (favoritedProducts.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth().testTag("empty_wishlist_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("❤️", fontSize = 42.sp)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    "No handlooms in your wishlist yet.",
                                    fontSize = 13.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(favoritedProducts) { prod ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.selectedProduct = prod
                                }
                                .testTag("wishlist_item_${prod.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(8.dp))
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
                                        Text("👗", fontSize = 32.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DeepMaroon)
                                    Text("$${prod.price}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = RoyalGold)
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                IconButton(
                                    onClick = { viewModel.toggleWishlist(prod.id) },
                                    modifier = Modifier.testTag("unwish_button_${prod.id}")
                                ) {
                                    Icon(Icons.Default.Favorite, contentDescription = "Unfavorite", tint = Color.Red)
                                }
                            }
                        }
                    }
                }
            } else {
                // LIVE SERVICE STYLIST DIALOGS
                item {
                    LiveConciergeServiceLayout(viewModel = viewModel)
                }
            }
        }
    }

    // Invoice Certificate Dialog popup
    val invoiceToPreview = showInvoiceDialog
    if (invoiceToPreview != null) {
        val formats = remember { DecimalFormat("#.##") }
        AlertDialog(
            onDismissRequest = { showInvoiceDialog = null },
            title = {
                Text(
                    "TIRUMALA COUTURE RECEIPT",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepMaroon,
                    letterSpacing = 1.sp
                )
            },
            text = {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SoftCream),
                    border = BorderStroke(1.2.dp, RoyalGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("INVOICE NO: ${invoiceToPreview.invoiceNo}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("ORDER ID: ${invoiceToPreview.id}", fontSize = 10.sp, color = Color.Gray)
                        Text("ACCOUNT: ${invoiceToPreview.userEmail}", fontSize = 10.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Divider(color = RoyalGold)
                        Spacer(modifier = Modifier.height(8.dp))

                        val pairs = invoiceToPreview.productIdsAndQtyCsv.split(",").filter { it.isNotEmpty() }
                        pairs.forEach { pCsv ->
                            val parts = pCsv.split(":")
                            val pId = parts.getOrNull(0) ?: ""
                            val pQty = parts.getOrNull(1)?.toIntOrNull() ?: 1
                            val pSize = parts.getOrNull(2) ?: "Fit"
                            val pColor = parts.getOrNull(3) ?: "Tint"

                            val itemProd = allProducts.find { it.id == pId }
                            if (itemProd != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${itemProd.name} ($pSize x$pQty)", fontSize = 11.sp, color = Color.Black)
                                    Text("$${formats.format(itemProd.price * pQty)}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Divider(color = Color.LightGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text("Luxury Tax (12%) Included", fontSize = 11.sp, color = Color.Gray)
                            Text("Total Paid: $${formats.format(invoiceToPreview.totalAmount)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DeepMaroon)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Certified Authentic Handloom Weaving by TIRUMALA House, Banaras & Kanchipuram showrooms.",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Light,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showInvoiceDialog = null },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                ) {
                    Text("CLOSE CERTIFICATE")
                }
            }
        )
    }
}

@Composable
fun OrderTrackingTimelineCard(order: OrderEntity, onRefundRequest: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocalShipping, contentDescription = null, tint = RoyalGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "CONCIERGE COUTURE TRACKING",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepMaroon,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text("ORDER: ${order.id}", fontSize = 11.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(16.dp))

            // Traditional milestone timeline
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val milestones = listOf(
                    "Order Placed" to "Couture selection registered in the central vault database",
                    "Processing" to "Royal tailors adjusting fit and embroidery detailing",
                    "Shipped" to "Secured transit vehicle departing showroom docks",
                    "Delivered" to "Placed into VIP Patron hands with physical authentication tag"
                )

                val activeStatusIdx = when (order.status) {
                    "Pending" -> 0
                    "Processing" -> 1
                    "Shipped" -> 2
                    "Delivered" -> 3
                    else -> 3 // Returned/Refunded
                }

                milestones.forEachIndexed { idx, milestone ->
                    val isCompleted = idx <= activeStatusIdx
                    val isCurrent = idx == activeStatusIdx

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isCompleted) DeepMaroon else Color.LightGray
                                    )
                                    .border(
                                        width = if (isCurrent) 2.dp else 0.dp,
                                        color = if (isCurrent) RoyalGold else Color.Transparent,
                                        shape = CircleShape
                                    )
                            )
                            if (idx < milestones.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(24.dp)
                                        .background(if (idx < activeStatusIdx) DeepMaroon else Color.LightGray)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = milestone.first,
                                fontSize = 12.sp,
                                fontWeight = if (isCompleted) FontWeight.Bold else FontWeight.Normal,
                                color = if (isCompleted) DeepMaroon else Color.Gray
                            )
                            Text(
                                text = milestone.second,
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }

            // Refund request button
            if (order.status != "Returned") {
                Spacer(modifier = Modifier.height(20.dp))
                OutlinedButton(
                    onClick = onRefundRequest,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                    border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("return_refund_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Red)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Request return & refund of this order", fontSize = 11.sp, color = Color.Red)
                }
            } else {
                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Red.copy(alpha = 0.1f))
                        .padding(12.dp)
                ) {
                    Text(
                        "Refund Request Initiated. Credited back to UPI/Card vaults within 12 showroom hours.",
                        color = Color.Red,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun OrderHistoryRowCard(
    order: OrderEntity,
    productsList: List<com.example.data.ProductEntity>,
    onTrackClicked: () -> Unit,
    onDownloadInvoice: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ID: ${order.id}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepMaroon
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            when (order.status) {
                                "Pending" -> Color(0xFFE5C158).copy(alpha = 0.15f)
                                "Processing" -> DeepMaroon.copy(alpha = 0.1f)
                                "Shipped" -> Color.Blue.copy(alpha = 0.1f)
                                "Delivered" -> Color(0xFF1E7B34).copy(alpha = 0.12f)
                                else -> Color.Red.copy(alpha = 0.12f)
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = order.status.uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = when (order.status) {
                            "Pending" -> Color(0xFF6E4E00)
                            "Processing" -> DeepMaroon
                            "Shipped" -> Color.Blue
                            "Delivered" -> Color(0xFF165B25)
                            else -> Color.Red
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Products titles
            val pairs = order.productIdsAndQtyCsv.split(",").filter { it.isNotEmpty() }
            pairs.forEach { pCsv ->
                val pId = pCsv.split(":").getOrNull(0) ?: ""
                val pQty = pCsv.split(":").getOrNull(1)?.toIntOrNull() ?: 1
                val itemProd = productsList.find { it.id == pId }
                if (itemProd != null) {
                    Text(
                        text = "• ${itemProd.name} (QTY: $pQty)",
                        fontSize = 11.sp,
                        color = Color.DarkGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Invoice Value: $${order.totalAmount}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onDownloadInvoice, modifier = Modifier.size(32.dp).background(SoftCream, CircleShape)) {
                        Icon(Icons.Default.Download, contentDescription = "Invoice Certificate", tint = DeepMaroon, modifier = Modifier.size(16.dp))
                    }

                    Button(
                        onClick = onTrackClicked,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("TRACK STATUS", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun LiveConciergeServiceLayout(viewModel: TirumalaViewModel) {
    val messages by viewModel.supportMessages

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.HelpCenter, contentDescription = null, tint = RoyalGold)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "CONCIERGE DESIGNER DESK (LIVE)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepMaroon,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Chat column
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(0.8.dp, Color.LightGray, RoundedCornerShape(12.dp))
                    .background(SoftCream)
                    .padding(10.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages) { msg ->
                        val isUser = msg.first
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (isUser) 12.dp else 0.dp,
                                            bottomEnd = if (isUser) 0.dp else 12.dp
                                        )
                                    )
                                    .background(if (isUser) DeepMaroon else Color.White)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = msg.second,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isUser) Color.White else Color.Black
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Input Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = viewModel.supportInputText,
                    onValueChange = { viewModel.supportInputText = it },
                    placeholder = { Text("Request custom fit custom lengths...") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = DeepMaroon),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("support_chat_input")
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = { viewModel.sendSupportDesignerMessage() },
                    modifier = Modifier
                        .background(DeepMaroon, CircleShape)
                        .testTag("send_support_msg_button")
                ) {
                    Icon(Icons.Filled.Send, contentDescription = "Send", tint = Color.White)
                }
            }
        }
    }
}
