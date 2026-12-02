package com.pumpwatch.app.ui
import android.content.pm.ApplicationInfo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pumpwatch.app.data.ApiClient
import com.pumpwatch.app.data.CoinMarket
import com.pumpwatch.app.store.WatchCoin
import com.pumpwatch.app.store.WatchAlert
import com.pumpwatch.app.store.WatchGroup
import com.pumpwatch.app.store.WatchlistStore
import com.pumpwatch.app.data.DataEnvelope
import com.pumpwatch.app.data.DataStatus
import com.pumpwatch.app.data.ServedFrom
import com.pumpwatch.app.engine.Validators
import com.pumpwatch.app.ui.components.GlassCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

data class WatchlistCategory(
    val id: Int,
    val name: String,
    val coins: MutableList<WatchlistCoin> = mutableListOf(),
    val groupId: String = ""
)

data class WatchlistCoin(
    val coinId: String,
    val symbol: String,
    val name: String,
    val alerts: MutableList<PriceAlert> = mutableListOf()
)

fun watchGroupsToCategories(groups: List<WatchGroup>): List<WatchlistCategory> {
    if (groups.isEmpty()) {
        return listOf(WatchlistCategory(0, "پیش‌فرض"))
    }

    return groups.mapIndexed { index, g ->
        WatchlistCategory(
            id = index,
            name = g.name,
            coins = g.coins.map { c ->
                WatchlistCoin(
                    coinId = c.id,
                    symbol = c.symbol,
                    name = c.name,
                    alerts = c.alerts.map { a ->
                        PriceAlert(
                            id = a.id,
                            condition = if (a.above) AlertCondition.ABOVE else AlertCondition.BELOW,
                            price = a.threshold,
                            isActive = a.triggeredAt == null
                        )
                    }.toMutableList()
                )
            }.toMutableList(),
            groupId = g.id
        )
    }
}

fun priceAlertToWatchAlert(alert: PriceAlert): WatchAlert? = when (alert.condition) {
    AlertCondition.ABOVE -> WatchAlert(id = alert.id, above = true, threshold = alert.price)
    AlertCondition.BELOW -> WatchAlert(id = alert.id, above = false, threshold = alert.price)
    AlertCondition.CHANGE_UP, AlertCondition.CHANGE_DOWN -> null
}

data class PriceAlert(
    val id: String,
    val condition: AlertCondition,
    val price: Double,
    val isActive: Boolean = true
)

enum class AlertCondition {
    ABOVE, BELOW, CHANGE_UP, CHANGE_DOWN
}

sealed class WatchlistMarketState {
    object Idle : WatchlistMarketState()
    object Loading : WatchlistMarketState()
    data class Ready(val envelope: DataEnvelope<Map<String, CoinMarket>>) : WatchlistMarketState()
    data class Unavailable(val reason: String) : WatchlistMarketState()
}

private fun servedFromLabel(s: ServedFrom): String = when (s) {
    ServedFrom.NETWORK -> "دریافت مستقیم از شبکه"
    ServedFrom.DISK_CACHE -> "کش دیسک"
    ServedFrom.MEM_CACHE -> "کش حافظه"
    else -> "منبع نامشخص"
}

private fun fmtPrice(p: Double): String = when {
    p >= 1000 -> String.format(Locale.US, "$%,.2f", p)
    p >= 1 -> String.format(Locale.US, "$%.4f", p)
    p >= 0.01 -> String.format(Locale.US, "$%.5f", p)
    else -> String.format(Locale.US, "$%.6f", p)
}

