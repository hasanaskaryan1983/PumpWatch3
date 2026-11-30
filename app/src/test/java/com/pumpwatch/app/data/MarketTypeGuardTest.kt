package com.pumpwatch.app.data

import com.pumpwatch.app.engine.BatchScanner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class MarketTypeGuardTest {

    private fun repoFile(relativeFromAppMain: String): File {
        var dir = File(System.getProperty("user.dir"))
        repeat(8) {
            val candidate = File(dir, "app/src/main/java/$relativeFromAppMain")
            if (candidate.exists()) return candidate
            dir = dir.parentFile ?: return@repeat
        }
        throw AssertionError(
            "Cannot locate app/src/main/java/$relativeFromAppMain from ${System.getProperty("user.dir")}"
        )
    }

    @Test
    fun `batch scanner maps FUT mode to FUTURES and everything else to SPOT`() {
        assertEquals("FUTURES", BatchScanner.marketTypeOf("FUT"))
        assertEquals("SPOT", BatchScanner.marketTypeOf("SPOT"))
        assertEquals("SPOT", BatchScanner.marketTypeOf(""))
    }

    @Test
    fun `kline cache key includes marketType so spot and futures entries cannot collide`() {
        val spot = KlineCache.keyFor("BTCUSDT", "1h", 400, "SPOT")
        val fut = KlineCache.keyFor("BTCUSDT", "1h", 400, "FUTURES")

        assertEquals("BTCUSDT|1h|400|SPOT", spot)
        assertEquals("BTCUSDT|1h|400|FUTURES", fut)
        assertNotEquals(spot, fut)
    }

    @Test
    fun `quick scanner futures path fetches FUTURES klines and spot path fetches SPOT klines`() {
        val src = repoFile("com/pumpwatch/app/engine/QuickScanner.kt").readText()

        assertTrue(
            "QuickScanner must fetch 400 1h klines with explicit FUTURES",
            src.contains("400, \"FUTURES\"")
        )
        assertTrue(
            "QuickScanner must fetch 500 1h klines with explicit SPOT",
            src.contains("500, \"SPOT\"")
        )

        assertFalse(
            "QuickScanner must not call KlineCache.klines(..., 400) without marketType",
            Regex("KlineCache\\.klines\\([^)]*, 400\\s*\\)").containsMatchIn(src)
        )
        assertFalse(
            "QuickScanner must not call KlineCache.klines(..., 500) without marketType",
            Regex("KlineCache\\.klines\\([^)]*, 500\\s*\\)").containsMatchIn(src)
        )
    }
}
