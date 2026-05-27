package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.ObsidianGlass

@Composable
fun LogoWidget(modifier: Modifier = Modifier) {
    // Breathing/pulsing animation for the AI crimson eye
    val infiniteTransition = rememberInfiniteTransition(label = "AIEye")
    val eyeGlowScale by infiniteTransition.animateFloat(
        initialValue = 4f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "EyeGlow"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF161618), MatteBlack)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF333333), Color(0xFF111111), DeepCrimson)
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // AI Glowing Eye
        Box(
            modifier = Modifier
                .size(16.dp)
                .drawBehind {
                    drawCircle(
                        color = DeepCrimson.copy(alpha = 0.3f),
                        radius = (size.width / 2) + eyeGlowScale,
                        center = center
                    )
                }
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, DeepCrimson, Color.Black)
                    )
                )
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Futuristic Sharp Brand Title
        Text(
            text = "AIZEN",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 2.sp,
            style = androidx.compose.ui.text.TextStyle(
                shadow = Shadow(
                    color = DeepCrimson.copy(alpha = 0.8f),
                    offset = Offset(0f, 0f),
                    blurRadius = 6f
                )
            )
        )

        Text(
            text = "EA",
            color = DeepCrimson,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun LargeGlowingBrainLogo(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "LargeBrain")
    
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Pulse"
    )

    val shadowBlur by infiniteTransition.animateFloat(
        initialValue = 15f,
        targetValue = 50f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ShadowBlur"
    )

    Box(
        modifier = modifier
            .size(140.dp)
            .drawBehind {
                drawCircle(
                    color = DeepCrimson.copy(alpha = 0.15f),
                    radius = (size.width / 1.8f) * pulseScale,
                )
                // Secondary core glow
                drawCircle(
                    color = DeepCrimson.copy(alpha = 0.4f),
                    radius = 35f + (pulseScale * 20f),
                )
            }
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF240404), MatteBlack)
                )
            )
            .border(1.5.dp, DeepCrimson.copy(alpha = 0.6f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        // Futuristic abstract core eye
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(4.dp, DeepCrimson, CircleShape)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "QUANT AI",
                color = DeepCrimson,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
