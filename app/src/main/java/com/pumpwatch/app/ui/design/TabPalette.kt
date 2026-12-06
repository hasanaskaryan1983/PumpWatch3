package com.pumpwatch.app.ui.design

import androidx.compose.ui.graphics.Color
import com.pumpwatch.app.ui.PumpWatchPalette

object TabPalette {
    val Market = PumpWatchPalette.TabMarket
    val Alerts = PumpWatchPalette.TabAlerts
    val Whale = PumpWatchPalette.TabWhale
    val Assistant = PumpWatchPalette.TabAssistant
    val Backtest = PumpWatchPalette.TabBacktest
    val Meme = PumpWatchPalette.TabMeme
    val Trade = PumpWatchPalette.TabTrade
    val Wallet = PumpWatchPalette.TabWallet
    val Watchlist = PumpWatchPalette.TabWatchlist
    val Leaderboard = PumpWatchPalette.TabLeaderboard

    private val byKey: Map<String, Color> = mapOf(
        "market" to Market,
        "alerts" to Alerts,
        "whale" to Whale,
        "assistant" to Assistant,
        "backtest" to Backtest,
        "meme" to Meme,
        "trade" to Trade,
        "wallet" to Wallet,
        "watchlist" to Watchlist,
        "leaderboard" to Leaderboard,
    )

    fun accent(key: String): Color =
        byKey[key.lowercase()] ?: AppColor.Accent

    fun glow(c: Color): Color =
        c.copy(alpha = 0.14f)

    fun border(c: Color): Color =
        AppColor.Divider

    fun chip(c: Color): Color =
        AppColor.SurfaceHi
}