@Composable
fun WatchlistScreen(
    onCoinClick: (CoinMarket) -> Unit = {},
    initialGroups: List<WatchGroup>? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val prefs = context.getSharedPreferences("pumpwatch_prefs", 0)
    val isStorageInsecure = prefs.getBoolean("secure_storage_fell_back", false)

    var selectedCategory by remember { mutableStateOf(0) }

    // P1-1 گام ۳: دسته‌ها از WatchlistStore خوانده/نوشته می‌شوند؛ در تست initialGroups تزریق می‌شود.
    val categories = remember(initialGroups) {
        mutableStateOf(
            runCatching {
                val groups = initialGroups ?: run {
                    val loaded = WatchlistStore.loadGroups(context)
                    if (loaded.isEmpty()) {
                        WatchlistStore.addGroup(context, "پیش‌فرض")
                        WatchlistStore.loadGroups(context)
                    } else {
                        loaded
                    }
                }
                watchGroupsToCategories(groups)
            }.getOrElse {
                watchGroupsToCategories(emptyList())
            }
        )
    }

    var marketState by remember { mutableStateOf<WatchlistMarketState>(WatchlistMarketState.Idle) }
    var showAddCoinDialog by remember { mutableStateOf(false) }
    var selectedCoinForAlert by remember { mutableStateOf<WatchlistCoin?>(null) }
    var showAlertDialog by remember { mutableStateOf(false) }

    // P1-1 گام ۵a: اجرای دستی DEBUG همان منطق MonitorWorker.checkAndFire
    var debugWatchlistCheckMessage by remember { mutableStateOf<String?>(null) }
    val isDebugBuild = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    // P1-1 گام ۵c: پیام نتیجهٔ ذخیره/حذف هشدار
    var alertMutationMessage by remember { mutableStateOf<String?>(null) }

    fun refreshPrices() {
        scope.launch {
            marketState = WatchlistMarketState.Loading
            try {
                val coins = withContext(Dispatchers.IO) { ApiClient.getTop1000Coins() }
                if (coins.isEmpty()) {
                    marketState = WatchlistMarketState.Unavailable("پاسخ خالی از منبع داده")
                } else {
                    val map = coins.associateBy { it.symbol.uppercase(Locale.US) }
                    marketState = WatchlistMarketState.Ready(
                        DataEnvelope(
                            data = map,
                            source = "coingecko",
                            observedAtMs = System.currentTimeMillis(),
                            receivedAtMs = System.currentTimeMillis(),
                            servedFrom = ServedFrom.NETWORK,
                            status = DataStatus.SUCCESS
                        )
                    )
                }
            } catch (t: Throwable) {
                marketState = WatchlistMarketState.Unavailable(t.message ?: "خطای نامشخص در دریافت داده")
            }
        }
    }

    LaunchedEffect(selectedCategory) {
        if ((categories.value.getOrNull(selectedCategory)?.coins?.isNotEmpty() == true) && marketState is WatchlistMarketState.Idle) {
            refreshPrices()
        }
    }

    val currentCategory = categories.value.getOrNull(selectedCategory) ?: WatchlistCategory(-1, "")
    val readyEnv = (marketState as? WatchlistMarketState.Ready)?.envelope
    val isStale = readyEnv?.let { (System.currentTimeMillis() - it.observedAtMs) / 1000L > 300 } ?: false

    val blockReason: String? = when {
        marketState is WatchlistMarketState.Loading -> "در حال دریافت دادهٔ بازار؛ ثبت هشدار تا پایان دریافت مسدود است (fail-closed)."
        marketState is WatchlistMarketState.Unavailable -> "دادهٔ بازار خوانا نیست؛ ثبت هشدار قیمتی مسدود است (fail-closed)."
        marketState is WatchlistMarketState.Idle -> "دادهٔ بازار بارگذاری نشده؛ ابتدا «بروزرسانی قیمت‌ها» را بزنید (fail-closed)."
        isStale -> "دادهٔ بازار کهنه است (بیش از ۵ دقیقه)؛ ثبت هشدار مسدود است (fail-closed)."
        else -> null
    }
    val allowMutation = blockReason == null

    Column(modifier = Modifier.fillMaxSize()) {
        EditorialPageHeader(
            eyebrow = "WATCHLIST · ADVANCED",
            title = "واچ‌لیست پیشرفته",
            subtitle = "۵ دسته • حداکثر ۱۰ ارز • هشدارهای چندگانه • داده‌ها برچسب منبع/سن دارند و ادعای زمان واقعی (live) نداریم",
            accent = PumpWatchPalette.TabWatchlist
        )

        if (isStorageInsecure) {
            GlassCard(accent = PumpWatchPalette.Negative, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                    Text("⚠️", fontSize = 20.sp, modifier = Modifier.padding(end = 12.dp))
                    Column {
                        Text("ذخیره‌سازی امن در دسترس نیست", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PumpWatchPalette.Negative)
                        Text("Keystore دستگاه فعال نیست. تغییرات شما در این نشست موقتی‌اند.", fontSize = 10.sp, color = PumpWatchPalette.Muted, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }
        }

        GlassCard(accent = PumpWatchPalette.Info, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                Text("ℹ️", fontSize = 16.sp, modifier = Modifier.padding(end = 8.dp))
                Column {
                    Text("ارزیابی توسط MonitorWorker", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("هشدارها در پس‌زمینه و با دادهٔ برچسب‌دار بررسی می‌شوند.", fontSize = 9.sp, color = PumpWatchPalette.Muted)
                }
            }
        }
        if (isDebugBuild) {
            GlassCard(accent = PumpWatchPalette.Warning, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🧪", fontSize = 16.sp, modifier = Modifier.padding(end = 8.dp))
                        Column {
                            Text("بررسی دستی هشدارها (DEBUG)", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text("همان WatchlistStore.checkAndFire را با داده واقعی اجرا می‌کند؛ مخصوص build دیباگ.", fontSize = 9.sp, color = PumpWatchPalette.Muted)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = {
                            scope.launch {
                                debugWatchlistCheckMessage = "در حال بررسی..."
                                try {
                                    val fired = withContext(Dispatchers.IO) {
                                        WatchlistStore.checkAndFire(context)
                                    }
                                    debugWatchlistCheckMessage = "✅ بررسی انجام شد؛ هشدارهای فعال‌شده: $fired"
                                } catch (t: Throwable) {
                                    debugWatchlistCheckMessage = "❌ خطا: ${t.message ?: t::class.java.simpleName}"
                                }
                            }
                        }) {
                            Text("▶ اجرای checkAndFire", fontSize = 10.sp, color = PumpWatchPalette.Warning)
                        }
                    }
                    val debugMsg = debugWatchlistCheckMessage
                    if (debugMsg != null) {
                        Text(debugMsg, fontSize = 9.sp, color = PumpWatchPalette.Muted, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }


        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (val st = marketState) {
                is WatchlistMarketState.Ready -> {
                    val env = st.envelope
                    Text(
                        "منبع: ${env.source} • سن: ${(System.currentTimeMillis() - env.observedAtMs) / 1000L}ث • ${servedFromLabel(env.servedFrom)}",
                        fontSize = 9.sp, color = PumpWatchPalette.Info, modifier = Modifier.weight(1f)
                    )
                    if (isStale) {
                        Text("⏰ کهنه", fontSize = 9.sp, color = PumpWatchPalette.Warning, fontWeight = FontWeight.Bold)
                    } else {
                        Text("✅ معتبر", fontSize = 9.sp, color = PumpWatchPalette.Positive, fontWeight = FontWeight.Bold)
                    }
                }
                is WatchlistMarketState.Loading -> Text("… در حال دریافت دادهٔ بازار", fontSize = 9.sp, color = PumpWatchPalette.Muted, modifier = Modifier.weight(1f))
                is WatchlistMarketState.Unavailable -> Text("⚠️ داده بازار در دسترس نیست: ${st.reason}", fontSize = 9.sp, color = PumpWatchPalette.Warning, modifier = Modifier.weight(1f))
                is WatchlistMarketState.Idle -> Text("دادهٔ بازار بارگذاری نشده", fontSize = 9.sp, color = PumpWatchPalette.Muted, modifier = Modifier.weight(1f))
            }
            TextButton(onClick = { refreshPrices() }, enabled = marketState !is WatchlistMarketState.Loading) {
                Text("↻ بروزرسانی قیمت‌ها", fontSize = 10.sp, color = PumpWatchPalette.TabWatchlist)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (0..4).forEach { index ->
                FilterChip(
                    selected = selectedCategory == index,
                    onClick = { selectedCategory = index },
                    label = { val cat = categories.value.getOrNull(index); Text("دسته ${index + 1} (${cat?.coins?.size ?: 0}/10)", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PumpWatchPalette.TabWatchlist,
                        selectedLabelColor = PumpWatchPalette.Ink,
                        containerColor = PumpWatchPalette.Glass,
                        labelColor = PumpWatchPalette.Muted
                    )
                )
            }
        }

        if (currentCategory.coins.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("این دسته خالی است", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("برای افزودن ارز، دکمهٔ زیر را بزنید", fontSize = 11.sp, color = PumpWatchPalette.Muted)
                    Button(
                        onClick = { showAddCoinDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = PumpWatchPalette.TabWatchlist, contentColor = PumpWatchPalette.Ink),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("+ افزودن ارز جدید", fontSize = 12.sp) }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(currentCategory.coins.size) { index ->
                    val coin = currentCategory.coins[index]

                    val market = readyEnv?.data?.get(coin.symbol.uppercase(Locale.US))
                    val priceText: String
                    val changeText: String
                    var changeColor: Color = PumpWatchPalette.Muted
                    var coverageNote: String? = null
                    when {
                        marketState is WatchlistMarketState.Loading -> { priceText = "…"; changeText = "" }
                        readyEnv != null && market != null -> {
                            priceText = fmtPrice(market.current_price)
                            val ch = market.price_change_percentage_24h
                            changeText = if (ch == null) "—" else String.format(Locale.US, "%+.2f%%", ch)
                            changeColor = if (ch == null) PumpWatchPalette.Muted else if (ch >= 0) PumpWatchPalette.Positive else PumpWatchPalette.Negative
                        }
                        readyEnv != null && market == null -> { priceText = "—"; changeText = ""; coverageNote = "خارج از پوشش منبع (Top 1000)" }
                        else -> { priceText = "—"; changeText = ""; coverageNote = "دادهٔ بازار در دسترس نیست" }
                    }

                    WatchlistCoinRow(
                        coin = coin,
                        priceText = priceText,
                        changeText = changeText,
                        changeColor = changeColor,
                        coverageNote = coverageNote,
                        onAlertClick = { selectedCoinForAlert = coin; showAlertDialog = true; alertMutationMessage = null },
                        onRemoveClick = { currentCategory.coins.removeAt(index) }
                    )
                }

                if (currentCategory.coins.size < 10) {
                    item {
                        Button(
                            onClick = { showAddCoinDialog = true },
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PumpWatchPalette.Glass),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("+ افزودن ارز جدید", fontSize = 12.sp) }
                    }
                } else {
                    item {
                        Text("⚠️ حداکثر ۱۰ ارز در این دسته مجاز است", fontSize = 9.sp, color = PumpWatchPalette.Warning, modifier = Modifier.padding(vertical = 8.dp))
                    }
                }
            }
        }
    }

    if (showAddCoinDialog) {
        AddCoinDialog(
            onDismiss = { showAddCoinDialog = false },
            onCoinSelected = { coinId, symbol, name ->
                val category = categories.value.getOrNull(selectedCategory)
                val newCoin = WatchlistCoin(coinId, symbol, name)

                category?.coins?.add(newCoin)
                categories.value = categories.value.toList()

                if (initialGroups == null && category != null && category.groupId.isNotEmpty()) {
                    val persisted = runCatching {
                        WatchlistStore.addCoin(
                            context,
                            category.groupId,
                            WatchCoin(id = coinId, symbol = symbol, name = name)
                        )
                    }.getOrDefault(false)

                    if (!persisted) {
                        category.coins.remove(newCoin)
                        categories.value = categories.value.toList()
                    }
                }

                showAddCoinDialog = false
                if (marketState is WatchlistMarketState.Idle) refreshPrices()
            }
        )
    }

    if (showAlertDialog && selectedCoinForAlert != null) {
        ManageAlertDialog(
            coin = selectedCoinForAlert!!,
            allowMutation = allowMutation,
            blockReason = blockReason,
            mutationMessage = alertMutationMessage,
            onDismiss = { showAlertDialog = false; selectedCoinForAlert = null; alertMutationMessage = null },
            onAlertAdded = { alert ->
                val coin = selectedCoinForAlert
                if (coin != null) {
                    if (initialGroups != null) {
                        coin.alerts.add(alert)
                        categories.value = categories.value.toList()
                    } else {
                        val watchAlert = priceAlertToWatchAlert(alert)
                        if (watchAlert == null) {
                            alertMutationMessage = "⚠️ هشدار درصدی فعلاً ذخیره نمی‌شود؛ فقط «بالاتر از» و «پایین‌تر از» پشتیبانی می‌شود."
                        } else if (currentCategory.groupId.isEmpty()) {
                            alertMutationMessage = "❌ گروه فعلی برای ذخیرهٔ هشدار نامعتبر است."
                        } else {
                            val persisted = runCatching {
                                WatchlistStore.addAlert(context, currentCategory.groupId, coin.coinId, watchAlert)
                            }.getOrDefault(false)
                            if (persisted) {
                                coin.alerts.add(alert)
                                categories.value = categories.value.toList()
                                alertMutationMessage = "✅ هشدار ذخیره شد."
                            } else {
                                alertMutationMessage = "❌ ذخیرهٔ هشدار ناموفق بود (ذخیره‌سازی امن)."
                            }
                        }
                    }
                }
            },
            onAlertRemoved = { alertId ->
                val coin = selectedCoinForAlert
                if (coin != null) {
                    if (initialGroups != null) {
                        coin.alerts.removeIf { it.id == alertId }
                        categories.value = categories.value.toList()
                    } else if (currentCategory.groupId.isEmpty()) {
                        alertMutationMessage = "❌ گروه فعلی برای حذف هشدار نامعتبر است."
                    } else {
                        val persisted = runCatching {
                            WatchlistStore.removeAlert(context, currentCategory.groupId, coin.coinId, alertId)
                        }.getOrDefault(false)
                        if (persisted) {
                            coin.alerts.removeIf { it.id == alertId }
                            categories.value = categories.value.toList()
                            alertMutationMessage = "✅ هشدار حذف شد."
                        } else {
                            alertMutationMessage = "❌ حذف هشدار ناموفق بود."
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun WatchlistCoinRow(
    coin: WatchlistCoin,
    priceText: String,
    changeText: String,
    changeColor: Color,
    coverageNote: String?,
    onAlertClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    GlassCard(accent = PumpWatchPalette.TabWatchlist, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(coin.symbol, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PumpWatchPalette.Text)
                    Text(coin.name, fontSize = 10.sp, color = PumpWatchPalette.Muted)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(priceText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PumpWatchPalette.Text)
                    if (changeText.isNotEmpty()) {
                        Text(changeText, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = changeColor)
                    }
                }
                // 🚀 P1-3: دکمه‌های اکشن با اندازهٔ لمسی ۴۸dp و توضیح دقیق برای دسترسی‌پذیری
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onAlertClick,
                        modifier = Modifier.size(48.dp).semantics { contentDescription = "مدیریت هشدارهای قیمت برای ${coin.symbol}" }
                    ) {
                        Icon(
                            Icons.Default.Notifications, 
                            contentDescription = null, 
                            tint = if (coin.alerts.isNotEmpty()) PumpWatchPalette.Warning else PumpWatchPalette.Muted
                        )
                    }
                    IconButton(
                        onClick = onRemoveClick,
                        modifier = Modifier.size(48.dp).semantics { contentDescription = "حذف ${coin.symbol} از این دستهٔ واچ‌لیست" }
                    ) {
                        Icon(
                            Icons.Default.Delete, 
                            contentDescription = null, 
                            tint = PumpWatchPalette.Negative
                        )
                    }
                }
            }

            if (coverageNote != null) {
                Text("⚪ $coverageNote", fontSize = 8.sp, color = PumpWatchPalette.Muted)
            }

            if (coin.alerts.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${coin.alerts.size} هشدار فعال", fontSize = 9.sp, color = PumpWatchPalette.Warning, fontWeight = FontWeight.Bold)
                    coin.alerts.take(3).forEach { alert ->
                        val conditionText = when (alert.condition) {
                            AlertCondition.ABOVE -> "⬆️ > ${alert.price}"
                            AlertCondition.BELOW -> "⬇️ < ${alert.price}"
                            AlertCondition.CHANGE_UP -> "📈 +${alert.price}%"
                            AlertCondition.CHANGE_DOWN -> "📉 ${alert.price}%"
                        }
                        Text(conditionText, fontSize = 8.sp, color = if (alert.isActive) PumpWatchPalette.Positive else PumpWatchPalette.Muted)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddCoinDialog(
    onDismiss: () -> Unit,
    onCoinSelected: (String, String, String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("افزودن ارز به واچ‌لیست", fontSize = 14.sp) },
        text = {
            Column {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("جستجوی نماد (مثلاً BTC)...") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
                
                // P1-1 گام ۱: دریافت لیست واقعی کوین‌ها به‌جای هاردکد
                var availableCoins by remember { mutableStateOf<List<CoinMarket>>(emptyList()) }
                LaunchedEffect(Unit) {
                    try {
                        availableCoins = ApiClient.getTop1000Coins()
                    } catch (e: Exception) {
                        // در صورت خطا، لیست خالی می‌ماند
                    }
                }

                val displayCoins = if (searchQuery.isEmpty()) {
                    availableCoins.take(20)
                } else {
                    availableCoins.filter { 
                        it.symbol.contains(searchQuery, ignoreCase = true) || 
                        it.name.contains(searchQuery, ignoreCase = true) 
                    }.take(20)
                }

                if (availableCoins.isEmpty()) {
                    Text("در حال بارگذاری...", fontSize = 12.sp, color = PumpWatchPalette.Muted, modifier = Modifier.padding(vertical = 8.dp))
                } else if (displayCoins.isEmpty()) {
                    Text("موردی یافت نشد", fontSize = 12.sp, color = PumpWatchPalette.Muted, modifier = Modifier.padding(vertical = 8.dp))
                } else {
                    displayCoins.forEach { coin ->
                        val id = coin.id ?: coin.symbol.lowercase()
                        val symbol = coin.symbol.uppercase()
                        val name = coin.name
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onCoinSelected(id, symbol, name) }.padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("$symbol - $name", fontSize = 12.sp)
                            Text("+", fontSize = 16.sp, color = PumpWatchPalette.Positive)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("بستن") } }
    )
}

@Composable
private fun ManageAlertDialog(
    coin: WatchlistCoin,
    allowMutation: Boolean,
    blockReason: String?,
    mutationMessage: String? = null,
    onDismiss: () -> Unit,
    onAlertAdded: (PriceAlert) -> Unit,
    onAlertRemoved: (String) -> Unit
) {
    var alertPrice by remember { mutableStateOf("") }
    var selectedCondition by remember { mutableStateOf(AlertCondition.ABOVE) }
    var alertErr by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("مدیریت هشدارها - ${coin.symbol}", fontSize = 14.sp) },
        text = {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                if (!allowMutation && blockReason != null) {
                    Surface(color = PumpWatchPalette.Negative.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)) {
                        Text(blockReason, fontSize = 9.sp, color = PumpWatchPalette.Negative, fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                }

                if (mutationMessage != null) {
                    Surface(color = PumpWatchPalette.Info.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)) {
                        Text(mutationMessage, fontSize = 9.sp, color = PumpWatchPalette.Info, fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                }

                if (coin.alerts.isNotEmpty()) {
                    Text("هشدارهای فعلی:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    coin.alerts.forEach { alert ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val conditionText = when (alert.condition) {
                                AlertCondition.ABOVE -> "بالاتر از"
                                AlertCondition.BELOW -> "پایین‌تر از"
                                AlertCondition.CHANGE_UP -> "افزایش"
                                AlertCondition.CHANGE_DOWN -> "کاهش"
                            }
                            val suffix = if (alert.condition == AlertCondition.ABOVE || alert.condition == AlertCondition.BELOW) "" else "%"
                            Text("$conditionText ${alert.price}$suffix", fontSize = 10.sp)
                            IconButton(onClick = { onAlertRemoved(alert.id) }) {
                                Icon(Icons.Default.Close, contentDescription = "حذف هشadaر", tint = PumpWatchPalette.Negative, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                }

                Text("افزودن هشدار جدید:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AlertCondition.values().forEach { condition ->
                        FilterChip(
                            selected = selectedCondition == condition,
                            onClick = { selectedCondition = condition },
                            label = {
                                Text(
                                    when (condition) {
                                        AlertCondition.ABOVE -> "⬆️ بالاتر از"
                                        AlertCondition.BELOW -> "⬇️ پایین‌تر از"
                                        AlertCondition.CHANGE_UP -> "📈 افزایش %"
                                        AlertCondition.CHANGE_DOWN -> "📉 کاهش %"
                                    },
                                    fontSize = 9.sp
                                )
                            }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                TextField(
                    value = alertPrice,
                    onValueChange = { alertPrice = it; alertErr = null },
                    placeholder = {
                        Text(
                            if (selectedCondition == AlertCondition.CHANGE_UP || selectedCondition == AlertCondition.CHANGE_DOWN) "درصد را وارد کنید" else "قیمت را وارد کنید"
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (alertErr != null) {
                    Text("❌ $alertErr", fontSize = 9.sp, color = PumpWatchPalette.Negative, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val err = if (selectedCondition == AlertCondition.CHANGE_UP || selectedCondition == AlertCondition.CHANGE_DOWN)
                        Validators.validatePercent(alertPrice)
                    else
                        Validators.validatePositivePrice(alertPrice)
                    if (err != null) { alertErr = err; return@Button }
                    alertErr = null
                    val price = alertPrice.trim().toDouble()
                    onAlertAdded(PriceAlert(id = System.currentTimeMillis().toString(), condition = selectedCondition, price = price, isActive = true))
                    alertPrice = ""
                },
                enabled = allowMutation && alertPrice.trim().isNotEmpty()
            ) { Text("افزودن هشدار") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("بستن") } }
    )
}
