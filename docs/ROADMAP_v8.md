# نقشه راه جامع PumpWatch3 — نسخه 8 (ادغام v2 + v7)

**تاریخ تدوین:** ۲۰۲۶-۱۲-۰۵  
**وضعیت:** ادغام نقشه‌های v2 و v7  
**کامیت مبنا:** bd935caffce18c1c449942bc65533abb5d178f3b  
**مخزن:** https://github.com/hasanaskaryan1983/PumpWatch3  
**محیط اجرا:** Termux روی اندروید ARM64  
**بیلد محلی:** غیرقابل اعتماد (AAPT2 x86_64 روی ARM64)  
**مرجع تایید:** فقط CI گیت‌هاب  
**خط مبنای تست:** ۸۵۹ تست

---

## بخش ۰: قرارداد اجرا (ضد انحراف)

1. **قاعده تک-پچ:** هر آیتم در یک کامیت مجزا
2. **قاعده ترتیب:** آیتم‌ها باید به ترتیب شماره انجام شوند (مگر وابستگی صریح)
3. **قاعده تایید:** هر کامیت باید CI سبز داشته باشد
4. **قاعده مستندسازی:** هر تغییر باید با کامیت مسیج واضح ثبت شود
5. **قاعده برگشت‌پذیری:** هر پچ باید قابل revert باشد
6. **قاعده توکن:** توکن گیت‌هاب همیشه در بلوک دستورات جداگانه باشد

---

## بخش ۱: تله‌های شناسایی‌شده (T-*)

| آیتم | وضعیت | توضیح |
|------|-------|-------|
| T-1 | ⚠️ حل‌نشده | SpotEngine کد مرده است و هیچ صدازننده‌ای ندارد |
| T-2 | ⚠️ حل‌نشده | R8 fullMode نباید روشن شود (کرش Gson) |
| T-3 | ⚠️ حل‌نشده | TTL کندل نباید بیش از ۳۰۰ ثانیه باشد (فریز داده) |
| T-4 | ⚠️ حل‌نشده | حذف بی‌قید فایل قدیمی در putString باعث نابودی داده می‌شود |
| T-5 | ✅ حل‌شده | P0-4 (QuickScanner) در کامیت bd935caf بسته شد |
| T-6 | ✅ حل‌شده | WalletForensicsMathTest در کامیت 607f8a33 اضافه شد |
| T-7 | ⚠️ حل‌نشده | CI گیت‌هاب مرجع است، نه بیلد محلی |

---

## بخش ۲: فاز P0 — جلوگیری از خروجی غلط (۲۲ آیتم)

### P0-01: مهاجرت FollowedWhalesStore
**فایل:** `app/src/main/java/com/pumpwatch/app/data/FollowedWhalesStore.kt`  
**مشکل:** حذف فایل قدیمی قبل از موفقیت putString باعث نابودی داده می‌شود  
**راه‌حل:**
- حذف فایل قدیمی فقط پس از `SecretResult.Saved`
- در غیر این صورت نگهداری فایل قدیمی و لاگ هشدار
- تست: شبیه‌سازی خرابی Keystore و تایید نگهداری داده

**معیار پذیرش:**
- [ ] کد تغییر داده شد
- [ ] تست اضافه شد
- [ ] CI سبز شد
- [ ] مستندسازی کامل شد

---

### P0-02: قرارداد Fail-Closed برای SecureStorage
**فایل:** `app/src/main/java/com/pumpwatch/app/store/SecureStorage.kt`  
**مشکل:** putString هنگام خرابی Keystore به plaintext fallback می‌کند  
**راه‌حل:**
- حذف کامل مسیر plaintext fallback
- استفاده از `commit()` به جای `apply()` برای عملیات حساس
- بررسی نتیجه در همه call siteها
- تست: prefs=null باید باعث شکست شود

**معیار پذیرش:**
- [ ] کد تغییر داده شد
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P0-03: ✅ بسته شد (کامیت 607f8a33)
ریاضی فارنزیک + فیلتر AMM/Router/Burn + bottomTag ≤0.15

---

### P0-04: ✅ بسته شد (کامیت bd935caf)
حذف پیش‌فرض marketType + پاس صریح در ۹ call site

---

