# PUMPWATCH3 — نقشه راه ادغام‌شده (v8 · نهایی)
مخزن: hasanaskaryan1983/PumpWatch3 (برند PumpDump)
کامیت مبنا: bd935caffce18c1c449942bc65533abb5d178f3b
تاریخ: ۵ دسامبر ۲۰۲۶
منابع: v2 (پنج گزارش AI: FA/Kimi/Claude/GPT/GLM) + v7 (بازبینی عمیق با شاهد واقعی)
ماهیت: سند اجرایی مهندسی؛ توصیه سرمایه‌گذاری نیست.
این سند جایگزین v2 و v7 است. تنها منبع دستور: این سند + کد واقعی.

════════════════════════════════════════════════════════════
بخش ۰ — قرارداد اجرا (ضدانحراف)
════════════════════════════════════════════════════════════
- ترتیب صف الزامی: آیتم‌ها دقیقاً به ترتیب شماره؛ پریدن ممنوع.
- پروتکل هر آیتم: بازرسی کد / پچ کوچک / تأیید / نوشتن تست / کامیت / پوش / CI سبز / ثبت شاهد.
- بستن بدون شاهد ممنوع: فقط با لاگ CI سبز + نام تست قفل‌کننده.
- مرجع تأیید: CI گیت‌هاب (بیلد محلی Termux به‌دلیل باگ AAPT2 قابل اتکا نیست).
- توکن گیت‌هاب: همیشه در بلوک دستورات کاملاً جداگانه.
- اول تأیید بعد پچ: هیچ ادعایی بدون خواندن کد واقعی پذیرفته نمی‌شود.
- گزارش‌های ممیزی «یافته»اند نه «دستور».
- بعد از بستن هر آیتم: بخش ۳ و ۱۱ به‌روز + شاهد ثبت.

════════════════════════════════════════════════════════════
بخش ۱ — ممنوعه‌های قطعی (از v7)
════════════════════════════════════════════════════════════
⛔ روشن‌کردن R8 fullMode → کرش ParameterizedType برمی‌گردد.
⛔ اجرای SpotEngine به‌عنوان P0 → کد مرده است → P2.
⛔ «سبز کردن CI» به‌عنوان کار جدید → CI سبز است (۸۵۹ تست / ۰ شکست).
⛔ افزایش TTL کندل به ۱۵۰۰ ثانیه → فریز داده برمی‌گردد.
⛔ حذف فایل قدیمی بی‌قید پس از putString → باگ نابودی داده.
⛔ بازطراحی کامل معماری از صفر → فقط گلوگاه‌ها رفع شوند.
⛔ WebSocket ماندگار ۱۰۰۰ توکن در پس‌زمینه → اندروید ۱۳+ می‌کُشد.
⛔ ML روی دستگاه → GPU/منابع نیست.
⛔ قابلیت جدید قبل از بستن P0.
⛔ مقایسه currentTimeMillis با elapsedRealtime.
⛔ وین‌ریت بدون n و CI.
⛔ تغییر stop/target پس از ورود.
⛔ ادعای «پیش‌بینی» برای موتور ارزیابی.
⛔ ذخیره tick-level روی موبایل → فقط کندل فشرده.
⛔ تست «منطق خالص» که کد تولیدی را لمس نمی‌کند.
⛔ بوت‌استرپ iid تک‌کندل به‌عنوان شاهد مستقل.

════════════════════════════════════════════════════════════
بخش ۲ — تله‌ها و اعتبارسنجی (قبل از هر پچ)
════════════════════════════════════════════════════════════
T-1 ❌ رد: «CI قرمز» → CI زنده سبز (run 44924191962: ۸۴۵ تست / ۰ شکست).
T-2 ❌ رد: «SpotEngine را بهبود بده» → grep صدازننده تولیدی خالی.
T-3 ❌ رد: «R8 fullMode روشن» → خطرناک؛ ممنوعه.
V-01 🔍 SecureStorage fail-closed شکسته؟ (R2/Claude) در برابر SecretResult sealed (v7) → grep.
V-02 🔍 مسیر store/ یا data/؟ → find.
V-03 🔍 پنج PR مرج‌نشده؟ تست RpcMethod در CI دیده شد → grep.
V-04 🔍 aggregate هم‌تراز UTC نیست؟ (فقط R2؛ اثر ۳۰ امتیاز) → grep.
V-05 🔍 total_volumes تفاضل گرفته می‌شود؟ (فقط R2) → grep.
V-06 🔍 create_time_ms نوع Long؟ (GPT/PR1) → grep.
V-07 ✅ رفع ابهام: هزینه ۰.۳٪ = ۰.۱+۰.۰۵ هر طرف round-trip.
V-08 🔍 فایل proguard با فاصله نامرئی → cat -A.
V-09 ✅ تعدیل: pinning بدون threat model شدت متوسط است.
قاعده: تا حل‌شدن V-01..V-06 هیچ پچ P0 شروع نمی‌شود.
خروجی: docs/AUDIT_VERIFICATION.md با خروجی واقعی grep.

