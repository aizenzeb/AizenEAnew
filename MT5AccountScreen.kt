package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.Mt5Account
import com.example.data.database.SavedSignal
import com.example.ui.theme.*
import com.example.viewmodel.EcosystemViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MT5AccountScreen(
    viewModel: EcosystemViewModel,
    modifier: Modifier = Modifier
) {
    val accounts by viewModel.mt5Accounts.collectAsState()
    val savedSignals by viewModel.savedSignals.collectAsState()

    var showForm by remember { mutableStateOf(false) }

    // Form states
    var loginNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var brokerName by remember { mutableStateOf("") }
    var serverName by remember { mutableStateOf("") }
    var leverageSelected by remember { mutableStateOf("1:500") }
    var initialBalance by remember { mutableStateOf("100000") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper Title Action bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "METATRADER 5 PORTFOLIOS",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Encrypted account replication engine",
                        color = MutedSlate,
                        fontSize = 11.sp
                    )
                }

                Button(
                    onClick = { showForm = !showForm },
                    colors = ButtonDefaults.buttonColors(containerColor = if (showForm) Color.DarkGray else DeepCrimson),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("toggle_add_account")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (showForm) Icons.Default.Close else Icons.Default.Add,
                            contentDescription = "Toggle Account",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showForm) "Cancel" else "Connect", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Expanded MT5 Credentials Login widget
        item {
            AnimatedVisibility(
                visible = showForm,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianGlass, RoundedCornerShape(12.dp))
                        .border(1.dp, DeepCrimson.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "INSTITUTIONAL GATEWAY CREDENTIALS",
                        color = DeepCrimson,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    OutlinedTextField(
                        value = loginNumber,
                        onValueChange = { loginNumber = it },
                        label = { Text("MT5 Login Number", color = PearlWhite) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DeepCrimson,
                            unfocusedBorderColor = Color.DarkGray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("add_account_login")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("MT5 Investor Password", color = PearlWhite) },
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DeepCrimson,
                            unfocusedBorderColor = Color.DarkGray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = brokerName,
                        onValueChange = { brokerName = it },
                        label = { Text("Broker Name (e.g. Pepperstone, IC Markets)", color = PearlWhite) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DeepCrimson,
                            unfocusedBorderColor = Color.DarkGray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("add_account_broker")
                    )

                    OutlinedTextField(
                        value = serverName,
                        onValueChange = { serverName = it },
                        label = { Text("Broker Server Destination", color = PearlWhite) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DeepCrimson,
                            unfocusedBorderColor = Color.DarkGray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("add_account_server")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = leverageSelected,
                            onValueChange = { leverageSelected = it },
                            label = { Text("Max leverage", color = PearlWhite) },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DeepCrimson,
                                unfocusedBorderColor = Color.DarkGray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        OutlinedTextField(
                            value = initialBalance,
                            onValueChange = { initialBalance = it },
                            label = { Text("Initial Balance ($)", color = PearlWhite) },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DeepCrimson,
                                unfocusedBorderColor = Color.DarkGray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                    }

                    Button(
                        onClick = {
                            if (loginNumber.isNotEmpty() && brokerName.isNotEmpty() && serverName.isNotEmpty()) {
                                viewModel.addMt5Account(
                                    login = loginNumber,
                                    broker = brokerName,
                                    server = serverName,
                                    leverage = leverageSelected,
                                    initialBalance = initialBalance.toDoubleOrNull() ?: 100000.0
                                )
                                // reset
                                loginNumber = ""
                                password = ""
                                brokerName = ""
                                serverName = ""
                                showForm = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepCrimson),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("save_account_button")
                    ) {
                        Text("AUTHENTICATE & BIND DEVICES", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // Active accounts list
        item {
            Text(
                text = "ACTIVE ROUTING DESTINATIONS",
                color = MutedSlate,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }

        if (accounts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianGlass, RoundedCornerShape(12.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No MT5 connections bound. Connect an account above.",
                        color = MutedSlate,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            items(accounts) { acc ->
                LayoutMt5AccountCard(account = acc, onDelete = { viewModel.removeMt5Account(acc) })
            }
        }

        // Copier configuration variables
        item {
            TradeCopierControlPanel()
        }

        // Active signals list
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "A.I. SIGNAL TELEMETRY LOGS",
                    color = MutedSlate,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                if (savedSignals.isNotEmpty()) {
                    Text(
                        text = "CLEAREX",
                        color = BearishSMC,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { viewModel.clearHistory() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (savedSignals.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianGlass, RoundedCornerShape(12.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No automated execution history recorded.",
                        color = MutedSlate,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            items(savedSignals) { signal ->
                LayoutSignalCard(signal = signal)
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun LayoutMt5AccountCard(
    account: Mt5Account,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianGlass, RoundedCornerShape(14.dp))
            .border(1.dp, Color(0xFF222222), RoundedCornerShape(14.dp))
            .padding(16.dp)
            .testTag("mt5_card_${account.loginNumber}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = account.broker,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = if (account.isCopyTarget) DeepCrimson.copy(alpha = 0.15f) else Color.DarkGray,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = if (account.isCopyTarget) "MASTER COPIER" else "REPLICA",
                            color = if (account.isCopyTarget) DeepCrimson else PearlWhite,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "ID: ${account.loginNumber} | Server: ${account.server}",
                    color = MutedSlate,
                    fontSize = 11.sp
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove MT5 Account",
                    tint = BearishSMC.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFF222222))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("LIVE BALANCE", color = MutedSlate, fontSize = 9.sp)
                Text(
                    text = "$${String.format(Locale.US, "%,.2f", account.balance)}",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("LIVE EQUITY", color = MutedSlate, fontSize = 9.sp)
                Text(
                    text = "$${String.format(Locale.US, "%,.2f", account.equity)}",
                    color = BullishSMC,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(BullishSMC)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Connection Synchronized (0ms latency)", color = MutedSlate, fontSize = 10.sp)
            }

            Text(
                text = "Leverage: ${account.leverage}",
                color = PearlWhite,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun TradeCopierControlPanel() {
    var maxSlippage by remember { mutableStateOf("2.0 pips") }
    var scaleMultiplier by remember { mutableStateOf("1.0x") }
    var protectStop by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianGlass, RoundedCornerShape(14.dp))
            .border(1.dp, Color(0xFF222222), RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "FAST-REPLICATION ROTATOR CONTROL",
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Slippage limit", color = MutedSlate, fontSize = 9.sp)
                OutlinedTextField(
                    value = maxSlippage,
                    onValueChange = { maxSlippage = it },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = DeepCrimson,
                        unfocusedBorderColor = Color.DarkGray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text("Contract lot scale factor", color = MutedSlate, fontSize = 9.sp)
                OutlinedTextField(
                    value = scaleMultiplier,
                    onValueChange = { scaleMultiplier = it },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = DeepCrimson,
                        unfocusedBorderColor = Color.DarkGray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Safe Account Binding Protection", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text("Avoid duplicated risk during system disconnections.", color = MutedSlate, fontSize = 9.sp)
            }

            Switch(
                checked = protectStop,
                onCheckedChange = { protectStop = it },
                colors = SwitchDefaults.colors(checkedThumbColor = DeepCrimson, checkedTrackColor = DeepCrimson.copy(alpha = 0.4f))
            )
        }
    }
}

@Composable
fun LayoutSignalCard(signal: SavedSignal) {
    val formatter = SimpleDateFormat("HH:mm:ss dd-MM", Locale.getDefault())
    val formattedTime = formatter.format(Date(signal.timestamp))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianGlass, RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF222222), RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = if (signal.type == "BUY") BullishSMC else BearishSMC,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = signal.type,
                        color = Color.Black,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "${signal.symbol} [${signal.timeframe}]",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Profit / loss highlight
            Text(
                text = if (signal.status == "ACTIVE") "ACTIVE" else if (signal.profitLoss > 0) "+$${String.format(Locale.US, "%.2f", signal.profitLoss)}" else "-$${String.format(Locale.US, "%.2f", -signal.profitLoss)}",
                color = if (signal.status == "ACTIVE") GoldAccent else if (signal.profitLoss > 0) BullishSMC else BearishSMC,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("ENTRY PRICE", color = MutedSlate, fontSize = 8.sp)
                Text(String.format(Locale.US, "%.4f", signal.entryPrice), color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
            Column {
                Text("TARGET PROFIT (TP)", color = MutedSlate, fontSize = 8.sp)
                Text(String.format(Locale.US, "%.4f", signal.tp), color = BullishSMC, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("PROTECTIVE STOP (SL)", color = MutedSlate, fontSize = 8.sp)
                Text(String.format(Locale.US, "%.4f", signal.sl), color = BearishSMC, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = signal.narrative,
            color = MutedSlate,
            fontSize = 9.5.sp,
            lineHeight = 12.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Logged: $formattedTime", color = Color.DarkGray, fontSize = 9.sp)
            Text(
                text = "STATUS: ${signal.status}",
                color = if (signal.status == "TP_HIT") BullishSMC else if (signal.status == "SL_HIT") BearishSMC else GoldAccent,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