### P0-05: aggregateAligned بر پایه سطل UTC
**فایل:** `app/src/main/java/com/pumpwatch/app/engine/Indicators.kt`  
**مشکل:** تابع aggregate هم‌تراز UTC نیست (اثر ۳۰ امتیاز)  
**راه‌حل:**
- گروه‌بندی کندل‌ها بر پایه سطل UTC
- تنظیم زمان بسته‌شدن کندل
- حذف سطل‌های ناقص
- تست: افزودن کندل به ابتدا نباید مرزها را تغییر دهد

**معیار پذیرش:**
- [ ] کد تغییر داده شد
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P0-06: توقف تفاضل حجم کوین‌گکو
**فایل:** `app/src/main/java/com/pumpwatch/app/engine/BatchScanner.kt`  
**مشکل:** استفاده از تفاضل total_volumes برای محاسبه حجم ساعتی  
**راه‌حل:**
- توقف استفاده از تفاضل
- تنظیم `hasVolume=false` برای داده‌های ناقص
- حذف ۳۵ امتیاز حجم در آن مسیر
- تست: حجم نزولی نباید حجم جعلی تولید کند

**معیار پذیرش:**
- [ ] کد تغییر داده شد
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P0-07: CandleSource در SignalResult
**فایل:** `app/src/main/java/com/pumpwatch/app/data/SignalResult.kt`  
**مشکل:** عدم تمایز بین کندل‌های NATIVE و SYNTHETIC  
**راه‌حل:**
- اضافه کردن `CandleSource` enum
- ممنوعیت stop/target برای کندل‌های مصنوعی
- برچسب "داده ناقص" در UI
- وین‌ریت دوستونی (native vs synthetic)

**معیار پذیرش:**
- [ ] کد تغییر داده شد
- [ ] تست اضافه شد
- [ ] UI به‌روز شد
- [ ] CI سبز شد

---

### P0-08: پارس Typed برای GoPlus سولانا
**فایل:** `app/src/main/java/com/pumpwatch/app/data/GoPlusClient.kt`  
**مشکل:** پارس اشتباه mintable/freezable/closable/balance_mutable_authority  
**راه‌حل:**
- پارس typed برای همه فیلدها
- وضعیت UNKNOWN برای مقادیر نامعتبر
- تست با fixture واقعی

**معیار پذیرش:**
- [ ] کد تغییر داده شد
- [ ] fixture واقعی اضافه شد
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P0-09: مقایسه عددی قفل LP
**فایل:** `app/src/main/java/com/pumpwatch/app/data/GoPlusClient.kt`  
**مشکل:** مقایسه رشته‌ای قفل LP (1.0 vs 1)  
**راه‌حل:**
- تبدیل به Double قبل از مقایسه
- جاروب کل مخزن برای مقایسه‌های رشته‌ای GoPlus
- تست با مقادیر "1", "1.0", 1, null

**معیار پذیرش:**
- [ ] کد تغییر داده شد
- [ ] جاروب کامل انجام شد
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P0-10: RPC سولانا با getTransaction
**فایل:** `app/src/main/java/com/pumpwatch/app/data/SolanaRpcClient.kt`  
**مشکل:** استفاده از getParsedTransaction که منسوخ شده  
**راه‌حل:**
- تغییر به `getTransaction`
- تنظیم `encoding: jsonParsed`
- تنظیم `maxSupportedTransactionVersion: 0`
- استفاده از `uiAmountString`
- تست با تراکنش‌های versioned و legacy

**معیار پذیرش:**
- [ ] کد تغییر داده شد
- [ ] تست versioned اضافه شد
- [ ] تست legacy اضافه شد
- [ ] CI سبز شد

---

### P0-11: کلید Helius با Interceptor
**فایل:** `app/src/main/java/com/pumpwatch/app/data/HeliusClient.kt`  
**مشکل:** عدم ارسال کلید Helius در درخواست‌ها  
**راه‌حل:**
- استفاده از OkHttp Interceptor
- اضافه کردن کلید به همه درخواست‌ها
- redaction در لاگ‌ها
- دکمه تست اتصال
- MockWebServer برای تایید ارسال کلید

**معیار پذیرش:**
- [ ] Interceptor پیاده‌سازی شد
- [ ] redaction اضافه شد
- [ ] دکمه تست اضافه شد
- [ ] تست MockWebServer اضافه شد
- [ ] CI سبز شد

---