════════════════════════════════════════════════════════════
بخش ۳ — STATUS: دقیقاً کجا هستیم
════════════════════════════════════════════════════════════
[x] P0-3 ریاضی فارنزیک + فیلتر AMM/Router/Burn + bottomTag ≤0.15
    شاهد: کامیت 607f8a33 + CI سبز + WalletForensicsMathTest
[x] P0-4 حذف پیش‌فرض marketType + پاس صریح در ۹ call site
    شاهد: کامیت bd935caf + CI سبز + QuickScannerMarketTypeTest
[x] v7: P0-1 پایه زمان CacheFreshness (CI 44924191962) + P0-1b گیت memCache
[x] v7: P0-2 متد RPC getTransaction (CI 45254403241)
[x] v7: I10 DataEnvelopeFactory (CI 45237077507) + نمایش صادقانه بی‌نهنگ (a193e5d)
[ ] پذیرش رفتاری ۵ قدم P0-1 روی دستگاه → گزارش نشده
[ ] V-01..V-06 در انتظار اعتبارسنجی
صف بعدی: P0-01 به ترتیب بخش ۴.

════════════════════════════════════════════════════════════
بخش ۴ — فاز P0: جلوگیری از خروجی غلط / داده‌گمشکن / حفاظت خاموش
════════════════════════════════════════════════════════════
P0-01 مهاجرت FollowedWhalesStore: حذف فایل قدیمی فقط پس از SecretResult.Saved [مشروط به V-01/V-02] تست: Keystore خراب => فایل می‌ماند.
P0-02 قرارداد fail-closed: حذف plaintext fallback + commit() به‌جای apply() + بررسی نتیجه در همه call siteها [مشروط به V-01] تست: prefs=null => شکست.
P0-05 aggregateAligned بر پایه سطل UTC + زمان بسته‌شدن + حذف سطل ناقص [مشروط به V-04] تست: افزودن کندل به ابتدا => مرزها ثابت.
P0-06 توقف تفاضل حجم کوین‌گکو + hasVolume=false + حذف ۳۵ امتیاز حجم [مشروط به V-05] تست: حجم نزولی => حجم جعلی نه.
P0-07 candleSource = NATIVE_OHLC | SYNTHETIC + ممنوعیت stop/target روی مصنوعی + برچسب «داده ناقص» + وین‌ریت دوستونی.
P0-08 GoPlus سولانا: پارس typed برای mintable/freezable/closable/balance_mutable_authority + UNKNOWN [مشروط به V-03] تست: fixture واقعی.
P0-09 قفل LP: مقایسه عددی + جاروب کل مخزن برای مقایسه رشته‌ای GoPlus. تست: "1"/"1.0"/1/null.
P0-10 RPC سولانا: getTransaction + jsonParsed + maxSupportedTransactionVersion:0 + uiAmountString [مشروط به V-03] تست: versioned و legacy.
P0-11 کلید Helius با Interceptor + redaction + دکمه تست اتصال getHealth. تست: MockWebServer وجود api-key. KPI: صفر ۴۰۱.
P0-12 حذف dRPC مرده + health-check provider + ثبت نام provider پاسخ‌دهنده.
P0-13 Gate create_time_ms رشته => پارس دقیق decimal بدون عبور از Double [مشروط به V-06] تست: fixture واقعی Gate.
P0-14 تفکیک SUCCESS/NO_DATA/STALE/PARTIAL/RATE_LIMITED/ERROR؛ خطای -32601/-32602 هرگز لیست خالی نسازد.
P0-15 پیش‌فرض خنثی => IndicatorResult(value,isValid,barsUsed)؛ ورودی نامعتبر => INSUFFICIENT_DATA. تست: ۳۰ کندل => EMA200 نامعتبر.
P0-16 حذف ~۳۰ عملگر !! + پر کردن ~۲۷ catch خالی با Metrics/لاگ. تست: JSON ناقص => کرش نکند.
P0-17 analyzePumpPotential: امتیاز isAtTop از +۳۰ به منفی/خنثی؛ فاصله از سقف فقط برای R:R.
P0-18 ارزیابی stop/target با high/low کندل نه close + اعتبارسنجی تطابق pool در SignalLogger.
P0-19 (v7) حذف address="N/A" در WhaleRadarScreen + AddressValidator + کلید address + حذف coerceAtLeast(10_000) آستانه.
P0-20 (v7) تزریق Context (حذف بازتاب ActivityThread) + رفع ۷ تست ignored + تست کش ApiClient >۳۰٪.
P0-21 (v7) بهداشت شاهد و مخزن: حذف لاگ بیات/فایل صفربایتی/proguard با فاصله + artifact به‌جای کامیت لاگ.
P0-22 (v7) بازنویسی تست‌های تهی (LruCacheEvictionTest، CacheTtlLogicTest، PumpDetector) + mutation sanity.

