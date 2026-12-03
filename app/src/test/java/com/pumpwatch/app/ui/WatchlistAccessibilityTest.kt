package com.pumpwatch.app.ui

import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.dp
import com.pumpwatch.app.store.WatchCoin
import com.pumpwatch.app.store.WatchGroup
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * P1-3: رگرسیون دسترسی‌پذیری — دکمه‌های اکشن باید contentDescription دقیق
 * و اندازهٔ لمسی استاندارد ۴۸dp داشته باشند.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WatchlistAccessibilityTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `watchlist action buttons have 48dp touch target and contentDescription`() {
        rule.setContent {
            WatchlistScreen(
                initialGroups = listOf(
                    WatchGroup(
                        name = "g",
                        coins = listOf(WatchCoin(id = "btc", symbol = "BTC", name = "Bitcoin"))
                    )
                )
            )
        }
        rule.mainClock.advanceTimeBy(500)

        val alert = rule.onNodeWithContentDescription("مدیریت هشدارهای قیمت برای BTC")
        alert.assertExists()
        alert.assertWidthIsAtLeast(48.dp)
        alert.assertHeightIsAtLeast(48.dp)

        val delete = rule.onNodeWithContentDescription("حذف BTC از این دستهٔ واچ‌لیست")
        delete.assertExists()
        delete.assertWidthIsAtLeast(48.dp)
        delete.assertHeightIsAtLeast(48.dp)
    }
}