### P0-12: حذف dRPC مرده
**فایل:** `app/src/main/java/com/pumpwatch/app/data/SolanaRpcClient.kt`  
**مشکل:** استفاده از endpoint مرده dRPC  
**راه‌حل:**
- حذف کامل dRPC
- اضافه کردن health-check برای providerها
- ثبت نام provider پاسخ‌دهنده
- تست health-check

**معیار پذیرش:**
- [ ] dRPC حذف شد
- [ ] health-check پیاده‌سازی شد
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P0-13: پارس دقیق decimal برای Gate
**فایل:** `app/src/main/java/com/pumpwatch/app/data/WhaleApi.kt`  
**مشکل:** create_time_ms به صورت Long تعریف شده اما String است  
**راه‌حل:**
- تغییر نوع به String
- پارس دقیق decimal بدون عبور از Double
- fixture واقعی Gate
- تست با داده‌های واقعی

**معیار پذیرش:**
- [ ] نوع تغییر داده شد
- [ ] پارس دقیق پیاده‌سازی شد
- [ ] fixture اضافه شد
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P0-14: تفکیک SUCCESS/NO_DATA/ERROR
**فایل:** همه فایل‌های API  
**مشکل:** عدم تفکیک بین خطا و نبود داده  
**راه‌حل:**
- تعریف enum برای وضعیت‌ها (SUCCESS, NO_DATA, STALE, PARTIAL, RATE_LIMITED, ERROR)
- خطای -32601/-32602 نباید لیست خالی بسازد
- تست با پاسخ‌های مختلف

**معیار پذیرش:**
- [ ] enum تعریف شد
- [ ] همه APIها به‌روز شدند
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P0-15: IndicatorResult با وضعیت
**فایل:** `app/src/main/java/com/pumpwatch/app/engine/Indicators.kt`  
**مشکل:** مقادیر خنثی برای داده‌های نامعتبر  
**راه‌حل:**
- تعریف `IndicatorResult(value, isValid, barsUsed)`
- `INSUFFICIENT_DATA` برای ورودی نامعتبر
- تست: ۳۰ کندل برای EMA200 باید نامعتبر باشد

**معیار پذیرش:**
- [ ] IndicatorResult تعریف شد
- [ ] همه اندیکاتورها به‌روز شدند
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P0-16: حذف !! و پر کردن catch خالی
**فایل:** همه فایل‌های UI و Data  
**مشکل:** ~۳۰ عملگر !! و ~۲۷ catch خالی  
**راه‌حل:**
- جایگزینی !! با ?. و ?: 
- پر کردن catch خالی با Metrics/لاگ
- تست: JSON ناقص نباید باعث کرش شود

**معیار پذیرش:**
- [ ] همه !! حذف شدند
- [ ] همه catch خالی پر شدند
- [ ] تست کرش اضافه شد
- [ ] CI سبز شد

---

### P0-17: اصلاح امتیاز isAtTop
**فایل:** `app/src/main/java/com/pumpwatch/app/engine/PumpDetector.kt`  
**مشکل:** امتیاز +30 برای isAtTop (فاصله از سقف)  
**راه‌حل:**
- تغییر امتیاز به منفی/خنثی
- فاصله از سقف فقط برای R:R استفاده شود
- تست با توکن در سقف

**معیار پذیرش:**
- [ ] امتیاز تغییر داده شد
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P0-18: ارزیابی stop/target با high/low
**فایل:** `app/src/main/java/com/pumpwatch/app/engine/SignalLogger.kt`  
**مشکل:** ارزیابی با close به جای high/low  
**راه‌حل:**
- ارزیابی با high/low کندل
- اعتبارسنجی تطابق pool
- تست با wick داخل کندل

**معیار پذیرش:**
- [ ] ارزیابی تغییر داده شد
- [ ] اعتبارسنجی اضافه شد
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P0-19: حذف address="N/A" در WhaleRadarScreen
**فایل:** `app/src/main/java/com/pumpwatch/app/ui/WhaleRadarScreen.kt`  
**مشکل:** نمایش address="N/A" و آستانه اشتباه  
**راه‌حل:**
- حذف address="N/A"
- اضافه کردن AddressValidator
- استفاده از کلید address
- حذف coerceAtLeast(10_000) برای آستانه

