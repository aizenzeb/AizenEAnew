package com.example.ui.screens

import java.util.Locale
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.EcosystemViewModel

@Composable
fun QuadCalculatorScreen(
    viewModel: EcosystemViewModel,
    modifier: Modifier = Modifier
) {
    val selectedAsset by viewModel.selectedAsset.collectAsState()

    // Confluence variables from ViewModel
    val fSession by viewModel.confluenceSessionZone.collectAsState()
    val fPremDisc by viewModel.confluencePremDisc.collectAsState()
    val fCrtSweep by viewModel.confluenceCrtSweep.collectAsState()
    val fLtfMss by viewModel.confluenceLtfMss.collectAsState()
    val fFvgForming by viewModel.confluenceFvgForming.collectAsState()
    val fObMitg by viewModel.confluenceObMitg.collectAsState()

    // Calculate dynamic confluence metrics
    var count = 0
    if (fSession) count++
    if (fPremDisc) count++
    if (fCrtSweep) count++
    if (fLtfMss) count++
    if (fFvgForming) count++
    if (fObMitg) count++

    val alignmentPercentage = (count.toFloat() / 6f) * 100f
    val sweepSMCColor = if (alignmentPercentage >= 80f) BullishSMC else if (alignmentPercentage >= 50f) GoldAccent else BearishSMC

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title block
        item {
            Column {
                Text(
                    text = "A.I. CONFLUENCE EXECUTIVE",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Automated quad confluence filter validation matrix",
                    color = MutedSlate,
                    fontSize = 11.sp
                )
            }
        }

        // Circular Alignment Scope Tracker
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianGlass, RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFF222222), RoundedCornerShape(16.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "INSTITUTIONAL ALIGNMENT METER",
                    color = MutedSlate,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier.size(130.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val sweepAngle by animateFloatAsState(targetValue = (alignmentPercentage / 100f) * 360f, label = "Sweep")

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color(0xFF222222),
                            style = Stroke(width = 10.dp.toPx())
                        )
                        drawArc(
                            color = sweepSMCColor,
                            startAngle = -90f,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${alignmentPercentage.toInt()}%",
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "${count}/6 METRICS",
                            color = sweepSMCColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (alignmentPercentage >= 80f) {
                        "HIGH-PROBABILITY MATRIX COMPLETE: Setup completely aligns with smart money execution models. Strategy dispatch approved."
                    } else if (alignmentPercentage >= 50f) {
                        "MODERATE PROBABILITY HARMONIC: Alignments exist but minor voids remain unfilled. Risk scale buffer recommended."
                    } else {
                        "CONSTRUCTION PHASE: No trade parameters present. Subjugate desires and wait for Kill Zone liquidation sweeps."
                    },
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 15.sp
                )
            }
        }

        // Checklist filter toggles
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianGlass, RoundedCornerShape(14.dp))
                    .border(1.dp, Color(0xFF222222), RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "SMC FILTER CONFLUENCE SPECTRUM",
                    color = DeepCrimson,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ConfluenceToggleItem(
                        title = "1. Session Kill Zone active",
                        description = "Price is inside London or New York volume timezone windows.",
                        checked = fSession,
                        onToggle = { viewModel.toggleSessionZone() },
                        tag = "toggle_confluence_session"
                    )
                    ConfluenceToggleItem(
                        title = "2. Premium / Discount Pricing aligned",
                        description = "Asset trades under midpoint for Buy or above for Sell arrays.",
                        checked = fPremDisc,
                        onToggle = { viewModel.togglePremDisc() },
                        tag = "toggle_confluence_premdisc"
                    )
                    ConfluenceToggleItem(
                        title = "3. CRT Candlestick Liquidity sweeps",
                        description = "Price swept previous structural extremes and closed back inside range.",
                        checked = fCrtSweep,
                        onToggle = { viewModel.toggleCrtSweep() },
                        tag = "toggle_confluence_crt"
                    )
                    ConfluenceToggleItem(
                        title = "4. Lower-Timeframe Market Structure Shift (MSS)",
                        description = "LTF displacement candle creates immediate market character change.",
                        checked = fLtfMss,
                        onToggle = { viewModel.toggleLtfMss() },
                        tag = "toggle_confluence_mss"
                    )
                    ConfluenceToggleItem(
                        title = "5. Fair Value Gap imbalance forming",
                        description = "Rapid price delivery leaves efficient balance gaps.",
                        checked = fFvgForming,
                        onToggle = { viewModel.toggleFvgForming() },
                        tag = "toggle_confluence_fvg"
                    )
                    ConfluenceToggleItem(
                        title = "6. Order Block / Mitigation tapped",
                        description = "Price completed mitigation pullback of major institutional limit walls.",
                        checked = fObMitg,
                        onToggle = { viewModel.toggleObMitg() },
                        tag = "toggle_confluence_ob"
                    )
                }
            }
        }

        // Execute buttons (Buy / Sell)
        item {
            selectedAsset?.let { asset ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianGlass, RoundedCornerShape(14.dp))
                        .border(1.dp, Color(0xFF202020), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "AIZEN SYSTEM AUTOPILOT DISPATCH",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Active Target: ${asset.symbol} Spot at ${String.format(Locale.US, "%.4f", asset.price)}",
                        color = MutedSlate,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Buy button
                        Button(
                            onClick = { viewModel.triggerAizenOrderExecution("BUY") },
                            colors = ButtonDefaults.buttonColors(containerColor = BullishSMC),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("btn_aizen_execute_buy")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.TrendingUp, contentDescription = "Buy", tint = Color.Black)
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text("A.I. BUY ORDER", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Black)
                                    Text("Limit dispatch", color = Color.Black.copy(alpha = 0.6f), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Sell button
                        Button(
                            onClick = { viewModel.triggerAizenOrderExecution("SELL") },
                            colors = ButtonDefaults.buttonColors(containerColor = BearishSMC),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("btn_aizen_execute_sell")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.TrendingDown, contentDescription = "Sell", tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text("A.I. SELL ORDER", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
                                    Text("Limit dispatch", color = Color.White.copy(alpha = 0.8f), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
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
fun ConfluenceToggleItem(
    title: String,
    description: String,
    checked: Boolean,
    onToggle: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (checked) Color(0xFF101B12) else Color(0xFF141414))
            .border(
                width = 1.dp,
                color = if (checked) BullishSMC.copy(alpha = 0.4f) else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onToggle)
            .padding(10.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (checked) BullishSMC else Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = description,
                color = MutedSlate,
                fontSize = 10.sp,
                lineHeight = 12.sp
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Checkbox(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = BullishSMC,
                uncheckedColor = Color.DarkGray,
                checkmarkColor = Color.Black
            )
        )
    }
}
