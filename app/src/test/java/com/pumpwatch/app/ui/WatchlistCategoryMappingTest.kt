package com.pumpwatch.app.ui

import com.pumpwatch.app.store.WatchAlert
import com.pumpwatch.app.store.WatchCoin
import com.pumpwatch.app.store.WatchGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchlistCategoryMappingTest {

    @Test
    fun `watchGroupsToCategories preserves group id coins and alerts`() {
        val group = WatchGroup(
            id = "group-1",
            name = "گروه تست",
            coins = listOf(
                WatchCoin(
                    id = "btc", symbol = "BTC", name = "Bitcoin",
                    alerts = listOf(WatchAlert(id = "a1", above = true, threshold = 50000.0))
                )
            )
        )
        val categories = watchGroupsToCategories(listOf(group))
        assertEquals(1, categories.size)
        assertEquals("group-1", categories[0].groupId)
        val coin = categories[0].coins[0]
        assertEquals("btc", coin.coinId)
        assertEquals(1, coin.alerts.size)
        val alert = coin.alerts[0]
        assertEquals("a1", alert.id)
        assertEquals(AlertCondition.ABOVE, alert.condition)
        assertEquals(50000.0, alert.price, 0.0001)
        assertTrue(alert.isActive)
    }

    @Test
    fun `watchGroupsToCategories maps below and triggered alerts`() {
        val group = WatchGroup(
            id = "g", name = "G",
            coins = listOf(
                WatchCoin(
                    id = "eth", symbol = "ETH", name = "Ethereum",
                    alerts = listOf(
                        WatchAlert(id = "a2", above = false, threshold = 3000.0, triggeredAt = 1000L, triggeredPrice = 2500.0)
                    )
                )
            )
        )
        val alert = watchGroupsToCategories(listOf(group))[0].coins[0].alerts[0]
        assertEquals(AlertCondition.BELOW, alert.condition)
        assertEquals(3000.0, alert.price, 0.0001)
        assertEquals(false, alert.isActive)
    }

    @Test
    fun `watchGroupsToCategories empty returns default`() {
        val categories = watchGroupsToCategories(emptyList())
        assertEquals(1, categories.size)
        assertEquals("پیش‌فرض", categories[0].name)
        assertEquals("", categories[0].groupId)
    }

    @Test
    fun `priceAlertToWatchAlert maps above below and rejects percent`() {
        val above = priceAlertToWatchAlert(PriceAlert("a1", AlertCondition.ABOVE, 50000.0, true))
        val below = priceAlertToWatchAlert(PriceAlert("a2", AlertCondition.BELOW, 3000.0, true))
        val up = priceAlertToWatchAlert(PriceAlert("a3", AlertCondition.CHANGE_UP, 5.0, true))
        val down = priceAlertToWatchAlert(PriceAlert("a4", AlertCondition.CHANGE_DOWN, 5.0, true))
        assertNotNull(above)
        assertNotNull(below)
        assertEquals(true, above!!.above)
        assertEquals(50000.0, above.threshold, 0.0001)
        assertEquals(false, below!!.above)
        assertEquals(3000.0, below.threshold, 0.0001)
        assertNull(up)
        assertNull(down)
    }
}