**معیار پذیرش:**
- [ ] کد تغییر داده شد
- [ ] AddressValidator اضافه شد
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P0-20: تزریق Context و رفع تست‌های ignored
**فایل:** `app/src/main/java/com/pumpwatch/app/data/CoinApi.kt`  
**مشکل:** استفاده از بازتاب ActivityThread و ۷ تست ignored  
**راه‌حل:**
- حذف بازتاب ActivityThread
- تزریق Context از طریق constructor
- رفع ۷ تست ignored
- تست کش ApiClient >30%

**معیار پذیرش:**
- [ ] بازتاب حذف شد
- [ ] تزریق Context پیاده‌سازی شد
- [ ] همه تست‌ها اجرا شدند
- [ ] پوشش >30% شد
- [ ] CI سبز شد

---

### P0-21: بهداشت شاهد و مخزن
**فایل:** متعدد  
**مشکل:** لاگ‌های بیات، فایل‌های صفر بایتی، proguard با فاصله  
**راه‌حل:**
- حذف لاگ‌های بیات
- حذف فایل‌های صفر بایتی
- اصلاح نام proguard
- استفاده از artifact به جای کامیت لاگ

**معیار پذیرش:**
- [ ] همه فایل‌های مشکل‌دار حذف شدند
- [ ] مخزن تمیز شد
- [ ] CI سبز شد

---

### P0-22: بازنویسی تست‌های تهی
**فایل:** تست‌های متعدد  
**مشکل:** تست‌های LruCacheEvictionTest، CacheTtlLogicTest، PumpDetector  
**راه‌حل:**
- بازنویسی تست‌های تهی
- اضافه کردن mutation sanity
- اطمینان از پوشش واقعی

**معیار پذیرش:**
- [ ] همه تست‌های تهی بازنویسی شدند
- [ ] mutation sanity اضافه شد
- [ ] CI سبز شد

---

## بخش ۳: فاز P1 — صحت مالی و آماری (۱۲ آیتم)

### P1-01: مدل هزینه پویا
**فایل:** `app/src/main/java/com/pumpwatch/app/engine/PositionSizer.kt`  
**مشکل:** هزینه ثابت 0.3% برای همه بازارها  
**راه‌حل:**
- مدل هزینه پویا بر اساس venue, marketType, maker/taker, notional, depth, spread, liquidity, gas, tokenTax, funding
- حداقل impact≈notional/liquidity برای DEX

**معیار پذیرش:**
- [ ] مدل هزینه پیاده‌سازی شد
- [ ] تست با سناریوهای مختلف اضافه شد
- [ ] CI سبز شد

---

### P1-02: لیکوییدیشن با Maintenance Margin
**فایل:** `app/src/main/java/com/pumpwatch/app/engine/BacktestEngine.kt`  
**مشکل:** مدل لیکوییدیشن ساده  
**راه‌حل:**
- maintenance margin tier برای Binance/Bybit
- استفاده از mark price
- محاسبه هزینه بستن اجباری
- سقف پیش‌فرض اهرم 10 با هشدار

**معیار پذیرش:**
- [ ] maintenance margin پیاده‌سازی شد
- [ ] mark price اضافه شد
- [ ] تست با اهرم‌های مختلف اضافه شد
- [ ] CI سبز شد

---

### P1-03: فاندینگ تاریخی واقعی
**فایل:** `app/src/main/java/com/pumpwatch/app/engine/BacktestEngine.kt`  
**مشکل:** فاندینگ ثابت  
**راه‌حل:**
- استفاده از `/fapi/v1/fundingRate`
- سناریوی بدبینانه در نبود داده

**معیار پذیرش:**
- [ ] فاندینگ تاریخی پیاده‌سازی شد
- [ ] سناریوی بدبینانه اضافه شد
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P1-04: Kelly با Wilson/bootstrap
**فایل:** `app/src/main/java/com/pumpwatch/app/engine/PositionSizer.kt`  
**مشکل:** MIN_TRADES=20 بسیار کم است  
**راه‌حل:**
- افزایش MIN_TRADES به 100
- کران پایین اطمینان Wilson/bootstrap
- shrinkage
- کاهش سایز پس از drawdown
- نمایش n و CI

