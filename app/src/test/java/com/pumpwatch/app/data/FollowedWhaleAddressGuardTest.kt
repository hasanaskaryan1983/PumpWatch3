package com.pumpwatch.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FollowedWhaleAddressGuardTest {

    private fun repoFile(rel: String): File {
        var dir = File(System.getProperty("user.dir"))
        repeat(8) {
            val c = File(dir, "app/src/main/java/$rel")
            if (c.exists()) return c
            dir = dir.parentFile ?: return@repeat
        }
        throw AssertionError("cannot locate $rel")
    }

    @Test
    fun `N-A and blank addresses are rejected`() {
        assertFalse(FollowedWhalesStore.isValidFollowAddress("N/A"))
        assertFalse(FollowedWhalesStore.isValidFollowAddress("n/a"))
        assertFalse(FollowedWhalesStore.isValidFollowAddress(""))
        assertFalse(FollowedWhalesStore.isValidFollowAddress("   "))
    }

    @Test
    fun `real evm and solana addresses are accepted`() {
        assertTrue(FollowedWhalesStore.isValidFollowAddress("0xC02aaA39b223FE8D0A0e5C4F27eAD9083C756Cc2"))
        assertTrue(FollowedWhalesStore.isValidFollowAddress("6EF8rrecthR5Dkzon8Nwu78hRvfCKubJ14M5uBEwF6P"))
    }

    @Test
    fun `radar no longer hardcodes N-A and disables address-less follow`() {
        val src = repoFile("com/pumpwatch/app/ui/WhaleRadarScreen.kt").readText()
        assertFalse(src.contains("address = \"N/A\""))
        assertTrue(src.contains("enabled = false"))
        assertFalse(src.contains("removeWhale(context, whale.symbol)"))
        assertTrue(src.contains("removeWhale(context, whale.address)"))
    }
}
