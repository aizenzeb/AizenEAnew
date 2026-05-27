package com.example.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LiquidityPool
import com.example.data.model.MarketAsset
import com.example.ui.theme.*
import com.example.viewmodel.EcosystemViewModel
import java.util.Locale

@Composable
fun FractalEngineScreen(
    viewModel: EcosystemViewModel,
    modifier: Modifier = Modifier
) {
    val selectedAsset by viewModel.selectedAsset.collectAsState()
    val pools by viewModel.liquidityPools.collectAsState()
    val activeTf by viewModel.selectedTimeframe.collectAsState()

    val timeframes = listOf(
        Pair("3M", "Macro Secular direction & high volume anchors"),
        Pair("Monthly", "Main trend dealing ranges and FVG blocks"),
        Pair("Weekly", "Swing institutional objectives & structural shifts"),
        Pair("Daily", "Dealing Range setups & Daily bias boundaries"),
        Pair("H4", "Swing market structure breaks (BOS) & liquidity"),
        Pair("H1", "Intraday trend alignment & mitigation points"),
        Pair("M15", "Confirmation patterns (MSS/CISD) & imbalances"),
        Pair("M5", "Sniper entry execution & stop hunt shelters")
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Core Header
        item {
            Column {
                Text(
                    text = "A.I. FRACTAL MATRIX",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Top-Down multi-timeframe structural mapping",
                    color = MutedSlate,
                    fontSize = 11.sp
                )
            }
        }

        // 1. Timeframe selection hierarchy flow
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianGlass, RoundedCornerShape(14.dp))
                    .border(1.dp, Color(0xFF222222), RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = "SELECT ANALYSIS FRACTAL LAYER",
                    color = DeepCrimson,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                // High-fidelity cascade list of timeframes
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    timeframes.forEach { (tf, desc) ->
                        val isCurrent = tf == activeTf
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isCurrent) Color(0xFF1B0C0E) else Color.Transparent)
                                .border(
                                    width = 1.dp,
                                    color = if (isCurrent) DeepCrimson else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { viewModel.setTimeframe(tf) }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(if (isCurrent) DeepCrimson else Color(0xFF222222)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tf[0].toString(),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tf,
                                    color = if (isCurrent) DeepCrimson else Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = desc,
                                    color = MutedSlate,
                                    fontSize = 10.sp
                                )
                            }

                            if (isCurrent) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Active Filter",
                                    tint = DeepCrimson,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Premium & Discount arrays (dealing range analysis)
        item {
            selectedAsset?.let { asset ->
                PremiumDiscountArraysVisualizer(asset = asset)
            }
        }

        // 3. Session Liquidity Model (Asia, London, New York)
        item {
            SessionLiquidityModelWidget()
        }

        // 4. Detected structural liquidity pools
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianGlass, RoundedCornerShape(14.dp))
                    .border(1.dp, Color(0xFF222222), RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = "ENGINEERED LIQUIDITY POOLS",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                pools.forEach { p ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (p.description.contains("Buy-Side")) BullishSMC else BearishSMC)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(p.description, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Frame: ${p.timeframe} pool", color = MutedSlate, fontSize = 10.sp)
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = String.format(Locale.US, "%.4f", p.price),
                                color = GoldAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Strength: ${(p.strength * 100f).toInt()}%",
                                color = MutedSlate,
                                fontSize = 9.sp
                            )
                        }
                    }
                    HorizontalDivider(color = Color(0xFF222222), thickness = 0.5.dp)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun PremiumDiscountArraysVisualizer(asset: MarketAsset) {
    // Premium and Discount logic uses daily Pivot and high/low ranges
    val midpoint = asset.dailyPivot
    val isBuyCheap = asset.price < midpoint

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianGlass, RoundedCornerShape(14.dp))
            .border(1.dp, Color(0xFF222222), RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${asset.symbol} DEALING RANGE ARRAYS",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Surface(
                color = if (isBuyCheap) BullishSMC.copy(alpha = 0.15f) else BearishSMC.copy(alpha = 0.15f),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = if (isBuyCheap) "DISCOUNT ZONE (CHEAP)" else "PREMIUM ZONE (EXPENSIVE)",
                    color = if (isBuyCheap) BullishSMC else BearishSMC,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Premium block
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF200C0E))
                .border(width = 1.dp, color = BearishSMC.copy(alpha = 0.3f), shape = RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("PREMIUM ARRAYS [0.5 - 1.0]", color = BearishSMC, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("R2: ${String.format(Locale.US, "%.4f", asset.r2)}", color = MutedSlate, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            }
            Text(
                text = "Hedge funds and institutions initiate short distributions inside this expensive territory. Avoid taking fresh longs here.",
                color = Color.LightGray,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Equilibrium line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            HorizontalDivider(color = Color(0xFF444444), thickness = 1.dp)
            Surface(
                color = Color.Black,
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, Color.DarkGray)
            ) {
                Text(
                    text = "EQUILIBRIUM: ${String.format(Locale.US, "%.4f", midpoint)}",
                    color = GoldAccent,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        // Discount block
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF0C1B10))
                .border(width = 1.dp, color = BullishSMC.copy(alpha = 0.3f), shape = RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("DISCOUNT ARRAYS [0.0 - 0.5]", color = BullishSMC, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("S2: ${String.format(Locale.US, "%.4f", asset.s2)}", color = MutedSlate, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            }
            Text(
                text = "Discount zones represent institutional accumulate orders. High probability long entries occur here using lower-timeframe shift triggers.",
                color = Color.LightGray,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun SessionLiquidityModelWidget() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianGlass, RoundedCornerShape(14.dp))
            .border(1.dp, Color(0xFF222222), RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "SESSION LIQUIDITY MODELS",
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Asian Session
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(Color(0xFF141416), RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Text("ASIAN RANGE", color = MutedSlate, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(3.dp))
                Text("Creates Range", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Low volatility, generates clear pool equal highs/lows.",
                    color = MutedSlate,
                    fontSize = 9.sp,
                    lineHeight = 11.sp
                )
            }

            // London Session
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(Color(0xFF191113), RoundedCornerShape(8.dp))
                    .border(width = 0.5.dp, color = DeepCrimson.copy(alpha = 0.5f), shape = RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Text("LONDON KILL", color = DeepCrimson, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(3.dp))
                Text("Sweeps Range", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Manipulates price. Triggers Turtle Soup sweeps of Asian extremes.",
                    color = MutedSlate,
                    fontSize = 9.sp,
                    lineHeight = 11.sp
                )
            }

            // New York Session
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(Color(0xFF0F1612), RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Text("NEW YORK", color = BullishSMC, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(3.dp))
                Text("Reprices/Expands", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Continuation or massive news reversal target completion.",
                    color = MutedSlate,
                    fontSize = 9.sp,
                    lineHeight = 11.sp
                )
            }
        }
    }
}
