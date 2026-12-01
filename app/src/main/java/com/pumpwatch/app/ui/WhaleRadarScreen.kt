package com.pumpwatch.app.ui

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pumpwatch.app.data.DataEnvelope
import com.pumpwatch.app.data.DataStatus
import com.pumpwatch.app.data.FollowedWhale
import com.pumpwatch.app.data.FollowedWhalesStore
import com.pumpwatch.app.data.ServedFrom
import com.pumpwatch.app.engine.WhaleFlowEngine
import com.pumpwatch.app.engine.WhaleFlowResult
import com.pumpwatch.app.ui.components.GlassCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WhaleRadarScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var subTab by remember { mutableStateOf(0) }
    var info by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            // 🚀 P0 Tab 03: صداقت محصول و سلب مسئولیت شفاف
            EditorialPageHeader(
                eyebrow = "ON-CHAIN · MACRO FLOW",
                title = "رصد جریان‌های کلان",
                subtitle = "تحلیل جریان‌های نمونه با حجم بالا (Notional Flow). این خروجی پژوهشی است و ادعای مالکیت کیف پول یا پیش‌بینی قطعی ندارد.",
                accent = PumpWatchPalette.TabWhale
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    label = { Text("📊 تحلیل نماد", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PumpWatchPalette.TabWhale,
                        selectedLabelColor = PumpWatchPalette.Ink,
                        containerColor = PumpWatchPalette.Glass,
                        labelColor = PumpWatchPalette.Muted
                    )
                )
                FilterChip(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    label = { Text("❤️ لیست رصد", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PumpWatchPalette.TabWhale,
                        selectedLabelColor = PumpWatchPalette.Ink,
                        containerColor = PumpWatchPalette.Glass,
                        labelColor = PumpWatchPalette.Muted
                    )
                )
            }
            if (info.isNotEmpty()) {
                GlassCard(accent = PumpWatchPalette.TabWhale, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(info, fontSize = 10.sp, color = PumpWatchPalette.Positive, modifier = Modifier.weight(1f))
                        Button(
                            onClick = { info = "" },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("✖", fontSize = 10.sp, color = PumpWatchPalette.Text)
                        }
                    }
                }
            }
        }

        when (subTab) {
            0 -> WhaleAnalysisTab(context, scope) { msg -> info = msg }
            1 -> FollowedWhalesTab(context, scope) { msg -> info = msg }
        }
    }
}

@Composable
private fun WhaleAnalysisTab(context: Context, scope: kotlinx.coroutines.CoroutineScope, onInfo: (String) -> Unit) {
    var symbol by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    
    // 🚀 P0 Tab 03: استفاده از DataEnvelope برای مدیریت دقیق وضعیت‌ها
    var envelope by remember { mutableStateOf<DataEnvelope<WhaleFlowResult>?>(null) }

    fun analyze() {
        // P0-6: رادار آدرس واقعی نهنگ ندارد → دنبال‌کردن اینجا غیرفعال است.
                        Button(
                            onClick = { },
                            enabled = false,
                            colors = ButtonDefaults.buttonColors(
                                disabledContainerColor = PumpWatchPalette.Muted,
                                disabledContentColor = PumpWatchPalette.Ink
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("❤️ ردیابی نهنگ فقط از فورنزیک (آدرس واقعی)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "این نما آدرس کیف نهنگ ندارد؛ برای دنبال‌کردن، از تب فورنزیک روی آدرس واقعی اقدام کنید.",
                            fontSize = 10.sp, color = PumpWatchPalette.Muted
                        )
                    }
                }
            }
            else -> { /* حالت پیش‌فرض: چیزی نمایش نده تا زمانی که داده بیاید */ }
        }
    }
}

@Composable
private fun FollowedWhalesTab(context: Context, scope: kotlinx.coroutines.CoroutineScope, onInfo: (String) -> Unit) {
    var followedWhales by remember { mutableStateOf<List<FollowedWhale>>(emptyList()) }
    val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.US)

    LaunchedEffect(Unit) { followedWhales = FollowedWhalesStore.load(context) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GlassCard(accent = PumpWatchPalette.TabWhale, modifier = Modifier.fillMaxWidth()) {
            Column {
                // 🚀 P0 Tab 03: خنثی‌سازی ادبیات
                Text("❤️ نمادهای تحت رصد (آستانه حجم بالا)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PumpWatchPalette.Text)
                Text("در صورت ثبت تراکنش با حجم بالاتر از آستانهٔ تعریف‌شده، اعلان ارسال می‌شود", fontSize = 10.sp, color = PumpWatchPalette.Muted)
                Spacer(Modifier.height(8.dp))
                Text("تعداد نمادهای فعال: ${followedWhales.size}", fontSize = 11.sp, color = PumpWatchPalette.Info)
            }
        }

        if (followedWhales.isEmpty()) {
            GlassCard(accent = PumpWatchPalette.TabWhale, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🔍", fontSize = 32.sp)
                    Text("هنوز نمادی را به لیست رصد اضافه نکرده‌اید", fontSize = 11.sp, color = PumpWatchPalette.Muted)
                    Text("از تب «تحلیل نماد»، یک ارز را بررسی و به لیست اضافه کنید", fontSize = 10.sp, color = PumpWatchPalette.MutedDim)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                items(followedWhales) { whale ->
                    GlassCard(accent = PumpWatchPalette.TabWhale, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("📊", fontSize = 16.sp)
                                Spacer(Modifier.width(6.dp))
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(whale.symbol, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PumpWatchPalette.Text)
                                    Text("افزوده شده در: ${sdf.format(Date(whale.followedAt))}", fontSize = 9.sp, color = PumpWatchPalette.Muted)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("آستانهٔ اعلان:", fontSize = 9.sp, color = PumpWatchPalette.Muted)
                                Text("$${String.format(Locale.US, "%,.0f", whale.alertThreshold)}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PumpWatchPalette.Warning)
                            }
                            Button(
                                onClick = {
                                    FollowedWhalesStore.removeWhale(context, whale.address)
                                    followedWhales = FollowedWhalesStore.load(context)
                                    onInfo("❌ از لیست رصد حذف شد")
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PumpWatchPalette.Negative.copy(alpha = 0.3f),
                                    contentColor = PumpWatchPalette.Text
                                ),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("❌ حذف از لیست رصد", fontSize = 10.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}
