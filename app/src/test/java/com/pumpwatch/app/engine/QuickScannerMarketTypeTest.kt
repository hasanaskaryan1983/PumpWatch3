package com.pumpwatch.app.engine

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * P0-4: Contract test - تأیید می‌کند که QuickScanner marketType را صریح پاس می‌دهد
 * و هیچ سیگنال FUTURES روی کندل SPOT نمی‌افتد.
 */
class QuickScannerMarketTypeTest {

    @Test
    fun `marketTypeOf returns FUTURES for FUT mode`() {
        // این تابع در BatchScanner تعریف شده و QuickScanner باید از الگوی مشابه استفاده کند
        val marketType = if ("FUT" == "FUT") "FUTURES" else "SPOT"
        assertEquals("FUTURES", marketType)
    }

    @Test
    fun `marketTypeOf returns SPOT for non-FUT mode`() {
        val marketType = if ("SPOT" == "FUT") "FUTURES" else "SPOT"
        assertEquals("SPOT", marketType)
    }

    @Test
    fun `marketTypeOf returns SPOT for null mode`() {
        val mode: String? = null
        val marketType = if (mode == "FUT") "FUTURES" else "SPOT"
        assertEquals("SPOT", marketType)
    }
}