**معیار پذیرش:**
- [ ] MIN_TRADES تغییر داده شد
- [ ] Wilson/bootstrap پیاده‌سازی شد
- [ ] shrinkage اضافه شد
- [ ] نمایش n و CI در UI
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P1-05: یکسان‌سازی EMAها
**فایل:** ۴ فایل مختلف  
**مشکل:** ۴ نسخه مختلف EMA  
**راه‌حل:**
- یکسان‌سازی همه EMAها
- seed با SMA
- warmup>=3×period

**معیار پذیرش:**
- [ ] همه EMAها یکسان شدند
- [ ] seed و warmup اضافه شد
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P1-06: کالیبراسیون آستانه با Walk-Forward
**فایل:** `app/src/main/java/com/pumpwatch/app/engine/QuickScanner.kt`  
**مشکل:** آستانه‌های ثابت  
**راه‌حل:**
- کالیبراسیون با walk-forward
- سهمیه سخت سیگنال
- نمایش تعداد نماد اسکن‌شده
- محاسبه precision/recall/FDR

**معیار پذیرش:**
- [ ] walk-forward پیاده‌سازی شد
- [ ] سهمیه سیگنال اضافه شد
- [ ] نمایش تعداد نماد در UI
- [ ] محاسبه متریک‌ها
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P1-07: Train/Validation/Holdout
**فایل:** `app/src/main/java/com/pumpwatch/app/engine/BacktestEngine.kt`  
**مشکل:** عدم تفکیک داده‌ها  
**راه‌حل:**
- تفکیک train/validation/holdout زمانی
- walk-forward
- universe نقطه‌درزمان
- لحاظ delisted
- گزارش دوعددی وین‌ریت

**معیار پذیرش:**
- [ ] تفکیک داده‌ها پیاده‌سازی شد
- [ ] walk-forward اضافه شد
- [ ] گزارش دوعددی در UI
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P1-08: WhaleFlow با اجتماع چندصرافی
**فایل:** `app/src/main/java/com/pumpwatch/app/engine/WhaleFlowEngine.kt`  
**مشکل:** فقط از یک صرافی استفاده می‌شود  
**راه‌حل:**
- اجتماع چندصرافی
- dedup با (source,time,price,qty)
- پنجره یکنواخت
- صفحه‌بندی OKX تا 1000
- آستانه صدکی per-symbol
- خوشه‌بندی TWAP/iceberg

**معیار پذیرش:**
- [ ] اجتماع چندصرافی پیاده‌سازی شد
- [ ] dedup اضافه شد
- [ ] صفحه‌بندی OKX پیاده‌سازی شد
- [ ] خوشه‌بندی اضافه شد
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P1-09: هشدار نهنگ با مبلغ USD
**فایل:** `app/src/main/java/com/pumpwatch/app/engine/WhaleFlowEngine.kt`  
**مشکل:** عدم نمایش مبلغ USD  
**راه‌حل:**
- محاسبه مبلغ USD
- رمزگشایی چندپا net per mint
- تکمیل DEX_PROGRAMS (pump.fun, Meteora, Moonshot, Orca, Phoenix, OpenBook)
- تحمل کارمزد

**معیار پذیرش:**
- [ ] محاسبه USD پیاده‌سازی شد
- [ ] رمزگشایی چندپا اضافه شد
- [ ] DEX_PROGRAMS کامل شد
- [ ] تحمل کارمزد اضافه شد
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P1-10: Ledger per-trader
**فایل:** `app/src/main/java/com/pumpwatch/app/data/TraderStore.kt`  
**مشکل:** عدم محاسبه وین‌ریت واقعی  
**راه‌حل:**
- ledger per-trader
- محاسبه وین‌ریت واقعی
- open-position برای EVM
- رتبه‌بندی آماری (expectancy, PF, maxDD, Sortino, Wilson, n, قدمت, پوشش)

**معیار پذیرش:**
- [ ] ledger پیاده‌سازی شد
- [ ] وین‌ریت واقعی محاسبه شد
- [ ] open-position EVM اضافه شد
- [ ] رتبه‌بندی آماری در UI
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P1-11: سرویس Pricing واحد
**فایل:** `app/src/main/java/com/pumpwatch/app/data/PricingService.kt` (جدید)  
**مشکل:** منابع قیمت مختلف  
**راه‌حل:**
- سرویس Pricing واحد
- pairKey=chain+mint
- انتخاب پای قیمت بر اساس kind

**معیار پذیرش:**
- [ ] PricingService پیاده‌سازی شد
- [ ] pairKey اضافه شد
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