════════════════════════════════════════════════════════════
بخش ۵ — فاز P1: صحت مالی و آماری
════════════════════════════════════════════════════════════
P1-01 مدل هزینه پویا costPct(venue,marketType,maker/taker,notional,depth,spread,liquidity,gas,tokenTax,funding)؛ حداقل impact≈notional/liquidity برای DEX.
P1-02 لیکوییدیشن: maintenance margin tier (Binance/Bybit) + mark price + هزینه بستن اجباری؛ سقف پیش‌فرض اهرم ۱۰ با هشدار.
P1-03 فاندینگ تاریخی واقعی /fapi/v1/fundingRate؛ در نبود داده سناریوی بدبینانه.
P1-04 Kelly: MIN_TRADES=100 + کران پایین اطمینان Wilson/bootstrap + shrinkage + کاهش سایز پس از drawdown + نمایش n و CI.
P1-05 یکسان‌سازی همه EMAها (۴ نسخه): seed با SMA + warmup>=3×period.
P1-06 کالیبراسیون آستانه با walk-forward + سهمیه سخت سیگنال + نمایش تعداد نماد اسکن‌شده + precision/recall/FDR.
P1-07 train/validation/holdout زمانی + walk-forward + universe نقطه‌درزمان + لحاظ delisted + گزارش دوعددی وین‌ریت.
P1-08 WhaleFlow: اجتماع چندصرافی + dedup(source,time,price,qty) + پنجره یکنواخت + صفحه‌بندی OKX تا ۱۰۰۰ + آستانه صدکی per-symbol + خوشه‌بندی TWAP/iceberg.
P1-09 هشدار نهنگ با مبلغ USD + رمزگشایی چندپا net per mint + تکمیل DEX_PROGRAMS (pump.fun/Meteora/Moonshot/Orca/Phoenix/OpenBook) + تحمل کارمزد.
P1-10 ledger per-trader => وین‌ریت واقعی + open-position برای EVM + رتبه‌بندی آماری (expectancy/PF/maxDD/Sortino/Wilson/n/قدمت/پوشش).
P1-11 سرویس Pricing واحد + pairKey=chain+mint + انتخاب پای قیمت بر اساس kind.
P1-12 حلقه اعتبارسنجی: ثبت همه سیگنال‌ها + ارزیابی ۱/۴/۲۴/۷۲/۱۶۸ ساعت با MFE/MAE/netPnL/expectancy/Brier/calibration.
P1-13 (v7) پلان تغییرناپذیر TradePlan قبل از ورود + persist + هیچ mutate پس از entry.
P1-14 (v7) موتور ExitEvaluation سبک Time Machine: first-touch روی کندل بسته + بوت‌استرپ بلوکی + Wilson CI + verdict چهارگانه + fail-closed n<20.
P1-15 (v7) Regime Split + افشای فرسایش + گارد Overfitting (train/test + walk-forward با purge).
P1-16 (v7) امنیت توکن: statusOf + LP وزنی ≥۸۰٪ + حذف holderهای contract/burn + ۱۴ hard-fail + منبع دوم RugCheck/Honeypot.is + ریسک دولایه ساده.
P1-17 (v7) breaker per-chain + UnsupportedChain + code=4029 TransientError + dedup بر chain:address.
P1-18 (v7) یکای حجم: نرمال‌سازی quoteVolumeUsd برای Bybit/OKX/Gate + قفل کلید کش (symbol,interval).
P1-19 (v7) حذف ۷ نمایش گمراه‌کننده (پوشش هاردکد، $0.00، «۲ ساعت»، چیپ 200K، «اعتماد بیشتر»).
P1-20 (v7) گیت‌های سیگنال: انحصار متقابل گاوی/خرسی + گیت اجباری HTF+کندل بسته+حجم جهت‌دار + ScanResult sealed + fallback Bybit/OKX.
P1-21 (v7) الزام Ablation Table برای هر گیت جدید سیگنال.
P1-22 (v7) تست واقعی ۸ فایل پرریسک + پاکسازی ~۳۹ تست تهی + گیت تشخیص الگوی تست تهی.
P1-23 (v7) NotificationIds مرکزی + dedup per chain:address + policy=UPDATE + isTransient مشترک.
P1-24 (v7) RiskGate.check با PASS/BLOCK + دلایل صریح + اندازه حداقلی وقتی verdict ضعیف + افشای ریسک دنباله بدون استاپ.
P1-25 (v7) اعتبارسنجی ورودی‌های خارجی (Intent/DeepLink/API/نماد) fail-closed.
P1-26 (v7) Entity Attribution برای کاهش نویز هشدار نهنگ (انتقال داخلی صرافی/روتر/burn).

