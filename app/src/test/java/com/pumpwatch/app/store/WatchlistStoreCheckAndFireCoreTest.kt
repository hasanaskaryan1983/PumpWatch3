package com.pumpwatch.app.store

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * P1-1 گام ۴b: تست CI برای orchestration هشدار واچ‌لیست.
 *
 * این تست بدون شبکه، بدون Android Keystore و بدون WorkManager اجرا می‌شود.
 * هدف: اثبات منطق checkAndFireCore:
 *  - groups خالی
 *  - fire شدن هشدار
 *  - save موفق
 *  - notify با قیمت درست
 *  - save ناموفق → notify نه
 *  - alert قبلاً triggered → suppress
 */
class WatchlistStoreCheckAndFireCoreTest {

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
    fun `core returns zero and marks ok for empty groups`() {
        var eval: Boolean? = null
        var saveCalled = false
        var notifyCalled = false

        val result = WatchlistStore.checkAndFireCore(
            groups = emptyList(),
            priceOf = { _: String -> null },
            nowMs = 1L,
            save = { _: List<WatchGroup> ->
                saveCalled = true
                true
            },
            notifyOne = { _: WatchCoin, _: WatchAlert, _: Double? ->
                notifyCalled = true
            },
            markEvalOk = { ok -> eval = ok }
        )

        assertEquals(0, result)
        assertEquals(true, eval)
        assertFalse(saveCalled)
        assertFalse(notifyCalled)
    }

    @Test
    fun `core fires saves notifies and marks ok`() {
        val a = alert(id = "a1", above = true, threshold = 50000.0)
        val c = coin(id = "btc", symbol = "BTC", name = "Bitcoin", alerts = listOf(a))
        val g = group(id = "g1", name = "Main", coins = listOf(c))

        var savedGroups: List<WatchGroup>? = null
        var notified: Triple<WatchCoin, WatchAlert, Double?>? = null
        var eval: Boolean? = null

        val result = WatchlistStore.checkAndFireCore(
            groups = listOf(g),
            priceOf = { coinId ->
                when (coinId) {
                    "btc" -> 55000.0
                    else -> null
                }
            },
            nowMs = 12345L,
            save = { groups ->
                savedGroups = groups
                true
            },
            notifyOne = { coin, alert, price ->
                notified = Triple(coin, alert, price)
            },
            markEvalOk = { ok -> eval = ok }
        )

        assertEquals(1, result)
        assertEquals(true, eval)

        assertNotNull(savedGroups)
        val savedAlert = savedGroups!![0].coins[0].alerts[0]
        assertEquals(12345L, savedAlert.triggeredAt)
        assertEquals(55000.0, savedAlert.triggeredPrice!!, 0.0001)

        assertNotNull(notified)
        assertEquals("btc", notified!!.first.id)
        assertEquals("a1", notified.second.id)
        assertEquals(55000.0, notified.third!!, 0.0001)
    }

    @Test
    fun `core marks failure and does not notify when save fails`() {
        val a = alert(id = "a1", above = true, threshold = 50000.0)
        val c = coin(id = "btc", symbol = "BTC", name = "Bitcoin", alerts = listOf(a))
        val g = group(id = "g1", name = "Main", coins = listOf(c))

        var saveCalled = false
        var notifyCalled = false
        var saveFailedCalled = false
        var eval: Boolean? = null

        val result = WatchlistStore.checkAndFireCore(
            groups = listOf(g),
            priceOf = { coinId ->
                when (coinId) {
                    "btc" -> 55000.0
                    else -> null
                }
            },
            nowMs = 12345L,
            save = { _: List<WatchGroup> ->
                saveCalled = true
                false
            },
            notifyOne = { _: WatchCoin, _: WatchAlert, _: Double? ->
                notifyCalled = true
            },
            markEvalOk = { ok -> eval = ok },
            onSaveFailed = { saveFailedCalled = true }
        )

        assertEquals(0, result)
        assertTrue(saveCalled)
        assertFalse(notifyCalled)
        assertTrue(saveFailedCalled)
        assertEquals(false, eval)
    }

    @Test
    fun `core suppresses already triggered alerts`() {
        val a = alert(
            id = "a1",
            above = true,
            threshold = 50000.0,
            triggeredAt = 1000L,
            triggeredPrice = 51000.0
        )
        val c = coin(id = "btc", symbol = "BTC", name = "Bitcoin", alerts = listOf(a))
        val g = group(id = "g1", name = "Main", coins = listOf(c))

        var saveCalled = false
        var notifyCalled = false
        var eval: Boolean? = null

        val result = WatchlistStore.checkAndFireCore(
            groups = listOf(g),
            priceOf = { coinId ->
                when (coinId) {
                    "btc" -> 55000.0
                    else -> null
                }
            },
            nowMs = 12345L,
            save = { _: List<WatchGroup> ->
                saveCalled = true
                true
            },
            notifyOne = { _: WatchCoin, _: WatchAlert, _: Double? ->
                notifyCalled = true
            },
            markEvalOk = { ok -> eval = ok }
        )

        assertEquals(0, result)
        assertEquals(true, eval)
        assertFalse(saveCalled)
        assertFalse(notifyCalled)
    }
}