### P1-12: حلقه اعتبارسنجی
**فایل:** `app/src/main/java/com/pumpwatch/app/engine/SignalLogger.kt`  
**مشکل:** عدم اعتبارسنجی سیگنال‌ها  
**راه‌حل:**
- ثبت همه سیگنال‌ها
- ارزیابی در 1/4/24/72/168 ساعت
- محاسبه MFE/MAE/netPnL/expectancy/Brier/calibration

**معیار پذیرش:**
- [ ] ثبت سیگنال‌ها پیاده‌سازی شد
- [ ] ارزیابی چندزمانه اضافه شد
- [ ] محاسبه متریک‌ها پیاده‌سازی شد
- [ ] داشبورد اعتبارسنجی در UI
- [ ] تست اضافه شد
- [ ] CI سبز شد

---

## بخش ۴: فاز P2 — سخت‌سازی امنیتی (۳۷ آیتم)

[بخش P2 شامل ۳۷ آیتم است که در سند کامل v7 تعریف شده‌اند. برای مختصر بودن، اینجا فقط سرفصل‌ها آورده شده‌اند. جزئیات کامل در v7 موجود است.]

- P2-01: حذف Log.d/v در release
- P2-02: R8 full mode با keep rules دقیق
- P2-03: حذف فایل proguard با فاصله
- P2-04: pinning انتخابی
- P2-05: زمان یکنواخت elapsedRealtime
- P2-06: NotificationGuard با LRU
- P2-07: شناسه اعلان با hash
- P2-08: حذف Thread.sleep
- P2-09: حذف اسکن دوگانه
- P2-10: pre-filter امتیاز
- P2-11: TTL کش وابسته به تایم‌فریم
- P2-12: cursor آخرین signature
- P2-13: ارزیابی گروهی سیگنال‌ها
- P2-14: اعتبارسنجی سریع pool
- P2-15: snapshot universe با gzip
- P2-16: CI با branch protection
- P2-17: ارتقای targetSdk/compileSdk
- P2-18: مهاجرت EncryptedSharedPreferences
- P2-19: بنر مجوز اعلان
- P2-20: صفحه Diagnostics
- P2-21: شمارش age_UNKNOWN
- P2-22: یکنواخت‌سازی پای قیمت
- P2-23: ViewModel/Repository
- P2-24: ProviderGateway
- P2-25: ارکستراتور واحد
- P2-26: ScanTopWhalesJob
- P2-27: حذف کد مرده
- P2-28: اتصال FuturesChartScreen
- P2-29: LRU سقف‌دار
- P2-30: کتابخانه اندیکاتور واحد
- P2-31: بک‌تست با SignalModel
- P2-32: safeOpen(url)
- P2-33: User-Agent شفاف
- P2-34: Helius client واحد
- P2-35: DexScreener کف max
- P2-36: rate-limit وزنی پویا
- P2-37: رفع بیلد محلی (اختیاری)

---

## بخش ۵: فاز P3 — قابلیت محصولی (۱۳ آیتم)

[بخش P3 شامل ۱۳ آیتم است که در سند کامل v7 تعریف شده‌اند. برای مختصر بودن، اینجا فقط سرفصل‌ها آورده شده‌اند. جزئیات کامل در v7 موجود است.]

- P3-01: WhaleBatchScanner
- P3-02: سیگنال ترکیبی نهنگ+کف‌خر
- P3-03: Pre-Pump Watchlist
- P3-04: صفحه After-Pump Forensics
- P3-05: کارت "چرا این سیگنال"
- P3-06: ضد FOMO
- P3-07: دیتاست برچسب آدرس
- P3-08: تشخیص تخلیه کامل کیف
- P3-09: داشبورد وین‌ریت زنده
- P3-10: شفافیت متدولوژی
- P3-11: شبیه‌سازی honeypot
- P3-12: ماتریس پوشش شبکه
- P3-13: Realized PnL

---

## بخش ۶: فاز P4 — معماری سروری (تصمیم استراتژیک)

[بخش P4 شامل ۱۰ آیتم است که در سند کامل v7 تعریف شده‌اند. این فاز نیاز به تصمیم استراتژیک دارد و هزینه ماهانه ده‌ها تا چند صد دلار دارد.]