════════════════════════════════════════════════════════════
بخش ۶ — فاز P2: سخت‌سازی امنیتی / عملکرد / CI
════════════════════════════════════════════════════════════
P2-01 حذف Log.d/v در release با assumenosideeffects + mask اجباری آدرس + redaction api-key + ممنوعیت BODY logging.
P2-02 R8 full mode فقط پس از keep rule دقیق Gson/Retrofit + تست دود release با JSON واقعی؛ تا آن زمان ممنوع (تله T-3).
P2-03 حذف فایل proguard با فاصله نامرئی + lint برای Unicode whitespace [مشروط به V-08].
P2-04 pinning انتخابی Helius/GoPlus/RPC با backup pin یا schema validation سخت + امتناع از حکم «امن» خارج از schema.
P2-05 زمان یکنواخت elapsedRealtime + مبنای زمان سرور (هدر Date) + هشدار انحراف>۶۰s.
P2-06 NotificationGuard => LRU بر پایه Room/DataStore سقف ۵۰۰۰ + پاک‌سازی زمانی + مهاجرت به ذخیره امن.
P2-07 شناسه اعلان = hash کلید رویداد + InboxStyle/group + summary؛ اعلان فقط بر تغییر state.
P2-08 حذف Thread.sleep از Interceptor + سقف retry=2 و backoff<=15s + withTimeout بودجه کل ۲۰s.
P2-09 حذف اسکن دوگانه ۲۵ سپس ۲۰۰ + غربال دومرحله‌ای ticker/24hr => klines فقط کاندیدها + نمایش پوشش این دور.
P2-10 pre-filter امتیاز قبل از GoPlus؛ فقط ۳۰ برتر + صف rate-limited با فاصله.
P2-11 TTL کش وابسته به تایم‌فریم + ذخیره کندل بسته در Room + دانلود دلتا (نه TTL ۱۵۰۰s — ممنوعه).
P2-12 cursor آخرین signature per wallet + کش decode + بودجه RPC.
P2-13 ارزیابی گروهی سیگنال‌های OPEN multi-symbol به‌جای N فراخوانی.
P2-14 اعتبارسنجی سریع pool پس از migration (تغییر ناگهانی reserve).
P2-15 snapshot universe => فایل gzip/Room به‌جای SharedPreferences.
P2-16 CI: branch protection + Dependabot + CodeQL + detekt + lintRelease abortOnError + contract test اجباری ۸ provider.
P2-17 ارتقای targetSdk/compileSdk به حداقل الزام فعلی Play (۳۵+؛ الزام روز تأیید شود).
P2-18 مهاجرت EncryptedSharedPreferences => DataStore+Tink + یکپارچه‌سازی SecureStorage روی data/ + حذف store/ + putString => Result + migration فقط پس از Saved.
P2-19 بنر دائمی وقتی مجوز اعلان رد شده یا سهمیه باتری محدود.
P2-20 صفحه Diagnostics: persist-fail / 429-per-host / breaker-open / پوشش اسکن / تازگی داده.
P2-21 شمارش age_UNKNOWN در قیف MemeRadar (رفع mismatch ریاضی summary).
P2-22 یکنواخت‌سازی پای قیمت GeckoDex بر اساس kind.
P2-23 (v7) ViewModel/Repository برای صفحات پرترافیک + توقف scope.launch فراری.
P2-24 (v7) ProviderGateway همه‌جا + ValuationService/PriceQuote + حذف مسیر نمادمحور.
P2-25 (v7) ارکستراتور واحد ۳۰ دقیقه‌ای با صف اولویت + بودجه تماس per host.
P2-26 (v7) ScanTopWhalesJob برای ۱۰۰۰ ارز + لیدربورد مبتنی بر رویداد.
P2-27 (v7) حذف ~۹۵۰ خط کد مرده (SpotEngine + fail-closed هم‌زمان) یا انتقال به legacy/.
P2-28 (v7) اتصال FuturesChartScreen موجود به‌جای placeholder «به‌زودی».
P2-29 (v7) LRU سقف‌دار کش استاتیک WalletForensics + withContext(IO) برای Store.
P2-30 (v7) کتابخانه اندیکاتور واحد + تست مرجع TA-Lib + catch => Result.failure نه ۰.
P2-31 (v7) بک‌تست روی همان SignalModel تولیدی + universe تاریخی + walk-forward با purge.
P2-32 (v7) safeOpen(url) با whitelist + لاگ wrapper بدون stacktrace + mask آدرس.
P2-33 (v7) User-Agent شفاف PumpWatch/1.5 + نمایش صریح 451.
P2-34 (v7) Helius client واحد lazy با interceptor پویا + «Test key» + mask URL.
P2-35 (v7) DexScreener کف max($10k, 1% بیشترین) + میانه وزنی.
P2-36 (v7) rate-limit وزنی پویا (هدر X-MBX-USED-WEIGHT) — مشروط به reachability از IP ایران.
P2-37 اختیاری: رفع بیلد محلی Termux با override باینری aapt2 ARM64.

