package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhotoAlbum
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
import com.example.data.AiRecommendationEntity
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SoftCream
import com.example.viewmodel.TirumalaViewModel
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale

@Composable
fun AiRecommenderScreen(viewModel: TirumalaViewModel) {
    val scrollState = rememberScrollState()
    val allRecs by viewModel.aiRecommendations.collectAsState()
    val allProducts by viewModel.allProducts.collectAsState()

    val bodyTypes = listOf("Hourglass (Symmetrical)", "Petite / Slim-Silhouette", "Athletic / Broad-Shoulders", "Oval / Circular Fit", "Rectangle / Tall-Symmetric")
    val skinTones = listOf("Wheatish / Warm-Golden", "Dusky / Deep-Bronze", "Fair / Cool-Blossom", "Olive / Warm-Beige")
    val occasions = listOf("Grand Wedding Evening Reception", "Sacred Temple Morning Ceremony", "Traditional Sangeet Evening Celebration", "Festive Diwali Soiree", "Global Red-Carpet Gala")

    var expandBody by remember { mutableStateOf(false) }
    var expandSkin by remember { mutableStateOf(false) }
    var expandOccasion by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftCream)
            .padding(bottom = 80.dp) // Leave blank spaces for bottom bar
            .testTag("ai_recommender_screen_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState)
        ) {
            // Screen Header
            Text(
                text = "GEMINI-AI DRAPE ADVISOR",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepMaroon,
                letterSpacing = 2.sp,
                fontFamily = FontFamily.Serif,
                modifier = Modifier.padding(top = 20.dp, bottom = 4.dp)
            )
            Text(
                text = "Deep Reason silhouette scanning matching legacy luxury couture to your bespoke body frame.",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Dynamic Scanner Simulation Window
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth().testTag("scanner_sim_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SoftCream)
                            .border(1.5.dp, RoyalGold, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        // Scan line animation simulation
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                "TIRUMALA PATRON OPTICAL CELL",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalGold,
                                letterSpacing = 2.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            if (viewModel.isScanningActive) {
                                CircularProgressIndicator(
                                    progress = { viewModel.scanningProgress },
                                    color = RoyalGold,
                                    trackColor = Color.LightGray.copy(alpha = 0.3f),
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = viewModel.photoScanStatus,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepMaroon,
                                    textAlign = TextAlign.Center
                                )
                            } else if (viewModel.scannedPhotoBase64 != null) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF1E7B34), modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(viewModel.photoScanStatus, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepMaroon, textAlign = TextAlign.Center)
                            } else {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = DeepMaroon.copy(alpha = 0.5f), modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("No Custom Silhouette Loaded", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.simulatePhotoScanning("patron_front_pose.jpg") },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepMaroon),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("trigger_front_scan")
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("FRONT SILHOUETTE", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { viewModel.simulatePhotoScanning("patron_side_pose.jpg") },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepMaroon),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PhotoAlbum, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("SIDE SILHOUETTE", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Body Profile selection cards
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("COUTURE BODY PROFILE PARAMETERS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepMaroon, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // 1. Silhouette Frame
                    Text("PATRON BODY SHAPE FRAME", fontSize = 10.sp, color = Color.Gray)
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(8.dp)).background(SoftCream).clickable { expandBody = true }.padding(12.dp)) {
                        Text(viewModel.bodyTypeInput, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        DropdownMenu(expanded = expandBody, onDismissRequest = { expandBody = false }) {
                            bodyTypes.forEach { bt ->
                                DropdownMenuItem(text = { Text(bt) }, onClick = {
                                    viewModel.bodyTypeInput = bt
                                    expandBody = false
                                })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 2. Skin tone
                    Text("PATRON COLOUR COMPLEXION TONE", fontSize = 10.sp, color = Color.Gray)
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(8.dp)).background(SoftCream).clickable { expandSkin = true }.padding(12.dp)) {
                        Text(viewModel.skinToneInput, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        DropdownMenu(expanded = expandSkin, onDismissRequest = { expandSkin = false }) {
                            skinTones.forEach { st ->
                                DropdownMenuItem(text = { Text(st) }, onClick = {
                                    viewModel.skinToneInput = st
                                    expandSkin = false
                                })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 3. Occasion
                    Text("GRAND CELEBRATION OCCASION", fontSize = 10.sp, color = Color.Gray)
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(8.dp)).background(SoftCream).clickable { expandOccasion = true }.padding(12.dp)) {
                        Text(viewModel.occasionInput, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        DropdownMenu(expanded = expandOccasion, onDismissRequest = { expandOccasion = false }) {
                            occasions.forEach { oc ->
                                DropdownMenuItem(text = { Text(oc) }, onClick = {
                                    viewModel.occasionInput = oc
                                    expandOccasion = false
                                })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (viewModel.isAiRecommendationLoading) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = DeepMaroon)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("GEMINI THROWING HEURISTIC THOUGHT LOOPS...", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                        }
                    } else {
                        Button(
                            onClick = { viewModel.scanAndRequestAiRecommendation() },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().testTag("analyse_style_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = RoyalGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("FORMULATE ROYAL RECOMMENDATION", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Display result
            val activeRecResult = viewModel.recommendationInReview
            if (activeRecResult != null) {
                StylistReportResponseView(rec = activeRecResult, productsList = allProducts, viewModel = viewModel)
            } else if (allRecs.isNotEmpty()) {
                // Preload past reports
                Text(
                    text = "PAST MASTER ADVISOR RECORDS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepMaroon,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                allRecs.forEach { rec ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { viewModel.recommendationInReview = rec }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Occasion: ${rec.occasion}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DeepMaroon)
                                Text("Frame: ${rec.bodyType} | Complexion: ${rec.skinTone}", fontSize = 10.sp, color = Color.Gray)
                            }
                            Icon(Icons.Default.History, contentDescription = null, tint = RoyalGold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StylistReportResponseView(
    rec: AiRecommendationEntity,
    productsList: List<com.example.data.ProductEntity>,
    viewModel: TirumalaViewModel
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.2.dp, RoyalGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stylist_report_view")
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ROYAL MASTER STYLIST STATEMENT", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = DeepMaroon, letterSpacing = 1.sp)

                // Render confidence score badge by custom parsing string
                val score = remember(rec.resultText) {
                    val regex = "(\\d+)%".toRegex()
                    val match = regex.find(rec.resultText)
                    match?.groups?.get(1)?.value?.toIntOrNull() ?: 95
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(RoyalGold)
                        .border(1.2.dp, DeepMaroon, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$score%", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Body text
            Text(
                text = rec.resultText,
                fontSize = 13.sp,
                color = Color.DarkGray,
                lineHeight = 20.sp,
                textAlign = TextAlign.Justify
            )

            Spacer(modifier = Modifier.height(20.dp))
            Divider(color = Color.LightGray.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(14.dp))

            // Display recommended products of Tirumala corresponding to matching types
            Text("MATCHING EXHIBITIONS FROM TIRUMALA CATALOG", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = RoyalGold, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(10.dp))

            val occasionIsWedding = rec.occasion.contains("Wedding", ignoreCase = true) || rec.occasion.contains("Sangeet", ignoreCase = true)
            val filteredMates = if (occasionIsWedding) {
                productsList.filter { it.price >= 100.0 }
            } else {
                productsList.filter { it.price < 200.0 }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredMates) { prod ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SoftCream),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .width(130.dp)
                            .clickable {
                                viewModel.selectedProduct = prod
                            }
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(90.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White, RoundedCornerShape(8.dp)),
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
                                    Text(text = iconSymbol, fontSize = 38.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(prod.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepMaroon, maxLines = 1)
                            Text("$${prod.price}", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}
