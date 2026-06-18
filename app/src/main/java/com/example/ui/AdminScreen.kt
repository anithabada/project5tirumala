package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.SettingsBackupRestore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrderEntity
import com.example.data.ProductEntity
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SoftCream
import com.example.viewmodel.TirumalaViewModel
import java.text.DecimalFormat

@Composable
fun AdminScreen(viewModel: TirumalaViewModel) {
    var adminActiveTab by remember { mutableStateOf("DASHBOARD") } // "DASHBOARD", "ORDERS", "INVENTORY"
    val scrollState = rememberScrollState()

    val orders by viewModel.adminAllOrders.collectAsState()
    val users by viewModel.adminAllUsers.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftCream)
            .padding(bottom = 80.dp) // Leave safety cushion for bottom bar
            .testTag("admin_screen_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            // Screen Header
            Row(
                modifier = Modifier
                    .fillHorizontalInflow()
                    .padding(top = 20.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ROYAL CONTROLLER",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepMaroon,
                        letterSpacing = 1.5.sp,
                        fontFamily = FontFamily.Serif
                    )
                    Text(
                        text = "Executive management console for TIRUMALA showrooms.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                // Small badge back button to guest login
                TextButton(onClick = { viewModel.logout() }) {
                    Text("Exit Console", color = Color.Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Tabs Selector Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "DASHBOARD" to Icons.Default.Analytics,
                    "ORDERS" to Icons.Default.ListAlt,
                    "INVENTORY" to Icons.Default.Inventory
                ).forEach { pair ->
                    val isSelected = adminActiveTab == pair.first
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) DeepMaroon else Color.White)
                            .border(1.dp, if (isSelected) RoyalGold else Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .clickable { adminActiveTab = pair.first }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(pair.second, contentDescription = null, tint = if (isSelected) RoyalGold else Color.Gray, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = pair.first,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else Color.Black
                            )
                        }
                    }
                }
            }

            // Tab rendering
            when (adminActiveTab) {
                "DASHBOARD" -> AdminDashboardMetrics(orders = orders)
                "ORDERS" -> AdminOrdersManager(orders = orders, onFulfill = { ord, msg ->
                    viewModel.adminFulfillOrder(ord, msg)
                })
                "INVENTORY" -> AdminInventoryCreator(onAddProduct = { prod ->
                    viewModel.adminAddNewProduct(prod)
                })
            }
        }
    }
}

private fun Modifier.fillHorizontalInflow(): Modifier = this.fillMaxWidth()