════════════════════════════════════════════════════════════
بخش ۷ — فاز P3: قابلیت محصولی روی کلاینت
════════════════════════════════════════════════════════════
P3-01 WhaleBatchScanner روی top-1000 فیلتر حجم/نقدینگی => ۲۰۰ سکه هم‌روندی<=10 merge-source.
P3-02 سیگنال ترکیبی نهنگ+کف‌خر: bottomTag فارنزیک + فشار ACCUMULATION همان mint.
P3-03 Pre-Pump Watchlist: لیست seed<20 توکن ۰-۳۰ دقیقه + foreground service ۵ دقیقه‌ای opt-in + حالت Degen minAge=0 liq>=1k با رد UNKNOWN.
P3-04 صفحه After-Pump Forensics: بعد هر پامپ کیف‌هایی که زود خریدند.
P3-05 کارت «چرا این سیگنال» + حالت صریح عدم معامله + امتیاز کیفیت داده؛ طراحی مینیمال شیشه‌ای با تأکید نارنجی-سبز.
P3-06 ضد FOMO: اگر قیمت از entry فاصله گرفت => MISSED نه BUY.
P3-07 دیتاست برچسب آدرس صرافی/بریج/deployer/بات/MM => smart-money labeling.
P3-08 تشخیص رویداد تخلیه کامل کیف به‌عنوان event مستقل.
P3-09 داشبورد وین‌ریت زنده محلی شامل همه سیگنال‌ها و بازنده‌ها.
P3-10 شفافیت متدولوژی: تغییر نام به Large Trade Flow + تفکیک CEX≠on-chain در UI.
P3-11 شبیه‌سازی واقعی خرید/فروش honeypot با eth_call + مالیات پویا + blacklist زمان‌اجرا.
P3-12 ماتریس پوشش شبکه/DEX/RPC/risk + risk parity؛ زنجیره بدون پوشش => UNKNOWN نه امن.
P3-13 (v7) Realized PnL + خوشه‌بندی کیف‌های مرتبط (کف‌خر و سقف‌فروش).

