package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.api.GeminiClient
import com.example.data.database.AppDatabase
import com.example.data.database.Mt5Account
import com.example.data.database.SavedSignal
import com.example.data.model.LiquidityPool
import com.example.data.model.MarketAsset
import com.example.data.model.NewsEvent
import com.example.data.model.OrderBookLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.sin
import kotlin.random.Random

class EcosystemViewModel(application: Application) : AndroidViewModel(application) {

    // Database Setup
    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            application.applicationContext,
            AppDatabase::class.java,
            "aizenea_trading.db"
        ).fallbackToDestructiveMigration().build()
    }

    private val accountDao = database.mt5AccountDao()
    private val signalDao = database.savedSignalDao()

    // Screen navigation tracking (dashboard tabs)
    private val _currentNavRoute = MutableStateFlow("dashboard")
    val currentNavRoute: StateFlow<String> = _currentNavRoute.asStateFlow()

    fun updateNavRoute(route: String) {
        _currentNavRoute.value = route
    }

    // Live Mt5 Accounts & Signals
    val mt5Accounts: StateFlow<List<Mt5Account>> = accountDao.getAllAccounts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedSignals: StateFlow<List<SavedSignal>> = signalDao.getAllSignals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Live Indicators and Market Assets Stream
    private val _marketAssets = MutableStateFlow<List<MarketAsset>>(emptyList())
    val marketAssets: StateFlow<List<MarketAsset>> = _marketAssets.asStateFlow()

    // Selected Asset inside Detailed interactive widget
    private val _selectedAsset = MutableStateFlow<MarketAsset?>(null)
    val selectedAsset: StateFlow<MarketAsset?> = _selectedAsset.asStateFlow()

    // Live order flow lists
    private val _orderBookSell = MutableStateFlow<List<OrderBookLevel>>(emptyList())
    val orderBookSell: StateFlow<List<OrderBookLevel>> = _orderBookSell.asStateFlow()

    private val _orderBookBuy = MutableStateFlow<List<OrderBookLevel>>(emptyList())
    val orderBookBuy: StateFlow<List<OrderBookLevel>> = _orderBookBuy.asStateFlow()

    // Live Liquidity Pools
    private val _liquidityPools = MutableStateFlow<List<LiquidityPool>>(emptyList())
    val liquidityPools: StateFlow<List<LiquidityPool>> = _liquidityPools.asStateFlow()

    // News sentiment feed
    private val _newsFeed = MutableStateFlow<List<NewsEvent>>(emptyList())
    val newsFeed: StateFlow<List<NewsEvent>> = _newsFeed.asStateFlow()

    // Quad Confluence Checklist States
    private val _confluenceSessionZone = MutableStateFlow(true)
    val confluenceSessionZone: StateFlow<Boolean> = _confluenceSessionZone.asStateFlow()

    private val _confluencePremDisc = MutableStateFlow(true)
    val confluencePremDisc: StateFlow<Boolean> = _confluencePremDisc.asStateFlow()

    private val _confluenceCrtSweep = MutableStateFlow(false)
    val confluenceCrtSweep: StateFlow<Boolean> = _confluenceCrtSweep.asStateFlow()

    private val _confluenceLtfMss = MutableStateFlow(false)
    val confluenceLtfMss: StateFlow<Boolean> = _confluenceLtfMss.asStateFlow()

    private val _confluenceFvgForming = MutableStateFlow(false)
    val confluenceFvgForming: StateFlow<Boolean> = _confluenceFvgForming.asStateFlow()

    private val _confluenceObMitg = MutableStateFlow(false)
    val confluenceObMitg: StateFlow<Boolean> = _confluenceObMitg.asStateFlow()

    // Toggle checklists
    fun toggleSessionZone() { _confluenceSessionZone.value = !_confluenceSessionZone.value }
    fun togglePremDisc() { _confluencePremDisc.value = !_confluencePremDisc.value }
    fun toggleCrtSweep() { _confluenceCrtSweep.value = !_confluenceCrtSweep.value }
    fun toggleLtfMss() { _confluenceLtfMss.value = !_confluenceLtfMss.value }
    fun toggleFvgForming() { _confluenceFvgForming.value = !_confluenceFvgForming.value }
    fun toggleObMitg() { _confluenceObMitg.value = !_confluenceObMitg.value }

    // Multi-Timeframe fractal states
    private val _selectedTimeframe = MutableStateFlow("H1")
    val selectedTimeframe: StateFlow<String> = _selectedTimeframe.asStateFlow()

    fun setTimeframe(tf: String) {
        _selectedTimeframe.value = tf
    }

    // AI Voice / Gemini Adviser Response States
    private val _geminiResponse = MutableStateFlow<String>("")
    val geminiResponse: StateFlow<String> = _geminiResponse.asStateFlow()

    private val _geminiLoading = MutableStateFlow(false)
    val geminiLoading: StateFlow<Boolean> = _geminiLoading.asStateFlow()

    // Live executing status logs
    private val _executionLogs = MutableStateFlow<List<String>>(listOf("AizenEA Core initialization successful.", "Ready for live institutional flow monitoring."))
    val executionLogs: StateFlow<List<String>> = _executionLogs.asStateFlow()

    private fun addLog(message: String) {
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        _executionLogs.value = (listOf("[$stamp] $message") + _executionLogs.value).take(40)
    }

    init {
        // Build initial static datasets
        initializeStaticData()
        
        // Start live polling loop simulation for price and liquidity ticks
        startLiveSimulation()

        // Insert default MT5 simulated account if db is empty
        viewModelScope.launch(Dispatchers.IO) {
            accountDao.getAllAccounts().firstOrNull()?.let { list ->
                if (list.isEmpty()) {
                    accountDao.insertAccount(
                        Mt5Account(
                            loginNumber = "10984920",
                            broker = "Pepperstone Pty Ltd",
                            server = "Pepperstone-Razor-MT5-Live",
                            leverage = "1:500",
                            balance = 250000.0,
                            equity = 250000.0,
                            isCopyTarget = true
                        )
                    )
                    accountDao.insertAccount(
                        Mt5Account(
                            loginNumber = "50039281",
                            broker = "FTMO Challenge Server",
                            server = "FTMO-Server-2",
                            leverage = "1:100",
                            balance = 100000.0,
                            equity = 100000.0,
                            isCopyTarget = false
                        )
                    )
                }
            }
        }
    }

    private fun initializeStaticData() {
        val initialAssets = listOf(
            MarketAsset("Euro / US Dollar", "EURUSD", 1.0842, 0.15, 1.0838, 1.0832, 1.0825, 58.0, 1.0855, 1.0835, 1.0815, 1.0828, 1.0810, 1.0792, 1.0845, 1.0862, "BULLISH", "[EURUSD M15]: Change In State Delivery (CISD) confirmed above 1.0835."),
            MarketAsset("Bitcoin / USD", "BTCUSD", 68450.0, 2.45, 68120.0, 67800.0, 67350.0, 65.0, 69120.0, 67900.0, 66680.0, 67500.0, 66500.0, 65200.0, 68500.0, 69600.0, "BULLISH", "[BTCUSD H1]: Order Block accumulation. Massive Whale Buy wall detected at 67,800."),
            MarketAsset("Gold / US Dollar", "XAUUSD", 2345.50, -0.62, 2351.20, 2356.50, 2361.00, 38.0, 2368.00, 2354.00, 2340.00, 2355.00, 2335.00, 2320.00, 2365.00, 2380.00, "BEARISH", "[XAUUSD M5]: Bearish CRT validation. Liquidity swept at 2355.0."),
            MarketAsset("Nasdaq 100", "NAS100", 18820.00, 0.82, 18780.0, 18710.0, 18620.0, 62.0, 18910.0, 18740.0, 18570.0, 18690.0, 18520.0, 18380.0, 18850.0, 18990.0, "BULLISH", "[NAS100 H4]: Monthly Fair Value Gap (FVG) re-balance triggered buy orders."),
            MarketAsset("US Dollar Index", "DXY", 104.28, -0.21, 104.34, 104.45, 104.60, 41.0, 104.75, 104.48, 104.21, 104.52, 104.30, 104.12, 104.72, 104.90, "BEARISH", "[DXY M15]: Break of Structure (BOS) down indicating dollar weakness.")
        )
        _marketAssets.value = initialAssets
        _selectedAsset.value = initialAssets[0]

        _newsFeed.value = listOf(
            NewsEvent("NFP Forecast Insight", "Non-Farm Payrolls forecast revised lower to 165K indicating slower dynamic employment.", "HIGH", "07:30 UTC", "BULLISH"),
            NewsEvent("Federal Reserve speech hawkish", "Fed Chair suggests prolonged stance at terminal rates to completely cool sticky elements.", "HIGH", "05:15 UTC", "BEARISH"),
            NewsEvent("Whale Wallet Transfer XAU", "Hedge fund reserves shifted equivalent to $250M Gold tokens into spot liquidity voids.", "MEDIUM", "03:45 UTC", "NEUTRAL"),
            NewsEvent("DXY Liquidity Grab", "US Dollar swept major H1 Intermediate Term Highs before aggressive daily displacement down.", "MEDIUM", "02:10 UTC", "BULLISH")
        )

        generateSimulatedOrderbook(initialAssets[0].price)
        generateSimulatedLiquidityPools(initialAssets[0].symbol, initialAssets[0].price)
    }

    private fun generateSimulatedOrderbook(centerPrice: Double) {
        val sellLevels = mutableListOf<OrderBookLevel>()
        val buyLevels = mutableListOf<OrderBookLevel>()

        for (i in 1..8) {
            val cellDeviation = (i * 0.0005) * centerPrice
            val isVoid = i == 5
            val isOb = i == 2
            sellLevels.add(
                OrderBookLevel(
                    price = centerPrice + cellDeviation,
                    sellVolume = if (isVoid) 2.0 else if (isOb) 52.8 else Random.nextDouble(5.0, 30.0),
                    buyVolume = 0.0,
                    isLiquidityVoid = isVoid,
                    isOrderBlock = isOb
                )
            )
            buyLevels.add(
                OrderBookLevel(
                    price = centerPrice - cellDeviation,
                    sellVolume = 0.0,
                    buyVolume = if (isVoid) 1.5 else if (isOb) 68.2 else Random.nextDouble(6.0, 32.0),
                    isLiquidityVoid = isVoid,
                    isOrderBlock = isOb
                )
            )
        }
        _orderBookSell.value = sellLevels.reversed()
        _orderBookBuy.value = buyLevels
    }

    private fun generateSimulatedLiquidityPools(symbol: String, price: Double) {
        _liquidityPools.value = listOf(
            LiquidityPool(price + (0.004 * price), "Buy-Side Liquidity (BSL) Peak [R2 Overlap]", 0.88f, "H4"),
            LiquidityPool(price + (0.002 * price), "Intraday Buy-Side Liquidity (BSL) [R1 Pool]", 0.72f, "H1"),
            LiquidityPool(price - (0.0018 * price), "Sell-Side Liquidity (SSL) [S1 Sweep]", 0.65f, "M15"),
            LiquidityPool(price - (0.0035 * price), "Intermediate Term Low [SSL Daily Anchor]", 0.94f, "Daily")
        )
    }

    fun selectAsset(asset: MarketAsset) {
        _selectedAsset.value = asset
        generateSimulatedOrderbook(asset.price)
        generateSimulatedLiquidityPools(asset.symbol, asset.price)
        addLog("Syncing order flow metrics with asset: ${asset.symbol}")
    }

    private fun startLiveSimulation() {
        viewModelScope.launch(Dispatchers.Default) {
            var counter = 0
            while (true) {
                delay(3000)
                counter++

                // Update market prices and indicator curves
                val updated = _marketAssets.value.map { asset ->
                    val jitterPercent = Random.nextDouble(-0.0006, 0.0007)
                    val newPrice = asset.price * (1.0 + jitterPercent)
                    val formattedPrice = String.format(Locale.US, if (asset.symbol.contains("USD") && !asset.symbol.startsWith("BTC")) "%.4f" else "%.2f", newPrice).toDouble()

                    val smoothChange = asset.changePercent + (jitterPercent * 10.0)
                    val changeFormatted = String.format(Locale.US, "%.2f", smoothChange).toDouble()

                    // recalculate simple moving EMA drift
                    val smoothEMA9 = asset.ema9 * 0.95 + newPrice * 0.05
                    val smoothEMA21 = asset.ema21 * 0.98 + newPrice * 0.02
                    val smoothEMA50 = asset.ema50 * 0.99 + newPrice * 0.01

                    // RSI oscillation
                    val baseRSi = asset.rsi + (jitterPercent * 1000.0)
                    val finalRsi = baseRSi.coerceIn(15.0, 85.0)

                    // Bollinger Bands expands with volatility
                    val dev = asset.bbandUpper - asset.bbandMiddle
                    val newUpper = smoothEMA21 + (dev * (1.0 + Random.nextDouble(-0.02, 0.02)))
                    val newLower = smoothEMA21 - (dev * (1.0 + Random.nextDouble(-0.02, 0.02)))

                    asset.copy(
                        price = formattedPrice,
                        changePercent = changeFormatted,
                        ema9 = smoothEMA9,
                        ema21 = smoothEMA21,
                        ema50 = smoothEMA50,
                        rsi = finalRsi,
                        bbandUpper = newUpper,
                        bbandLower = newLower,
                        bbandMiddle = smoothEMA21
                    )
                }

                _marketAssets.value = updated

                // Keep the detailed interactive widget synced
                _selectedAsset.value?.let { current ->
                    updated.find { it.symbol == current.symbol }?.let { matched ->
                        _selectedAsset.value = matched
                        if (counter % 3 == 0) {
                            generateSimulatedOrderbook(matched.price)
                        }
                    }
                }

                // Periodic AI Alerts triggers (to show Smart Money Concept live intelligence in action)
                if (counter % 5 == 0) {
                    val triggerAsset = updated.random()
                    val isBullish = triggerAsset.ema9 > triggerAsset.ema21
                    val smcLabel = if (isBullish) {
                        "[SMC TRIGGER] ${triggerAsset.symbol} H1 Fair Value Gap filled at ${String.format(Locale.US, "%.4f", triggerAsset.price)}. Dynamic OTE Retracement zones active."
                    } else {
                        "[SMC TRIGGER] ${triggerAsset.symbol} M15 Change in State Delivery (CISD) confirms bearish mitigation at ${String.format(Locale.US, "%.4f", triggerAsset.price)}."
                    }
                    withContext(Dispatchers.Main) {
                        addLog(smcLabel)
                        // Trigger a micro status update
                        val newList = _marketAssets.value.map {
                            if (it.symbol == triggerAsset.symbol) it.copy(recentSMCAlert = smcLabel) else it
                        }
                        _marketAssets.value = newList
                    }
                }
            }
        }
    }

    // MT5 account operations
    fun addMt5Account(login: String, broker: String, server: String, leverage: String, initialBalance: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val newAcc = Mt5Account(
                loginNumber = login,
                broker = broker,
                server = server,
                leverage = leverage,
                balance = initialBalance,
                equity = initialBalance,
                isCopyTarget = false
            )
            accountDao.insertAccount(newAcc)
            withContext(Dispatchers.Main) {
                addLog("Logged into MT5 account $login via broker: $broker ($server)")
            }
        }
    }

    fun removeMt5Account(account: Mt5Account) {
        viewModelScope.launch(Dispatchers.IO) {
            accountDao.deleteAccount(account)
            withContext(Dispatchers.Main) {
                addLog("Removed MT5 Broker credentials for Login: ${account.loginNumber}")
            }
        }
    }

    // Aizen execute order simulation
    fun triggerAizenOrderExecution(type: String) {
        val asset = _selectedAsset.value ?: return
        viewModelScope.launch(Dispatchers.Default) {
            withContext(Dispatchers.Main) {
                addLog("[AI EXECUTION INITIATED] Assessing $type order rules for ${asset.symbol} on ${selectedTimeframe.value}")
            }
            delay(1000)

            // Calculate confluences met
            var criteriaMet = 0
            if (confluenceSessionZone.value) criteriaMet++
            if (confluencePremDisc.value) criteriaMet++
            if (confluenceCrtSweep.value) criteriaMet++
            if (confluenceLtfMss.value) criteriaMet++
            if (confluenceFvgForming.value) criteriaMet++
            if (confluenceObMitg.value) criteriaMet++

            val percentage = (criteriaMet.toFloat() / 6.0f) * 100f

            if (percentage < 50f) {
                withContext(Dispatchers.Main) {
                    addLog("[AI EXECUTION REJECTED] Insufficient institutional alignment ($percentage%). AVOID UNNECESSARY RISK.")
                }
                return@launch
            }

            withContext(Dispatchers.Main) {
                addLog("[AI CONFIRMED] Confluence Alignment matches institutional parameters: ${criteriaMet}/6 indicators ($percentage%). Placing MT5 trade...")
            }
            delay(1500)

            val entry = asset.price
            val dev = if (type == "BUY") 0.003 else -0.003
            val slDev = if (type == "BUY") -0.0015 else 0.0015
            val tpPrice = entry * (1.0 + dev)
            val slPrice = entry * (1.0 + slDev)

            val signal = SavedSignal(
                symbol = asset.symbol,
                type = type,
                timeframe = selectedTimeframe.value,
                entryPrice = entry,
                tp = tpPrice,
                sl = slPrice,
                profitLoss = 0.0,
                status = "ACTIVE",
                narrative = "Aizen EA Automated Quad Confluence: $criteriaMet filters match. Session + Market Maker Cycle validated."
            )

            withContext(Dispatchers.IO) {
                signalDao.insertSignal(signal)
            }

            withContext(Dispatchers.Main) {
                addLog("[ORDER EXECUTED] $type ${asset.symbol} at $entry. TP: $tpPrice | SL: $slPrice")
                
                // Copy trades to all copy-active MT5 accounts
                val activeAccounts = mt5Accounts.value
                activeAccounts.forEach { acc ->
                    if (acc.isCopyTarget) {
                        addLog("[TRADE COPIER] Replicated order onto MT5 Server: ${acc.server} (Login: ${acc.loginNumber}) with target multiplier.")
                    }
                }
            }

            // Simulate trade resolution in 12 seconds
            delay(12000)
            val won = Random.nextBoolean()
            val outcomeProfit = if (won) Random.nextDouble(1500.0, 4800.0) else -Random.nextDouble(800.0, 1500.0)
            val finalStatus = if (won) "TP_HIT" else "SL_HIT"

            val latestSignals = savedSignals.value
            latestSignals.firstOrNull { it.symbol == asset.symbol && it.status == "ACTIVE" }?.let { activeSig ->
                val resolved = activeSig.copy(
                    profitLoss = outcomeProfit,
                    status = finalStatus
                )
                withContext(Dispatchers.IO) {
                    signalDao.insertSignal(resolved)
                    
                    // Update copy active balances in DB
                    val copyAcc = mt5Accounts.value.firstOrNull { it.isCopyTarget }
                    if (copyAcc != null) {
                        val newBal = copyAcc.balance + outcomeProfit
                        accountDao.updateBalanceEquity(copyAcc.id, newBal, newBal)
                    }
                }

                withContext(Dispatchers.Main) {
                    if (won) {
                        addLog("[PROFIT REALISED] ${asset.symbol} trade hit Take-Profit (+$${String.format(Locale.US, "%.2f", outcomeProfit)}). Account balance updated successfully!")
                    } else {
                        addLog("[PROTECTIVE SL HIT] ${asset.symbol} trade closed on protective stop (-$${String.format(Locale.US, "%.2f", -outcomeProfit)}). Risk preserved.")
                    }
                }
            }
        }
    }

    // Trigger AI Voice / Gemini Market Advisor analysis
    fun askAizenAI(customQuestion: String = "") {
        val asset = _selectedAsset.value ?: return
        viewModelScope.launch {
            _geminiLoading.value = true
            _geminiResponse.value = ""
            addLog("Aizen AI Engine: Requesting institutional narrative generation via Gemini...")

            val prompt = if (customQuestion.isNotEmpty()) {
                "User asked: '$customQuestion'. As AizenEA senior institutional analyst specializing in SMC, ICT, Candle Range Theory (CRT), and Global Macro narrative, provide a comprehensive hedge-fund level response for this query. Use high levels of financial precision."
            } else {
                """
                Create a professional institutional-grade Smart Money Concept (SMC) & ICT analysis report for ${asset.name} (${asset.symbol}). Price is ${asset.price}.
                RSI is ${String.format(Locale.US, "%.1f", asset.rsi)}. 
                EMA-9: ${String.format(Locale.US, "%.4f", asset.ema9)}, EMA-21: ${String.format(Locale.US, "%.4f", asset.ema21)}, EMA-50: ${String.format(Locale.US, "%.4f", asset.ema50)}.
                Daily Pivot is ${String.format(Locale.US, "%.4f", asset.dailyPivot)}.
                Include specific assessments on:
                1. Market Structure Narrative Range (MSNR) phase (Are we in Accumulation, Manipulation, Displacement, or Distribution/Reaccumulation?)
                2. Premium & Discount arrays (Fibonacci 62-79% OTE zones)
                3. Session Liquidity Model (London sweep potential)
                4. Candle Range Theory (CRT) triggers
                """
            }

            val response = withContext(Dispatchers.IO) {
                GeminiClient.analyzeMarket(prompt)
            }

            _geminiResponse.value = response
            _geminiLoading.value = false
            addLog("Aizen AI Engine: Received narrative analysis report.")
        }
    }

    fun clearHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            signalDao.clearAllSignals()
            withContext(Dispatchers.Main) {
                addLog("Cleared all historical Signal telemetry data.")
            }
        }
    }
}
