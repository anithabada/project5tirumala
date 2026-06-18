package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.RoyalGold
import com.example.viewmodel.AppScreen
import com.example.viewmodel.TirumalaViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(viewModel: TirumalaViewModel) {
    val alphaAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(0.8f) }

    LaunchedEffect(Unit) {
        // Animate Logo fade-in and subtle zoom
        alphaAnim.animateTo(1f, animationSpec = tween(1500))
        scaleAnim.animateTo(1f, animationSpec = tween(1200))
        delay(1200)
        // Auto navigate to Auth
        viewModel.currentScreen = AppScreen.Auth
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        DeepMaroon,
                        Color(0xFF2C000B),
                        Color(0xFF130005)
                    )
                )
            )
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .width(320.dp)
                .alpha(alphaAnim.value)
        ) {
            // High-fidelity Royal Crown logo drawn via Canvas
            Canvas(
                modifier = Modifier
                    .size(100.dp)
                    .testTag("tirumala_royal_logo")
            ) {
                val width = size.width
                val height = size.height

                // Custom crown outline - represents sacred Temple hills & royal crest
                val crownPath = Path().apply {
                    moveTo(width * 0.1f, height * 0.8f)
                    lineTo(width * 0.9f, height * 0.8f)
                    lineTo(width * 0.85f, height * 0.5f)
                    lineTo(width * 0.70f, height * 0.7f)
                    lineTo(width * 0.5f, height * 0.25f) // High peak
                    lineTo(width * 0.30f, height * 0.7f)
                    lineTo(width * 0.15f, height * 0.5f)
                    close()
                }

                // Draw solid glowing background inside crown
                drawPath(
                    path = crownPath,
                    brush = Brush.radialGradient(
                        colors = listOf(RoyalGold, DeepMaroon),
                        center = Offset(width / 2, height / 2),
                        radius = width
                    ),
                    alpha = 0.4f
                )

                // Outline highlight
                drawPath(
                    path = crownPath,
                    color = RoyalGold,
                    style = Stroke(width = 4.dp.toPx())
                )

                // Golden ornamental dots on peaks
                drawCircle(color = RoyalGold, radius = 5.dp.toPx(), center = Offset(width * 0.15f, height * 0.5f))
                drawCircle(color = RoyalGold, radius = 7.dp.toPx(), center = Offset(width * 0.5f, height * 0.25f))
                drawCircle(color = RoyalGold, radius = 5.dp.toPx(), center = Offset(width * 0.85f, height * 0.5f))

                // Throne pedestal line
                drawLine(
                    color = RoyalGold,
                    start = Offset(width * 0.05f, height * 0.85f),
                    end = Offset(width * 0.95f, height * 0.85f),
                    strokeWidth = 3.dp.toPx()
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Premium Royal Serif-like text layout
            Text(
                text = "TIRUMALA",
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                color = RoyalGold,
                letterSpacing = 8.sp,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "HOUSE OF GRAND COUTURE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Light,
                color = RoyalGold.copy(alpha = 0.8f),
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Elegant micro loading indicator text
            Text(
                text = "UNLOCKING THE SHOWROOM",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.5f),
                letterSpacing = 3.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
