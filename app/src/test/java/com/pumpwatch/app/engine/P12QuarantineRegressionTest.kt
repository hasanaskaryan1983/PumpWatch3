package com.pumpwatch.app.engine

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.pumpwatch.app.store.StorageGuard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * P1-2: رگرسیون قرنطینه — دادهٔ خراب هرگز بی‌صدا دور ریخته نمی‌شود.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class P12QuarantineRegressionTest {

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private val prefs get() = ctx.getSharedPreferences("pumpwatch_prefs", 0)

    @Test
    fun `alertRules corrupt json is quarantined not silently dropped`() {
        prefs.edit().putString("alert_rules", "{broken").apply()
        val loaded = AlertRulesStore.load(ctx)
        assertTrue(loaded.isEmpty())
        assertTrue(StorageGuard.hasQuarantine(ctx, "pumpwatch_prefs", "alert_rules"))
        assertEquals("{broken", prefs.getString("alert_rules_quarantine", ""))
        assertNull(prefs.getString("alert_rules", null))
    }

    @Test
    fun `signalLogger corrupt json is quarantined not silently dropped`() {
        prefs.edit().putString("signal_logs", "{broken").apply()
        val loaded = SignalLogger.load(ctx)
        assertTrue(loaded.isEmpty())
        assertTrue(StorageGuard.hasQuarantine(ctx, "pumpwatch_prefs", "signal_logs"))
        assertEquals("{broken", prefs.getString("signal_logs_quarantine", ""))
        assertNull(prefs.getString("signal_logs", null))
    }

    @Test
    fun `notificationGuard corrupt json is quarantined not silently dropped`() {
        prefs.edit().putString("notif_guard_last_ts", "{broken").apply()
        val deliver = NotificationGuard.shouldDeliver(ctx, "k", 1000L)
        assertTrue(deliver)
        assertTrue(StorageGuard.hasQuarantine(ctx, "pumpwatch_prefs", "notif_guard_last_ts"))
        assertEquals("{broken", prefs.getString("notif_guard_last_ts_quarantine", ""))
        assertNull(prefs.getString("notif_guard_last_ts", null))
    }
}
