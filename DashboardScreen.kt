package com.example.ui.screens

import kotlin.math.sin
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MarketAsset
import com.example.ui.theme.*
import com.example.viewmodel.EcosystemViewModel
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: EcosystemViewModel,
    modifier: Modifier = Modifier
) {
    val assets by viewModel.marketAssets.collectAsState()
    val selectedAsset by viewModel.selectedAsset.collectAsState()
    val orderflowSell by viewModel.orderBookSell.collectAsState()
    val orderflowBuy by viewModel.orderBookBuy.collectAsState()
    val logs by viewModel.executionLogs.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Live Market Assets Horizontal Selector
        item {
            Column {
                Text(
                    text = "A.I. LIVE ASSET REGISTER",
                    color = MutedSlate,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(assets) { asset ->
                        val isSelected = asset.symbol == selectedAsset?.symbol
                        AssetMiniCard(
                            asset = asset,
                            isSelected = isSelected,
                            onClick = { viewModel.selectAsset(asset) }
                        )
                    }
                }
            }
        }

        // 2. High-Fidelity Custom SM Candlestick Chart
        item {
            selectedAsset?.let { asset ->
                AdvancedSMCChart(asset = asset)
            }
        }

        // 3. Smart Money Concept Live Stream & News alerts
        item {
            selectedAsset?.let { asset ->
                SMCAlertWidget(alertText = asset.recentSMCAlert)
            }
        }

        // 4. Two-Column Layout: Institutional Order Flow Delta (Left) + Ecosystem Logs (Right)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // LEFT: Order flow matrix
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(ObsidianGlass, RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF222222), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "ORDER FLOW DELTA",
                        color = MutedSlate,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Header indicators
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("PRICE", color = MutedSlate, fontSize = 9.sp)
                        Text("IMBALANCE / VOL", color = MutedSlate, fontSize = 9.sp)
                    }

                    // Sell Limit levels
                    orderflowSell.take(4).forEach { lv ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.4f", lv.price),
                                color = BearishSMC,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (lv.isLiquidityVoid) {
                                    Text("VOID ∅", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                } else if (lv.isOrderBlock) {
                                    Text("OB ▨", color = GoldAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                } else {
                                    Text(String.format(Locale.US, "%.1f lot", lv.sellVolume), color = MutedSlate, fontSize = 10.sp)
                                }
                            }
                        }
                    }

                    // Separation Line
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFF333333))

                    // Buy Limit levels
                    orderflowBuy.take(4).forEach { lv ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.4f", lv.price),
                                color = BullishSMC,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (lv.isLiquidityVoid) {
                                    Text("VOID ∅", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                } else if (lv.isOrderBlock) {
                                    Text("OB ▨", color = GoldAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                } else {
                                    Text(String.format(Locale.US, "%.1f lot", lv.buyVolume), color = MutedSlate, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }

                // RIGHT: System telemetry logs
                Column(
                    modifier = Modifier
                        .weight(1.2f)
                        .background(ObsidianGlass, RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF222222), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "A.I. STRATEGY TELEMETRY",
                        color = MutedSlate,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(logs) { log ->
                            Text(
                                text = log,
                                color = if (log.contains("PROFIT") || log.contains("CONFIRMED")) BullishSMC else if (log.contains("REJECTED") || log.contains("SL HIT")) BearishSMC else Color.White,
                                fontSize = 9.5.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 12.sp
                            )
                        }
                    }
                }
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun AssetMiniCard(
    asset: MarketAsset,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isUp = asset.changePercent >= 0
    val borderBrush = if (isSelected) {
        Brush.horizontalGradient(listOf(DeepCrimson, GoldAccent))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF222222), Color(0xFF222222)))
    }

    Column(
        modifier = Modifier
            .width(135.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) Color(0xFF160A0C) else ObsidianGlass)
            .border(width = 1.5.dp, brush = borderBrush, shape = RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag("asset_card_${asset.symbol}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = asset.symbol,
                color = if (isSelected) Color.White else PearlWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${if (isUp) "+" else ""}${asset.changePercent}%",
                color = if (isUp) BullishSMC else BearishSMC,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Large price
        Text(
            text = String.format(Locale.US, if (asset.symbol.startsWith("B")) "%.1f" else "%.4f", asset.price),
            color = if (isSelected) DeepCrimson else Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = asset.name,
            color = MutedSlate,
            fontSize = 9.sp,
            maxLines = 1,
            fontWeight = FontWeight.Light
        )
    }
}

@Composable
fun AdvancedSMCChart(asset: MarketAsset, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ObsidianGlass, RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFF222222), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        // Upper Title block
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${asset.symbol} LIVE NARRATIVE CHART",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(BullishSMC)
                    )
                }
                Text(
                    text = "Aizen EA custom 120FPS real-time canvas model",
                    color = MutedSlate,
                    fontSize = 9.sp
                )
            }

            // High priority technical metrics badges
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    color = if (asset.rsi > 60) BullishSMC.copy(alpha = 0.15f) else Color(0xFF222222),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "RSI: ${String.format(Locale.US, "%.1f", asset.rsi)}",
                        color = if (asset.rsi > 60) BullishSMC else Color.White,
                        fontSize = 9.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Surface(
                    color = Color(0xFF222222),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "PIVOT: ${String.format(Locale.US, "%.4f", asset.dailyPivot)}",
                        color = GoldAccent,
                        fontSize = 9.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Advanced Canvas Trading Chart
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height

                // 1. Draw grid background lines
                val gridAlpha = 0.08f
                val steps = 5
                for (i in 0..steps) {
                    val y = (canvasHeight / steps) * i
                    drawLine(
                        color = Color.White,
                        start = Offset(0f, y),
                        end = Offset(canvasWidth, y),
                        strokeWidth = 1f,
                        alpha = gridAlpha
                    )
                }
                val xSteps = 6
                for (i in 1..xSteps) {
                    val x = (canvasWidth / xSteps) * i
                    drawLine(
                        color = Color.White,
                        start = Offset(x, 0f),
                        end = Offset(x, canvasHeight),
                        strokeWidth = 1f,
                        alpha = gridAlpha
                    )
                }

                // Simulated dynamic offsets depending on asset parameters
                val offsetFactor = (asset.price % 0.1) * 2000.0
                val priceOffset = offsetFactor.toFloat()

                // 2. Draw FVG (Fair Value Gap) shaded area
                val fvgYTop = 60f + (priceOffset % 30f)
                val fvgYBottom = 110f + (priceOffset % 30f)
                drawRect(
                    color = BullishSMC.copy(alpha = 0.12f),
                    topLeft = Offset(80f, fvgYTop),
                    size = Size(canvasWidth * 0.45f, fvgYBottom - fvgYTop)
                )
                // Outline FVG dotted
                drawRect(
                    color = BullishSMC.copy(alpha = 0.4f),
                    topLeft = Offset(80f, fvgYTop),
                    size = Size(canvasWidth * 0.45f, fvgYBottom - fvgYTop),
                    style = Stroke(width = 1.5f)
                )

                // 3. Draw Bearish Fair Value Gap
                val bearishFvgTop = 15f + (priceOffset % 15f)
                val bearishFvgBottom = 45f + (priceOffset % 15f)
                drawRect(
                    color = BearishSMC.copy(alpha = 0.1f),
                    topLeft = Offset(canvasWidth * 0.55f, bearishFvgTop),
                    size = Size(canvasWidth * 0.35f, bearishFvgBottom - bearishFvgTop)
                )

                // 4. Draw Order Block Rectangles (OB)
                drawRect(
                    color = Color(0x33FFD700),
                    topLeft = Offset(canvasWidth * 0.15f, 130f),
                    size = Size(80.dp.toPx(), 40.dp.toPx())
                )
                drawRect(
                    color = GoldAccent.copy(alpha = 0.5f),
                    topLeft = Offset(canvasWidth * 0.15f, 130f),
                    size = Size(80.dp.toPx(), 40.dp.toPx()),
                    style = Stroke(width = 1f)
                )

                // 5. Build dynamic candles using synthetic values
                val candleCount = 10
                val candleWidth = (canvasWidth * 0.8f) / candleCount
                val candleSpacing = 16f
                val baseHeights = listOf(120f, 130f, 105f, 80f, 65f, 85f, 95f, 75f, 50f, 115f)

                for (idx in 0 until candleCount) {
                    val x = 40f + idx * (candleWidth + candleSpacing)
                    val originalHeight = baseHeights[idx]
                    val shiftedHeight = originalHeight + (sin((idx + priceOffset) * 0.6) * 15f).toFloat()

                    val isBullish = idx % 2 == 0
                    val candleBodyTop = shiftedHeight - 15f
                    val candleBodyBottom = shiftedHeight + 25f
                    val wickTop = shiftedHeight - 35f
                    val wickBottom = shiftedHeight + 45f

                    // Draw Wick line
                    drawLine(
                        color = if (isBullish) BullishSMC else BearishSMC,
                        start = Offset(x + candleWidth/2f, wickTop),
                        end = Offset(x + candleWidth/2f, wickBottom),
                        strokeWidth = 1.5.dp.toPx()
                    )

                    // Draw Body Rect
                    drawRect(
                        color = if (isBullish) BullishSMC else BearishSMC,
                        topLeft = Offset(x, candleBodyTop),
                        size = Size(candleWidth, Math.abs(candleBodyBottom - candleBodyTop).coerceAtLeast(6f))
                    )
                }

                // 6. Draw dynamic indicators EMA curves
                val pathEMA9 = Path()
                val pathEMA50 = Path()
                
                for (idx in 0 until candleCount + 2) {
                    val px = 40f + idx * (candleWidth + candleSpacing)
                    val ey9 = 75f + (sin((idx + priceOffset) * 0.4) * 22f).toFloat()
                    val ey50 = 110f + (sin((idx + priceOffset) * 0.2) * 12f).toFloat()

                    if (idx == 0) {
                        pathEMA9.moveTo(px, ey9)
                        pathEMA50.moveTo(px, ey50)
                    } else {
                        pathEMA9.lineTo(px, ey9)
                        pathEMA50.lineTo(px, ey50)
                    }
                }

                drawPath(pathEMA9, color = BlueEMA9, style = Stroke(width = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
                drawPath(pathEMA50, color = PurpleEMA50, style = Stroke(width = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))

                // Custom Text Annotations inside Canvas
                drawContext.canvas.nativeCanvas.apply {
                    val paintText = android.graphics.Paint().apply {
                        color = android.graphics.Color.WHITE
                        textSize = 8.dp.toPx()
                        typeface = android.graphics.Typeface.MONOSPACE
                    }
                    val paintTextAccent = android.graphics.Paint().apply {
                        color = android.graphics.Color.YELLOW
                        textSize = 8.dp.toPx()
                        typeface = android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD)
                    }
                    val paintTextSMC = android.graphics.Paint().apply {
                        color = android.graphics.Color.GREEN
                        textSize = 8.dp.toPx()
                        typeface = android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD)
                    }

                    drawText("H1 BULLISH FVG BALANCE", 90f, fvgYTop + 24f, paintTextSMC)
                    drawText("M15 BULLISH OB", canvasWidth * 0.17f, 155f, paintTextAccent)
                    drawText("EMA-9", canvasWidth - 100f, 40f, paintText.apply { color = android.graphics.Color.parseColor("#3498DB") })
                    drawText("EMA-50", canvasWidth - 100f, 55f, paintText.apply { color = android.graphics.Color.parseColor("#9B59B6") })
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Dynamic status row explaining current signal filters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(BlueEMA9))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("EMA 9", color = PearlWhite, fontSize = 9.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(YellowEMA21))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("EMA 21", color = PearlWhite, fontSize = 9.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(PurpleEMA50))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("EMA 50", color = PearlWhite, fontSize = 9.sp)
                }
            }

            Text(
                text = "LIQUIDITY SWEPT ✔ [CRT HIGH SWEEP DETECTED]",
                color = BullishSMC,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun SMCAlertWidget(alertText: String) {
    AnimatedVisibility(
        visible = alertText.isNotEmpty(),
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1B1113), RoundedCornerShape(12.dp))
                .border(1.dp, DeepCrimson.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "SMC Alert",
                tint = DeepCrimson,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "AIZEN LIVE REAL-TIME SIGNAL",
                    color = DeepCrimson,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = alertText,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 14.sp
                )
            }
        }
    }
}
