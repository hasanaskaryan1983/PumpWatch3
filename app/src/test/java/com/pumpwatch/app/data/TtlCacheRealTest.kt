package com.pumpwatch.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * P0-8: بازنویسی تست‌های تهی (I11)
 * این تست مستقیماً کلاس واقعی TtlCache را هدف قرار می‌دهد، نه یک شبیه‌سازی ساختگی.
 * شامل Mutation Sanity: اگر منطق LRU یا TTL در کد اصلی خراب شود، این تست‌ها قرمز می‌شوند.
 */
class TtlCacheRealTest {

    @Test
    fun `real TtlCache evicts least recently used, not oldest`() {
        // ظرفیت ۲، TTL طولانی (برای تمرکز روی تست LRU)
        val cache = TtlCache<String>(ttlMillis = 10_000L, maxEntries = 2)
        
        cache.put("A", "ValueA")
        cache.put("B", "ValueB")
        
        // دسترسی به "A" تا به‌عنوان "اخیراً استفاده‌شده" ثبت شود
        val accessedA = cache.get("A")
        assertEquals("ValueA", accessedA)
        
        // درج "C" باید باعث حذف "B" شود (چون "B" کم‌استفاده‌ترین است)، نه "A"
        cache.put("C", "ValueC")
        
        // Mutation Sanity: اگر TtlCache فقط قدیمی‌ترین را حذف کند (FIFO)، این تست شکست می‌خورد
        assertNotNull("A باید باقی بماند چون اخیراً دسترسی داشته", cache.get("A"))
        assertNull("B باید حذف شود چون کم‌استفاده‌ترین بوده", cache.get("B"))
        assertNotNull("C باید وجود داشته باشد", cache.get("C"))
    }

    @Test
    fun `real TtlCache expires items after TTL`() {
        // TTL بسیار کوتاه برای تست سریع انقضا بدون انتظار طولانی
        val cache = TtlCache<String>(ttlMillis = 10L, maxEntries = 10)
        
        cache.put("ExpiredKey", "Value")
        assertNotNull(cache.get("ExpiredKey"))
        
        // انتظار بیشتر از TTL
        Thread.sleep(15L)
        
        // Mutation Sanity: اگر TTL در کد اصلی نادیده گرفته شود، این تست شکست می‌خورد
        assertNull("کلید باید پس از انقضای TTL حذف شود", cache.get("ExpiredKey"))
    }

    @Test
    fun `real TtlCache getOrPut works and respects TTL`() {
        var loadCount = 0
        val cache = TtlCache<String>(ttlMillis = 10_000L, maxEntries = 10)
        
        val result1 = cache.getOrPut("Key1") {
            loadCount++
            "LoadedValue"
        }
        
        assertEquals("LoadedValue", result1)
        assertEquals(1, loadCount) // فقط یک بار لود شده
        
        val result2 = cache.getOrPut("Key1") {
            loadCount++
            "ShouldNotLoad"
        }
        
        assertEquals("LoadedValue", result2)
        assertEquals(1, loadCount) // باید از کش خوانده شود، loader اجرا نشود
    }
}
