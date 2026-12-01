package com.pumpwatch.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ForensicsFollowWhaleTest {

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
    fun `forensics has follow button with real address not N-A`() {
        val src = repoFile("com/pumpwatch/app/ui/WalletForensics.kt").readText()

        // دکمهٔ follow باید وجود داشته باشد
        assertTrue("Follow button missing", src.contains("❤️ دنبال"))

        // باید از آدرس واقعی کیف استفاده کند (w.addr)
        assertTrue("Must use w.addr", src.contains("w.addr"))

        // نباید N/A هاردکد باشد
        assertFalse("Must not hardcode N/A", src.contains("address = \"N/A\""))

        // باید آستانهٔ adaptive داشته باشد
        assertTrue("Must have adaptive threshold", src.contains("coerceAtLeast(10_000.0)"))
    }

    @Test
    fun `forensics imports FollowedWhalesStore`() {
        val src = repoFile("com/pumpwatch/app/ui/WalletForensics.kt").readText()
        assertTrue("Must import FollowedWhalesStore", src.contains("import com.pumpwatch.app.data.FollowedWhalesStore"))
        assertTrue("Must import FollowedWhale", src.contains("import com.pumpwatch.app.data.FollowedWhale"))
    }

    @Test
    fun `addWhale rejects invalid addresses even from forensics`() {
        // گارد Store باید حتی اگر فورنزیک آدرس نامعتبر بفرستد، رد کند
        assertFalse(FollowedWhalesStore.isValidFollowAddress("N/A"))
        assertFalse(FollowedWhalesStore.isValidFollowAddress(""))
        assertFalse(FollowedWhalesStore.isValidFollowAddress("invalid"))
    }
}
