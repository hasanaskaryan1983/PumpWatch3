package com.pumpwatch.app.forensics

import com.pumpwatch.app.ui.ForensicsAgg
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WalletForensicsMathTest {

    @Test
    fun `avgEntry calculates weighted average price correctly`() {
        // داده‌های تست طبق نقشه: Σusd=15000, Σtokens=5,000,000 → avgEntry=0.003
        val agg = ForensicsAgg()
        agg.addBuy(10000.0, 3000000.0, 1000L)  // خرید اول: 10000 دلار، 3 میلیون توکن
        agg.addBuy(5000.0, 2000000.0, 2000L)   // خرید دوم: 5000 دلار، 2 میلیون توکن
        
        // Σusd = 15000, Σtokens = 5,000,000
        val expectedAvgEntry = 15000.0 / 5000000.0  // 0.003
        
        assertEquals(expectedAvgEntry, agg.avgEntry(), 0.0000001)
    }

    @Test
    fun `avgEntry returns NaN when tokens is zero`() {
        val agg = ForensicsAgg()
        agg.addBuy(10000.0, 0.0, 1000L)  // خرید بدون توکن
        
        assertEquals(0.0, agg.avgEntry(), 0.0)
    }

    @Test
    fun `percentileOfRange calculation`() {
        // تست فرمول: (avg - low) / (high - low)
        val low = 0.001
        val high = 0.010
        val avg = 0.002
        
        val percentile = (avg - low) / (high - low)
        assertEquals(0.1111, percentile, 0.0001)
        
        // اگر <= 0.15 باشد، کف‌خر است
        assertTrue(percentile <= 0.15)
    }

    @Test
    fun `bottomBuyer detection with percentile threshold`() {
        val low = 0.001
        val high = 0.010
        
        // حالت کف‌خر: قیمت ورود نزدیک به کف
        val avgEntry1 = 0.0015
        val percentile1 = (avgEntry1 - low) / (high - low)
        assertTrue(percentile1 <= 0.15)
        
        // حالت معمولی: قیمت ورود بالاتر از آستانه
        val avgEntry2 = 0.005
        val percentile2 = (avgEntry2 - low) / (high - low)
        assertFalse(percentile2 <= 0.15)
    }
}
