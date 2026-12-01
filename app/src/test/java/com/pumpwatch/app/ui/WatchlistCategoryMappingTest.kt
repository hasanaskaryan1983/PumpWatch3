package com.pumpwatch.app.ui

import com.pumpwatch.app.store.WatchCoin
import com.pumpwatch.app.store.WatchGroup
import org.junit.Assert.assertEquals
import org.junit.Test

class WatchlistCategoryMappingTest {

    @Test
    fun `watchGroupsToCategories preserves group id and maps coins`() {
        val group = WatchGroup(
            id = "group-1",
            name = "گروه تست",
            coins = listOf(
                WatchCoin(id = "btc", symbol = "BTC", name = "Bitcoin")
            )
        )

        val categories = watchGroupsToCategories(listOf(group))

        assertEquals(1, categories.size)
        assertEquals("group-1", categories[0].groupId)
        assertEquals("گروه تست", categories[0].name)
        assertEquals(1, categories[0].coins.size)
        assertEquals("btc", categories[0].coins[0].coinId)
        assertEquals("BTC", categories[0].coins[0].symbol)
        assertEquals("Bitcoin", categories[0].coins[0].name)
    }

    @Test
    fun `watchGroupsToCategories returns default category for empty groups`() {
        val categories = watchGroupsToCategories(emptyList())

        assertEquals(1, categories.size)
        assertEquals("پیش‌فرض", categories[0].name)
        assertEquals("", categories[0].groupId)
        assertEquals(0, categories[0].coins.size)
    }
}