════════════════════════════════════════════════════════════
بخش ۸ — فاز P4: معماری سروری (تصمیم استراتژیک)
════════════════════════════════════════════════════════════
رصد ۱۰۰۰ ارز + کشف قبل پامپ + هشدار چندثانیه‌ای با WorkManager سی‌دقیقه‌ای روی گوشی از نظر فیزیکی ممکن نیست؛ سقف معماری است نه کیفیت کد.
P4-00 ADR تصمیم: پذیرش هزینه ماهانه (ده‌ها تا چند صد دلار در مقیاس کوچک؛ با قیمت روز بازمحاسبه) + مسئولیت حقوقی/امنیتی/GDPR. اگر نه => اهداف رسماً به «دستیار پایش و ژورنال شخصی» تغییر کند.
P4-01 market-ingest WebSocket کندل/trade/orderbook/mark/funding برای ۱۰۰۰ نماد (یک اتصال برای همه کاربران).
P4-02 dex-ingest شنود PairCreated/PoolCreated روی EVM + لاگ Raydium/Pump.fun روی سولانا.
P4-03 chain-ingest webhook کیف‌پول Helius/Alchemy/QuickNode به‌جای polling.
P4-04 risk-ingest GoPlus + شبیه‌سازی خرید/فروش روی fork.
P4-05 ذخیره‌سازی TimescaleDB/ClickHouse + Redis کش/dedup + Postgres.
P4-06 انتقال موتورهای خالص Kotlin به ماژول KMP مشترک + نسخه‌بندی استراتژی + feature snapshot + kill-switch.
P4-07 ValidationService + داشبورد عمومی وین‌ریت زنده.
P4-08 تحویل REST + WebSocket + FCM؛ اپ کلاینت نازک + Room.
P4-09 Auth + حریم خصوصی + observability + پشتیبان‌گیری + SLA.

════════════════════════════════════════════════════════════
بخش ۹ — دروازه‌های Go-Live (تعریف «بهترین»)
════════════════════════════════════════════════════════════
بالاترین وین‌ریت تضمینی وجود ندارد؛ معیار درست: expectancy خالص، maxDD، profit factor، ثبات خارج نمونه، کالیبراسیون.
۱ همه P0 بسته + contract test هر ۸ provider سبز.
۲ هیچ سیگنالی روی کندل مصنوعی یا اندیکاتور نامعتبر منتشر نشود.
۳ بک‌تست دو عدد وین‌ریت in-sample/out-of-sample + فاصله گزارش‌شده.
۴ مدل هزینه پویا + لیکویید پلکانی + فاندینگ تاریخی.
۵ حداقل ۹۰ روز سیگنال زنده ثبت‌شده با نتیجه واقعی قابل مشاهده در اپ.
۶ صفر شکست خاموش؛ هر خطا وضعیت صریح دارد.
۷ برای ادعای «قبل پامپ» و «۱۰۰۰ ارز»، P4 اجرا شده باشد.

