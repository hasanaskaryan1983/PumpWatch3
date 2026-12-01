package com.pumpwatch.app.store

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * P1-1 گام ۴a: تست یکپارچگی pipeline هشدار واچ‌لیست.
 *
 * این تست بدون شبکه و بدون Android Keystore اجرا می‌شود و مسیر منطقی Worker را پوشش می‌دهد:
 * ۱. ساخت گروه/کوین/هشدار
 * ۲. ارزیابی قیمت
 * ۳. fire شدن هشدار
 * ۴. markTriggered
 * ۵. جلوگیری از fire مجدد تا rearm
 * ۶. rearm و fire مجدد
 */
class WatchlistPipelineIntegrationTest {

    private fun alert(
        id: String = "a1",
        above: Boolean = true,
        threshold: Double = 50000.0,
        triggeredAt: Long? = null,
        triggeredPrice: Double? = null
    ): WatchAlert = WatchAlert(
        id = id,
        above = above,
        threshold = threshold,
        triggeredAt = triggeredAt,
        triggeredPrice = triggeredPrice
    )

    private fun coin(
        id: String = "btc",
        symbol: String = "BTC",
        name: String = "Bitcoin",
        alerts: List<WatchAlert> = emptyList()
    ): WatchCoin = WatchCoin(
        id = id,
        symbol = symbol,
        name = name,
        alerts = alerts
    )

    private fun group(
        id: String = "g1",
        name: String = "Main",
        coins: List<WatchCoin> = emptyList()
    ): WatchGroup = WatchGroup(
        id = id,
        name = name,
        coins = coins
    )

    @Test
    fun `alert pipeline fires marks suppresses duplicate and can rearm`() {
        val initialAlert = alert(id = "a1", above = true, threshold = 50000.0)
        val initialCoin = coin(id = "btc", alerts = listOf(initialAlert))
        val initialGroup = group(id = "g1", coins = listOf(initialCoin))
        val groups = listOf(initialGroup)

        val prices = mapOf("btc" to 55000.0)

        // ۱) ارزیابی اولیه: هشدار باید fire شود
        val fired = WatchlistStore.evaluate(groups) { coinId -> prices[coinId] }
        assertEquals(1, fired.size)
        assertEquals("g1", fired[0].first)
        assertEquals("btc", fired[0].second)
        assertEquals("a1", fired[0].third.id)

        // ۲) markTriggered: زمان و قیمت trigger ثبت شود
        val updated = WatchlistStore.markTriggered(
            groups = groups,
            fired = fired,
            priceOf = { coinId -> prices[coinId] },
            nowMs = 12345L
        )

        val triggeredAlert = updated[0].coins[0].alerts[0]
        assertEquals(12345L, triggeredAlert.triggeredAt)
        assertEquals(55000.0, triggeredAlert.triggeredPrice!!, 0.0001)

        // ۳) ارزیابی مجدد بدون rearm: نباید دوباره fire شود
        val refireBeforeRearm = WatchlistStore.evaluate(updated) { coinId -> prices[coinId] }
        assertTrue(refireBeforeRearm.isEmpty())

        // ۴) rearm مصنوعی: triggeredAt/triggeredPrice پاک شود
        val rearmed = updated.map { g ->
            g.copy(
                coins = g.coins.map { c ->
                    c.copy(
                        alerts = c.alerts.map { a ->
                            if (a.id == "a1") {
                                a.copy(triggeredAt = null, triggeredPrice = null)
                            } else {
                                a
                            }
                        }
                    )
                }
            )
        }

        val rearmedAlert = rearmed[0].coins[0].alerts[0]
        assertNull(rearmedAlert.triggeredAt)
        assertNull(rearmedAlert.triggeredPrice)

        // ۵) بعد از rearm، اگر قیمت هنوز بالاتر از آستانه است، باید دوباره fire شود
        val firedAfterRearm = WatchlistStore.evaluate(rearmed) { coinId -> prices[coinId] }
        assertEquals(1, firedAfterRearm.size)
        assertEquals("a1", firedAfterRearm[0].third.id)
    }

    @Test
    fun `alert pipeline supports above and below thresholds independently`() {
        val aboveAlert = alert(id = "above", above = true, threshold = 50000.0)
        val belowAlert = alert(id = "below", above = false, threshold = 3000.0)

        val btc = coin(id = "btc", symbol = "BTC", name = "Bitcoin", alerts = listOf(aboveAlert))
        val eth = coin(id = "eth", symbol = "ETH", name = "Ethereum", alerts = listOf(belowAlert))
        val groups = listOf(group(id = "g1", coins = listOf(btc, eth)))

        val prices = mapOf(
            "btc" to 55000.0,
            "eth" to 2500.0
        )

        val fired = WatchlistStore.evaluate(groups) { coinId -> prices[coinId] }

        assertEquals(2, fired.size)
        assertTrue(fired.any { it.second == "btc" && it.third.id == "above" })
        assertTrue(fired.any { it.second == "eth" && it.third.id == "below" })

        val updated = WatchlistStore.markTriggered(
            groups = groups,
            fired = fired,
            priceOf = { coinId -> prices[coinId] },
            nowMs = 999L
        )

        val btcAlert = updated[0].coins.first { it.id == "btc" }.alerts[0]
        val ethAlert = updated[0].coins.first { it.id == "eth" }.alerts[0]

        assertEquals(999L, btcAlert.triggeredAt)
        assertEquals(55000.0, btcAlert.triggeredPrice!!, 0.0001)

        assertEquals(999L, ethAlert.triggeredAt)
        assertEquals(2500.0, ethAlert.triggeredPrice!!, 0.0001)
    }
}