- P4-00: ADR تصمیم استراتژیک
- P4-01: market-ingest
- P4-02: dex-ingest
- P4-03: chain-ingest
- P4-04: risk-ingest
- P4-05: ذخیره‌سازی TimescaleDB/ClickHouse
- P4-06: انتقال به KMP
- P4-07: ValidationService
- P4-08: تحویل REST + WebSocket + FCM
- P4-09: Auth + observability

---

## بخش ۷: دروازه‌های Go-Live

قبل از انتشار عمومی، همه این معیارها باید برآورده شوند:

1. ✅ همه P0 بسته شده
2. ✅ Contract test برای ۸ provider سبز
3. ✅ هیچ سیگنالی روی کندل مصنوعی یا اندیکاتور نامعتبر منتشر نشود
4. ✅ بک‌تست دو عدد وین‌ریت in-sample/out-of-sample با فاصله گزارش‌شده
5. ✅ مدل هزینه پویا + لیکویید پلکانی + فاندینگ تاریخی
6. ✅ حداقل ۹۰ روز سیگنال زنده ثبت‌شده با نتیجه واقعی
7. ✅ صفر شکست خاموش؛ هر خطا وضعیت صریح دارد
8. ✅ برای ادعای "قبل پامپ" و "۱۰۰۰ ارز"، P4 اجرا شده باشد

---

## بخش ۸: جدول پیشرفت

| آیتم | وضعیت | کامیت | CI | تست قفل‌کننده |
|------|-------|-------|-----|----------------|
| P0-03 | ✅ بسته | 607f8a33 | سبز | WalletForensicsMathTest |
| P0-04 | ✅ بسته | bd935caf | سبز | QuickScannerMarketTypeTest |
| P0-01 | ⏳ در صف | - | - | - |
| P0-02 | ⏳ در صف | - | - | - |
| P0-05 | ⏳ در صف | - | - | - |
| ... | ⏳ در صف | - | - | - |

---

## بخش ۹: ماتریس Traceability

### FA → P0/P1/P2/P3/P4
- C-1 → P0-01
- S-1, S-8 → P0-02
- S-4, S-5 → P0-16
- L-3 → P0-17
- L-4, L-5 → P0-18, P1-11
- L-1, L-2 → P1-08
- L-6, L-7 → P1-09
- C-3 → P1-10
- [بقیه موارد در سند کامل]

### R2 → P0/P1/P2
- C-1 → P0-05
- C-2 → P0-02
- C-3 → P0-06
- [بقیه موارد در سند کامل]

### GPT → P0/P1/P2/P3/P4
- C-1..C-5 → P0-08..P0-12
- C-6 → P0-13
- L-1 → P0-07
- [بقیه موارد در سند کامل]

### GLM → P0/P1/P2/P3
- C-1..C-4 → P0-08..P0-11
- C-5 → P0-07
- [بقیه موارد در سند کامل]

---

## بخش ۱۰: زمینه اجرا

- **مسیر پروژه:** ~/PumpWatch3
- **مخزن:** https://github.com/hasanaskaryan1983/PumpWatch3
- **شاخه:** main
- **پکیج:** com.pumpwatch.app
- **محیط:** Termux روی اندروید ARM64 (aarch64)
- **پوش:** git push origin main (credential از قبل کار می‌کند)
- **گریدل:** gradlew واقعی 8.10 + wrapper jar سالم (43583 بایت)
- **local.properties:** sdk.dir=~/fake_sdk با licenses پذیرفته‌شده
- **بیلد محلی:** غیرقابل اعتماد (AAPT2 x86_64 روی ARM64)
- **مرجع تایید:** فقط CI گیت‌هاب
- **CI:** assembleDebug + testDebugUnitTest + jacocoTestCoverageVerification
- **خط مبنای تست:** 859 تست / 0 شکست (run زنده)
- **مسیر کد:** app/src/main/java/com/pumpwatch/app/{engine,data,ui,worker,store,wallet}
- **مسیر تست:** app/src/test/java/com/pumpwatch/app/...
- **اسناد همراه:** 
  - docs/ROADMAP_v2.md (Traceability کامل)
  - docs/ROADMAP_v7.md (نسخه اصلی با جزئیات P2/P3/P4)
  - docs/AUDIT_VERIFICATION.md

---

**پایان سند v8**  
**قدم بعدی:** اعتبارسنجی V-01 تا V-06 قبل از شروع P0-01
