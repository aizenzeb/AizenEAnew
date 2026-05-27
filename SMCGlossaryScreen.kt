package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.ui.theme.*

@Composable
fun SMCGlossaryScreen(
    modifier: Modifier = Modifier
) {
    var searchFilter by remember { mutableStateOf("") }

    val concepts = listOf(
        GlossaryConcept(
            "FVG — Fair Value Gap",
            "An imbalance in price delivery created when aggressive institutional buying or selling causes candles to move so quickly that price leaves an inefficiency between candle wicks. Usually rebalanced in subsequent periods.",
            "TECHNICAL",
            "Example: Look for a massive displacement candle; check if candle 1 high and candle 3 low do not overlap. The gap in between is the FVG."
        ),
        GlossaryConcept(
            "CISD — Change In State Delivery",
            "Identifies the precise structural transition where price shifts from delivering buy-side liquidity to sell-side liquidity, or vice versa. Proves momentum is reversing.",
            "TRANSITION",
            "Trigger: When down-close candles get completely swept and closed above, proving sellers have surrendered. Bullish transition validated."
        ),
        GlossaryConcept(
            "MSS — Market Structure Shift",
            "An aggressive structural shift where price breaks the previous short-term structural high or low with strong displacement, signaling a reversal in institutional bias.",
            "STRUCTURE",
            "Refinement: Look for a sudden candle closure breaking key swing points during New York or London Kill Zones."
        ),
        GlossaryConcept(
            "Order Blocks (OB)",
            "The specific candle where institutions accumulated major buy or sell limits before launching rapid price expansions. Bullish: last bearish candle before displacement; Bearish: last bullish candle.",
            "PERSISTENCE",
            "Strategy: Mark the high and low body of that candle. Wait for retracement to tap and react off this level."
        ),
        GlossaryConcept(
            "Breaker Block",
            "A failed order block that flips roles. If a bullish order block gets broken downward with displacement, it morphs into a Bearish Breaker, acting as resistance when revisited.",
            "REVERSAL",
            "Usage: Classic institutional trap reversal. Enter on mitigation of the breaker block boundary."
        ),
        GlossaryConcept(
            "Mitigation Block",
            "Re-entry zones where price revisits previously unfilled institutional positions without sweeping the initial lows or highs first. Marks institutional absorption.",
            "ABSORPTION",
            "Analysis: Marks support/resistance flips during rapid expansion trends."
        ),
        GlossaryConcept(
            "BPR — Balanced Price Range",
            "An advanced zone where a bullish Fair Value Gap and a bearish Fair Value Gap directly overlap, creating a strict localized equilibrium compression zone.",
            "COMPRESSION",
            "Target: Acts as a strong magnetic zone drawing price to consolidate before continuation."
        ),
        GlossaryConcept(
            "IDM — Inducement",
            "A minor structural liquidity trap deliberately engineered to lure retail traders into taking positions too early, right before institutions execute a major sweep and real expansion.",
            "TRAP",
            "Rule: Never buy early. Wait for the inducement high/low to get swept entirely before entering."
        ),
        GlossaryConcept(
            "MMXM — Market Maker Models",
            "The standard macro delivery cycle describing how market makers move price. Consists of MMBM (Buy Model: Accumulation -> Manipulation -> Repricing -> Distribution) and MMSM (Sell Model).",
            "MACRO CYCLE",
            "Goal: Detect which stage of the MMXM cycle price is in to align secular bias."
        ),
        GlossaryConcept(
            "OTE — Optimal Trade Entry",
            "The high-probability Fibonacci retracement sweet-spot defined between the 62% and 79% layers of a dealing range (62%, 70.5%, 79%).",
            "FIBONACCI",
            "Confluence: Combine with FVG or Order Blocks at 70.5% for sniper, low-drawdown executions."
        ),
        GlossaryConcept(
            "CRT — Candle Range Theory",
            "The theory that institutions sweep liquidity above/below a previous candle's high/low, fail to sustain, and close inside the previous range, validating a reversal.",
            "CANDLE INTEL",
            "CRT Rules: Bullish: sweeps previous low, closes inside. Bearish: sweeps previous high, closes inside."
        ),
        GlossaryConcept(
            "Turtle Soup Concept",
            "A classic algorithmic breakout trap setup. Price breaches a prominent swing high/low, triggers retail buy/sell stops, and immediately reverses in the opposite direction.",
            "MANIPULATION",
            "Entry: Wait for fakeouts above major session range extremes to take immediate contrarian trades."
        )
    )

    val filtered = concepts.filter {
        it.title.contains(searchFilter, ignoreCase = true) ||
        it.description.contains(searchFilter, ignoreCase = true) ||
        it.category.contains(searchFilter, ignoreCase = true)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // glossary header
        item {
            Column {
                Text(
                    text = "A.I. SMC DICTIONARY",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Institutional Smart Money & ICT term dictionary",
                    color = MutedSlate,
                    fontSize = 11.sp
                )
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchFilter,
                onValueChange = { searchFilter = it },
                placeholder = { Text("Search concepts (e.g., FVG, CRT, OB)...", color = MutedSlate) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = MutedSlate) },
                trailingIcon = {
                    if (searchFilter.isNotEmpty()) {
                        IconButton(onClick = { searchFilter = "" }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear", tint = MutedSlate)
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DeepCrimson,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("glossary_search")
            )
        }

        items(filtered) { concept ->
            GlossaryItemCard(concept = concept)
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

data class GlossaryConcept(
    val title: String,
    val description: String,
    val category: String,
    val implementationTips: String
)

@Composable
fun GlossaryItemCard(concept: GlossaryConcept) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianGlass, RoundedCornerShape(12.dp))
            .border(width = 1.dp, color = if (expanded) DeepCrimson.copy(alpha = 0.5f) else Color(0xFF222222), shape = RoundedCornerShape(12.dp))
            .clickable { expanded = !expanded }
            .padding(14.dp)
            .testTag("glossary_card_${concept.title.take(6)}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = concept.title,
                color = if (expanded) DeepCrimson else Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Surface(
                color = Color(0xFF1E1E1E),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = concept.category,
                    color = GoldAccent,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = concept.description,
            color = Color.LightGray,
            fontSize = 11.5.sp,
            lineHeight = 15.sp
        )

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .background(Color(0xFF0F0F0F), RoundedCornerShape(6.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = "A.I. STRATEGY IMPLICATION",
                    color = DeepCrimson,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = concept.implementationTips,
                    color = PearlWhite,
                    fontSize = 10.5.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 13.sp
                )
            }
        }
    }
}