@Composable
fun AdminDashboardMetrics(orders: List<OrderEntity>) {
    val formats = remember { DecimalFormat("#.##") }
    val totalRevenue = orders.sumOf { it.totalAmount }
    val pendingAmount = orders.filter { it.status == "Pending" || it.status == "Processing" }.sumOf { it.totalAmount }
    val successfulCount = orders.filter { it.status == "Delivered" }.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // High fidelity numerical cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Rev Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("TOTAL REVENUE", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("$${formats.format(totalRevenue)}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = DeepMaroon)
                }
            }

            // Pending amount
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("PENDING SECURES", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("$${formats.format(pendingAmount)}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF6E4E00))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Orders total
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("SECURE TRANSACTIONS", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("${orders.size} Orders", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = DeepMaroon)
                }
            }

            // Successful delivers
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("DELIVERED ESCORTS", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("$successfulCount Handed", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E7B34))
                }
            }
        }

        // Custom drawn Canvas analytics graph representing monthly revenues
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().testTag("canvas_analytical_chart")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("REVENUE MOUNT PROGRESSION (USD)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepMaroon, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(16.dp))

                // Canvas line chart
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                ) {
                    val width = size.width
                    val height = size.height

                    // Drawing background grids
                    val rowsCount = 4
                    val rowSpacing = height / rowsCount
                    for (i in 0..rowsCount) {
                        drawLine(
                            color = Color.LightGray.copy(alpha = 0.4f),
                            start = Offset(0f, i * rowSpacing),
                            end = Offset(width, i * rowSpacing),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Plotting revenue lines
                    val dataPoints = listOf(
                        Offset(width * 0.1f, height * 0.8f),   // Jan
                        Offset(width * 0.3f, height * 0.7f),   // Feb
                        Offset(width * 0.5f, height * 0.45f),  // Mar
                        Offset(width * 0.7f, height * 0.55f),  // Apr
                        Offset(width * 0.9f, height * 0.25f)   // May (Highest)
                    )

                    // Draw connections
                    for (i in 0 until dataPoints.lastIndex) {
                        drawLine(
                            color = DeepMaroon,
                            start = dataPoints[i],
                            end = dataPoints[i + 1],
                            strokeWidth = 3.dp.toPx()
                        )
                    }

                    // Draw gold dots highlights
                    dataPoints.forEach { pt ->
                        drawCircle(color = RoyalGold, radius = 5.dp.toPx(), center = pt)
                        drawCircle(color = DeepMaroon, radius = 5.dp.toPx(), center = pt, style = Stroke(width = 1.5.dp.toPx()))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("Jan", "Feb", "Mar", "Apr", "May").forEach { m ->
                        Text(m, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminOrdersManager(orders: List<OrderEntity>, onFulfill: (OrderEntity, String) -> Unit) {
    if (orders.isEmpty()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "No client orders filed in the central database.",
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                color = Color.Gray,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp)
            )
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(orders) { order ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_order_${order.id}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                            Column {
                                Text("ORDER: ${order.id}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DeepMaroon)
                                Text("CLIENT: ${order.userEmail}", fontSize = 10.sp, color = Color.Gray)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(RoyalGold.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(order.status.uppercase(), fontSize = 8.sp, fontWeight = FontWeight.Bold, color = DeepMaroon)
                            }
                        }

                        Divider(color = Color.LightGray.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 10.dp))

                        Text("Total Bill Details: $${order.totalAmount}", fontSize = 11.sp, fontWeight = FontWeight.Bold)

                        Spacer(modifier = Modifier.height(10.dp))

                        if (order.status != "Delivered" && order.status != "Returned") {
                            Button(
                                onClick = {
                                    val nextMsg = when (order.status) {
                                        "Pending" -> "Showroom artisans began adjusting thread works."
                                        "Processing" -> "Secured vehicle dispatched with active guards."
                                        else -> "Couture safely escrowed at client vestibule."
                                    }
                                    onFulfill(order, nextMsg)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = when (order.status) {
                                        "Pending" -> "START DETAILED TAILORING"
                                        "Processing" -> "SHIP WITH TRANSIT ESCORT"
                                        else -> "MARK HAND-DELIVERED"
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(SoftCream)
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Order cycle completely closed.",
                                    fontSize = 10.sp,
                                    color = Color.DarkGray,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminInventoryCreator(onAddProduct: (ProductEntity) -> Unit) {
    var name by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Women") }
    val categories = listOf("Men", "Women", "Kids", "Accessories")
    var styleType by remember { mutableStateOf("Traditional Wear") }
    var description by remember { mutableStateOf("") }

    var successMessage by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("INTRODUCE NEW MERCHANDISE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepMaroon, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Merchandise Title") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = DeepMaroon),
                    modifier = Modifier.fillMaxWidth().testTag("admin_product_name_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Price (USD)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = DeepMaroon),
                    modifier = Modifier.fillMaxWidth().testTag("admin_product_price_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Department category:", fontSize = 10.sp, color = Color.Gray)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { cat ->
                        val isSelected = category == cat
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) DeepMaroon else SoftCream)
                                .clickable { category = cat }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(cat, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else Color.Black)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = styleType,
                    onValueChange = { styleType = it },
                    label = { Text("Style Type (Traditional / Casual Wear)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = DeepMaroon),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Opulent Slogan / Description") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = DeepMaroon),
                    modifier = Modifier.fillMaxWidth().height(100.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                AnimatedVisibility(visible = successMessage) {
                    Text(
                        "Merchandise registered inside SQLite central ledger!",
                        color = Color(0xFF1E7B34),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )
                }

                Button(
                    onClick = {
                        val pPrice = priceStr.toDoubleOrNull() ?: 199.00
                        val newProd = ProductEntity(
                            id = "prod_" + (1000..9999).random().toString(),
                            name = name,
                            category = category,
                            styleType = styleType,
                            description = description,
                            price = pPrice,
                            rating = 4.7f,
                            sizesCsv = "S,M,L,XL",
                            colorsCsv = "#800020,#D4AF37",
                            imageUrlsCsv = "ic_default",
                            isFeatured = true,
                            isTrending = true
                        )
                        onAddProduct(newProd)
                        successMessage = true
                        name = ""
                        priceStr = ""
                        description = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_add_product_submit")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = RoyalGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PUBLISH UNTO ACTIVE CATALOG", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