════════════════════════════════════════════════════════════
بخش ۱۰ — Traceability (نگاشت منابع به صف)
════════════════════════════════════════════════════════════
FA: C-1=>P0-01 | S-1,S-8=>P0-02 | S-4,S-5=>P0-16 | L-3=>P0-17 | L-4,L-5=>P0-18,P1-11 | L-1,L-2=>P1-08 | L-6,L-7=>P1-09 | C-3=>P1-10 | L-11=>P2-22 | L-9=>P2-21 | S-2,P-3=>P2-08 | S-3=>P2-04 | S-6=>P2-07 | S-7=>P2-17 | P-1=>P2-09 | P-2=>P2-10 | P-4=>P2-12 | P-5=>P2-13 | P-6=>P2-14 | P-7=>P2-15 | C-2=>P3-01 | C-4,L-10=>P3-03 | L-8=>P3-10 | P-8=>P4-00
R2: C-1=>P0-05 | C-2=>P0-02 | C-3=>P0-06 | C-4=>P0-07 | C-5,C-6=>P0-08,P0-09 | C-7=>P0-10 | S-1=>P0-11 | S-2=>P0-12 | S-3=>P2-01
GPT: C-1..C-5=>P0-08..P0-12 | C-6=>P0-13 | L-1=>P0-07 | L-2=>P0-15 | L-3=>P1-06 | L-4..L-6=>P1-01..P1-03 | L-7=>P1-04 | L-8=>P1-08,P3-10 | L-9=>P1-05 | L-10=>P1-07 | S-1=>P2-16 | S-2=>P2-04 | S-3=>P2-01 | S-4,S-5=>P2-02,P2-03 | S-6=>P0-14 | مقیاس‌پذیری=>P2-09,P4-01..03 | محصولی=>P3-05,P3-06,P3-09,P1-10,P1-12
GLM: C-1..C-4=>P0-08..P0-11 | C-5=>P0-07 | S-1,S-2=>P2-04,P2-01 | S-3,S-4=>P2-01,P2-02 | S-5=>P2-05 | S-6=>P2-06 | S-7=>P2-16 | S-8=>P2-19 | L-1,L-2=>P0-15,P1-06 | L-3..L-6=>P1-01..P1-04 | L-7=>P1-08 | L-8,L-9,L-10=>P1-05,P1-10,P1-07 | P-1,P-2=>P2-09,P4-02 | P-3,P-4=>P2-06,P2-07 | P-5,P-6=>P2-11,P2-16 | غایب=>P3-07,P1-12
v7: P0-1,P0-1b,P0-2,I10=>بسته | P0-6=>P0-19 | P0-9=>P0-20 | P0-7=>P0-21 | P0-8=>P0-22 | P1-1=>P2-18 | P1-2=>P1-09 | P1-3=>P1-10 | P1-4=>P1-08 | P1-6c=>P1-13 | P1-6b=>P1-14 | الحاقی‌ها=>P1-15 | P1-7=>P1-16 | P1-8=>P1-17 | P1-9=>P1-18 | P1-10=>P1-19 | P1-11=>P1-20 | P1-11b=>P1-21 | P1-12=>P1-22 | P1-13=>P2-07 | P1-14=>P1-24 | P1-15=>P1-25 | الحاقی نهنگ=>P1-26 | P2-22=>P2-36 | P3 الحاقی=>P3-13

════════════════════════════════════════════════════════════
بخش ۱۱ — جدول پیشرفت
════════════════════════════════════════════════════════════
P0-3 بسته | کامیت 607f8a33 | CI سبز | WalletForensicsMathTest
P0-4 بسته | کامیت bd935caf | CI سبز | QuickScannerMarketTypeTest
v7-P0-1/P0-1b/P0-2/I10 بسته | CI 44924191962 / 45237077507 / 45254403241
V-01..V-06 در انتظار اعتبارسنجی
P0-01,P0-02,P0-05..P4-09 در صف

════════════════════════════════════════════════════════════
بخش ۱۲ — زمینه اجرا (برای شروع در سشن جدید)
════════════════════════════════════════════════════════════
- مسیر پروژه: ~/PumpWatch3
- مخزن: https://github.com/hasanaskaryan1983/PumpWatch3 — شاخه main
- پکیج: com.pumpwatch.app
- محیط: Termux روی اندروید ARM64 (aarch64)
- پوش: git push origin main — credential از قبل کار می‌کند
- گریدل: gradlew واقعی 8.10 + wrapper jar سالم (43583 بایت)
- local.properties: sdk.dir=~/fake_sdk با licenses پذیرفته‌شده
- بیلد محلی: به‌دلیل AAPT2 x86_64 روی ARM64 شکست می‌خورد؛ مرجع تأیید فقط CI
- CI: assembleDebug + testDebugUnitTest + jacocoTestCoverageVerification
- خط مبنای تست: ۸۵۹ تست / ۰ شکست (run زنده)
- مسیر کد: app/src/main/java/com/pumpwatch/app/{engine,data,ui,worker,store,wallet}
- مسیر تست: app/src/test/java/com/pumpwatch/app/...
- اسناد همراه: docs/ROADMAP_v2.md (Traceability کامل)، docs/AUDIT_VERIFICATION.md
- قدم بعدی: اعتبارسنجی V-01..V-06 قبل از هر پچ P0
پایان سند v8. بعد از بستن هر آیتم: بخش ۳ و ۱۱ به‌روز + شاهد ثبت.
