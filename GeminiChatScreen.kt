package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SupportAgent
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
import com.example.viewmodel.EcosystemViewModel

@Composable
fun GeminiChatScreen(
    viewModel: EcosystemViewModel,
    modifier: Modifier = Modifier
) {
    val response by viewModel.geminiResponse.collectAsState()
    val loading by viewModel.geminiLoading.collectAsState()
    val activeAsset by viewModel.selectedAsset.collectAsState()

    var userQuery by remember { mutableStateOf("") }

    val quickQueries = listOf(
        "Analyze ${activeAsset?.symbol ?: "EURUSD"} Smart Money",
        "Explain London Kill Zone concepts",
        "Forecast Crypto Liquidity Sweeps",
        "Explain CTR Optimal Entry model"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Chat Header
        item {
            Column {
                Text(
                    text = "AIZEN NEURAL CORE",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Direct gateway to Gemini hedge-fund narrative modeling",
                    color = MutedSlate,
                    fontSize = 11.sp
                )
            }
        }

        // Quick Analysis prompts
        item {
            Column {
                Text(
                    text = "QUICK INTEL QUERIES",
                    color = MutedSlate,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickQueries.forEach { q ->
                        SuggestionChip(
                            onClick = {
                                viewModel.askAizenAI(q)
                            },
                            label = { Text(q, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = PearlWhite) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = ObsidianGlass,
                                labelColor = PearlWhite
                            ),
                            border = SuggestionChipDefaults.suggestionChipBorder(
                                enabled = true,
                                borderColor = Color(0xFF2E2E30)
                            ),
                            modifier = Modifier.testTag("chip_query_${q.take(6)}")
                        )
                    }
                }
            }
        }

        // Main input bar
        item {
            Column {
                Text(
                    text = "TRANSMIT INQUIRY DIRECTLY",
                    color = MutedSlate,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = userQuery,
                        onValueChange = { userQuery = it },
                        placeholder = { Text("Ask about market liquidity, order blocks, FVG...", color = MutedSlate, fontSize = 12.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DeepCrimson,
                            unfocusedBorderColor = Color.DarkGray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gemini_chat_input")
                    )

                    IconButton(
                        onClick = {
                            if (userQuery.isNotBlank()) {
                                viewModel.askAizenAI(userQuery)
                                userQuery = ""
                            }
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(DeepCrimson)
                            .size(50.dp)
                            .testTag("gemini_chat_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Display results or loading animation
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianGlass, RoundedCornerShape(14.dp))
                    .border(1.dp, Color(0xFF222222), RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                // Header of neural output
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SupportAgent,
                            contentDescription = "Adviser",
                            tint = DeepCrimson,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AIZEN CYBER INTELLIGENCE FEEDS",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (loading) {
                        CircularProgressIndicator(
                            color = DeepCrimson,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (loading) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "[GENERATING QUANT MATHEMATICAL SPECTRUM...]",
                            color = DeepCrimson,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(vertical = 14.dp)
                        )
                    }
                } else if (response.isNotEmpty()) {
                    Text(
                        text = response,
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 16.sp
                    )
                } else {
                    Text(
                        text = "Trigger one of the Quick Intel Chips above or write an inquiry to analyze market anomalies.\n\nAIZEN-EA connects to Gemini 3.5 Flash models natively.",
                        color = MutedSlate,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement,
        content = { content() }
    )
}
