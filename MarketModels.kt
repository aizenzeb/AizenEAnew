package com.example.data.model

import com.example.data.database.Mt5Account
import com.example.data.database.SavedSignal

data class MarketAsset(
    val name: String,
    val symbol: String,
    val price: Double,
    val changePercent: Double,
    val ema9: Double,
    val ema21: Double,
    val ema50: Double,
    val rsi: Double,
    val bbandUpper: Double,
    val bbandMiddle: Double,
    val bbandLower: Double,
    val dailyPivot: Double,
    val s1: Double,
    val s2: Double,
    val r1: Double,
    val r2: Double,
    val trend: String, // "BULLISH", "BEARISH", "SIDEWAYS"
    val recentSMCAlert: String = ""
)

data class NewsEvent(
    val title: String,
    val description: String,
    val impact: String, // "HIGH" (NFP, CPI, interest rate speech), "MEDIUM", "LOW"
    val time: String,
    val sentiment: String // "BULLISH", "BEARISH", "NEUTRAL"
)

data class OrderBookLevel(
    val price: Double,
    val buyVolume: Double,
    val sellVolume: Double,
    val isLiquidityVoid: Boolean = false,
    val isOrderBlock: Boolean = false
)

data class LiquidityPool(
    val price: Double,
    val description: String, // "Buy-side liquidity (BSL)", "Sell-side liquidity (SSL)"
    val strength: Float, // 0.0 to 1.0 representation
    val timeframe: String // "H4", "H1", "M15"
)
