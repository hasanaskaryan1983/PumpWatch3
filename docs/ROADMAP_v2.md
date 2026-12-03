# نقشه راه جامع PumpWatch3 — نسخه ۲.۰
مخزن: hasanaskaryan1983/PumpWatch3 (برند PumpDump)
کامیت مبنا: bd935caffce18c1c449942bc65533abb5d178f3b
تاریخ: ۴ دسامبر ۲۰۲۶
منابع ادغام‌شده: گزارش FA + Kimi + Claude + GPT-6.2 Astra + GLM
ماهیت: سند اجرایی مهندسی؛ توصیه سرمایه‌گذاری نیست.

## بخش ۰ — قواعد اجرا (قرارداد ضدانحراف)
- ترتیب صف الزامی: آیتم‌ها دقیقاً به ترتیب شماره اجرا می‌شوند؛ پریدن ممنوع.
- پروتکل هر آیتم: بازرسی کد / پچ کوچک / تأیید / نوشتن تست / کامیت / پوش / CI سبز / ثبت شاهد.
- بستن بدون شاهد ممنوع: فقط با لاگ CI سبز + نام تست قفل‌کننده.
- مرجع تأیید: CI گیت‌هاب (بیلد محلی Termux به‌دلیل باگ AAPT2 قابل اتکا نیست).
- توکن گیت‌هاب: همیشه در بلوک دستورات کاملاً جداگانه.
- اول تأیید بعد پچ: هیچ ادعایی بدون خواندن کد واقعی پذیرفته نمی‌شود.

## بخش ۱ — ماتریس اعتبارسنجی (قبل از هر پچ)
V-01 putString همیشه true؟ (R2/Claude) در برابر FA که می‌گوید SecretResult و fail-closed درست است — باید بررسی.
V-02 مسیر store/ یا data/ ؟ — متناقض؛ باید بررسی.
V-03 پنج PR مرج‌نشده؟ وجود تست RpcMethod در CI نشان می‌دهد بخشی اعمال شده — باید بررسی.
V-04 aggregate هم‌تراز UTC نیست؟ (R2) اثر ۳۰ امتیاز — باید بررسی.
V-05 total_volumes تفاضل گرفته می‌شود؟ (R2) فیلد چرخشی ۲۴h است — باید بررسی.
V-06 create_time_ms نوع Long؟ (GPT/PR1) — باید بررسی.
V-07 هزینه ۰.۳٪ با ۰.۱+۰.۰۵ هر طرف سازگار است — رفع ابهام.
V-08 فایل proguard با فاصله نامرئی (GPT) — با cat -A بررسی.
V-09 pinning بحرانی نیست؛ شدت صحیح متوسط — تعدیل.
V-10 شمارش ایرادها متفاوت؛ فهرست یکتا در بخش ۳ — ادغام.
V-11 آیتم‌های نقشه v1 (P0-1,2,5,6,7,8)؛ P0-6 در کد دیده می‌شود — باید بررسی.
V-12 MIN_TRADES=20 / minScore=40 / MAX_KEYS=200 / targetSdk=34 / R8 full off — از کد خوانده شوند.
خروجی: docs/AUDIT_VERIFICATION.md با خروجی واقعی grep. تا تکمیل این بخش هیچ پچ P0 شروع نمی‌شود.

## بخش ۲ — صف اجرا

### فاز P0 — جلوگیری از خروجی غلط / داده‌گمشکن / حفاظت خاموش
P0-01 مهاجرت FollowedWhalesStore: حذف فایل قدیمی فقط پس از SecretResult.Saved. تست: Keystore خراب => فایل می‌ماند.
P0-02 قرارداد fail-closed: حذف plaintext fallback + commit() به‌جای apply() + بررسی نتیجه در همه call siteها. تست: prefs=null => شکست نه موفقیت.
P0-03 [انجام شد] ریاضی فارنزیک + فیلتر AMM/Router/Burn + bottomTag با percentileOfRange<=0.15. کامیت 607f8a33. تست WalletForensicsMathTest.
P0-04 [انجام شد] حذف پیش‌فرض marketType + پاس صریح در ۹ call site. کامیت bd935caf. تست QuickScannerMarketTypeTest.
P0-05 aggregateAligned بر پایه سطل UTC + زمان بسته‌شدن + حذف سطل ناقص. تست: افزودن کندل به ابتدا => مرزها ثابت.
P0-06 توقف تفاضل حجم کوین‌گکو + hasVolume=false + حذف ۳۵ امتیاز حجم در آن مسیر. تست: حجم نزولی => حجم جعلی تولید نشود.
P0-07 candleSource = NATIVE_OHLC | SYNTHETIC + ممنوعیت stop/target روی مصنوعی + برچسب داده ناقص + وین‌ریت دوستونی.
P0-08 GoPlus سولانا: پارس typed برای mintable/freezable/closable/balance_mutable_authority + UNKNOWN. fixture واقعی.
P0-09 قفل LP: مقایسه عددی + جاروب کل مخزن برای مقایسه رشته‌ای GoPlus. تست "1"/"1.0"/1/null.
P0-10 RPC سولانا: getTransaction + jsonParsed + maxSupportedTransactionVersion:0 + uiAmountString. تست versioned و legacy.
P0-11 کلید Helius با Interceptor + redaction + دکمه تست اتصال getHealth. MockWebServer وجود api-key را تأیید کند.
P0-12 حذف dRPC مرده + health-check provider + ثبت نام provider پاسخ‌دهنده.
P0-13 Gate create_time_ms رشته => پارس دقیق decimal بدون عبور از Double. fixture واقعی.
P0-14 تفکیک SUCCESS/NO_DATA/STALE/PARTIAL/RATE_LIMITED/ERROR؛ خطای -32601/-32602 هرگز لیست خالی نسازد.
P0-15 پیش‌فرض خنثی => IndicatorResult(value,isValid,barsUsed)؛ ورودی نامعتبر => INSUFFICIENT_DATA. تست ۳۰ کندل => EMA200 نامعتبر.
P0-16 حذف ~۳۰ عملگر !! + پر کردن ~۲۷ catch خالی با Metrics/لاگ. تست JSON ناقص => کرش نکند.
P0-17 analyzePumpPotential: امتیاز isAtTop از +۳۰ به منفی/خنثی؛ فاصله از سقف فقط برای R:R.
P0-18 ارزیابی stop/target با high/low کندل نه close + اعتبارسنجی تطابق pool در SignalLogger.

### فاز P1 — صحت مالی و آماری
P1-01 مدل هزینه پویا costPct(venue,marketType,maker/taker,notional,depth,spread,liquidity,gas,tokenTax,funding)؛ حداقل impact≈notional/liquidity برای DEX.
P1-02 لیکوییدیشن: maintenance margin tier (Binance/Bybit) + mark price + هزینه بستن اجباری؛ سقف پیش‌فرض اهرم ۱۰ با هشدار.
P1-03 فاندینگ تاریخی واقعی /fapi/v1/fundingRate؛ در نبود داده سناریوی بدبینانه.
P1-04 Kelly: MIN_TRADES=100 + کران پایین اطمینان Wilson/bootstrap + shrinkage + کاهش سایز پس از drawdown + ریسک بر پایه فاصله استاپ؛ نمایش n و CI.
P1-05 یکسان‌سازی همه EMAها (۴ نسخه): seed با SMA + warmup>=3×period.
P1-06 کالیبراسیون آستانه با walk-forward + سهمیه سخت سیگنال در هر دور + نمایش تعداد نماد اسکن‌شده + precision/recall/FDR.
P1-07 train/validation/holdout زمانی + walk-forward + universe نقطه‌درزمان + لحاظ delisted + گزارش دوعددی وین‌ریت + CI آماری.
P1-08 WhaleFlow: اجتماع چندصرافی + dedup(source,time,price,qty) + پنجره یکنواخت + صفحه‌بندی OKX تا ۱۰۰۰ + آستانه صدکی per-symbol + خوشه‌بندی سفارش والد TWAP/iceberg.
P1-09 هشدار نهنگ با مبلغ USD + رمزگشایی چندپا net per mint + تکمیل DEX_PROGRAMS (pump.fun/Meteora/Moonshot).
P1-10 ledger per-trader => وین‌ریت واقعی + open-position برای EVM + اصلاح/حذف فیلد wallet + رتبه‌بندی آماری (expectancy/PF/maxDD/Sortino/Wilson/n/قدمت/پوشش).
P1-11 سرویس Pricing واحد + pairKey=chain+mint برای همه قیمت‌ها + انتخاب پای قیمت بر اساس kind.
P1-12 حلقه اعتبارسنجی: ثبت همه سیگنال‌ها + ارزیابی ۱/۴/۲۴/۷۲/۱۶۸ ساعت با MFE/MAE/netPnL/expectancy/Brier/calibration.

### فاز P2 — سخت‌سازی امنیتی / عملکرد / CI
P2-01 حذف Log.d/v در release با assumenosideeffects + mask اجباری آدرس + redaction api-key + ممنوعیت BODY logging.
P2-02 بازگرداندن R8 full mode + keep rule دقیق Gson/Retrofit + تست دود release با JSON واقعی.
P2-03 حذف فایل proguard با فاصله نامرئی + lint برای Unicode whitespace در نام فایل.
P2-04 pinning انتخابی Helius/GoPlus/RPC با backup pin یا schema validation سخت + امتناع از حکم امن وقتی پاسخ خارج از schema.
P2-05 زمان یکنواخت elapsedRealtime برای فواصل + مبنای زمان سرور هدر Date + هشدار انحراف>۶۰s.
P2-06 NotificationGuard => LRU بر پایه Room/DataStore سقف ۵۰۰۰ + پاک‌سازی زمانی + مهاجرت به ذخیره امن.
P2-07 شناسه اعلان = hash کلید رویداد + InboxStyle/group + summary؛ اعلان فقط بر تغییر state.
P2-08 حذف Thread.sleep از Interceptor + سقف retry=2 و backoff<=15s + withTimeout بودجه کل ۲۰s برای RPC.
P2-09 حذف اسکن دوگانه ۲۵ سپس ۲۰۰ + غربال دومرحله‌ای ticker/24hr => klines فقط کاندیدها + نمایش پوشش این دور.
P2-10 pre-filter امتیاز قبل از GoPlus؛ فقط ۳۰ برتر + صف rate-limited با فاصله.
P2-11 TTL کش وابسته به تایم‌فریم + ذخیره کندل بسته در Room + دانلود دلتا.
P2-12 cursor آخرین signature per wallet + کش decode + بودجه RPC.
P2-13 ارزیابی گروهی سیگنال‌های OPEN multi-symbol به‌جای N فراخوانی.
P2-14 اعتبارسنجی سریع pool پس از migration تشخیص تغییر ناگهانی reserve.
P2-15 snapshot universe => فایل gzip/Room به‌جای SharedPreferences.
P2-16 CI: branch protection + Dependabot + CodeQL + detekt + lintRelease abortOnError + contract test اجباری برای GoPlus/Helius/Gate/Binance/Bybit/OKX/GeckoTerminal/DexScreener.
P2-17 ارتقای targetSdk/compileSdk به حداقل الزام فعلی Play (۳۵+؛ الزام روز تأیید شود).
P2-18 مهاجرت EncryptedSharedPreferences deprecated => DataStore+Tink با مهاجرت داده و تست رمزنگاری.
P2-19 بنر دائمی وقتی مجوز اعلان رد شده یا سهمیه باتری محدود است.
P2-20 صفحه Diagnostics: persist-fail / 429-per-host / breaker-open / پوشش اسکن / تازگی داده.
P2-21 شمارش age_UNKNOWN در قیف MemeRadar رفع mismatch ریاضی summary.
P2-22 یکنواخت‌سازی پای قیمت GeckoDex بر اساس kind.
P2-23 اختیاری: رفع بیلد محلی Termux با override باینری aapt2 ARM64.

### فاز P3 — قابلیت محصولی روی کلاینت
P3-01 WhaleBatchScanner روی top-1000 فیلتر حجم/نقدینگی => ۲۰۰ سکه هم‌روندی<=10 merge-source.
P3-02 سیگنال ترکیبی نهنگ+کف‌خر: bottomTag فارنزیک + فشار ACCUMULATION همان mint.
P3-03 Pre-Pump Watchlist: لیست seed<20 توکن ۰-۳۰ دقیقه + foreground service ۵ دقیقه‌ای opt-in + حالت Degen minAge=0 liq>=1k با رد UNKNOWN.
P3-04 صفحه After-Pump Forensics: بعد هر پامپ کیف‌هایی که زود خریدند.
P3-05 کارت چرا این سیگنال + حالت صریح عدم معامله + امتیاز کیفیت داده؛ طراحی مینیمال شیشه‌ای با تأکید نارنجی-سبز.
P3-06 ضد FOMO: اگر قیمت از entry فاصله گرفت => MISSED نه BUY.
P3-07 دیتاست برچسب آدرس صرافی/بریج/deployer/بات/MM => smart-money labeling.
P3-08 تشخیص رویداد تخلیه کامل کیف به‌عنوان event مستقل.
P3-09 داشبورد وین‌ریت زنده محلی شامل همه سیگنال‌ها و بازنده‌ها.
P3-10 شفافیت متدولوژی: تغییر نام به Large Trade Flow + تفکیک CEX≠on-chain در UI.
P3-11 شبیه‌سازی واقعی خرید/فروش honeypot با eth_call + مالیات پویا + blacklist زمان‌اجرا.
P3-12 ماتریس پوشش شبکه/DEX/RPC/risk + risk parity؛ زنجیره بدون پوشش => UNKNOWN نه امن.

### فاز P4 — معماری سروری (تصمیم استراتژیک)
رصد ۱۰۰۰ ارز + کشف قبل پامپ + هشدار چندثانیه‌ای با WorkManager سی‌دقیقه‌ای روی گوشی از نظر فیزیکی ممکن نیست؛ این سقف معماری است نه کیفیت کد.
P4-00 ADR تصمیم: پذیرش هزینه ماهانه ده‌ها تا چند صد دلار در مقیاس کوچک باید با قیمت روز بازمحاسبه شود + مسئولیت حقوقی/امنیتی/GDPR. اگر نه => اهداف رسماً به دستیار پایش و ژورنال شخصی تغییر کند.
P4-01 market-ingest WebSocket کندل/trade/orderbook/mark/funding برای ۱۰۰۰ نماد یک اتصال برای همه کاربران.
P4-02 dex-ingest شنود PairCreated/PoolCreated روی EVM + لاگ Raydium/Pump.fun روی سولانا.
P4-03 chain-ingest webhook کیف‌پول Helius/Alchemy/QuickNode به‌جای polling.
P4-04 risk-ingest GoPlus + شبیه‌سازی روی fork.
P4-05 ذخیره‌سازی TimescaleDB/ClickHouse + Redis کش/dedup + Postgres.
P4-06 انتقال موتورهای خالص Kotlin به ماژول KMP مشترک + نسخه‌بندی استراتژی + feature snapshot + kill-switch.
P4-07 ValidationService + داشبورد عمومی وین‌ریت زنده.
P4-08 تحویل REST + WebSocket + FCM؛ اپ کلاینت نازک + Room.
P4-09 Auth حریم خصوصی observability پشتیبان‌گیری SLA.

## بخش ۳ — فهرست یکتای همه ایرادها (Traceability)
FA C-1=>P0-01 | FA S-1,S-8=>P0-02 | FA S-4,S-5=>P0-16 | FA L-3=>P0-17 | FA L-4,L-5=>P0-18,P1-11 | FA L-1,L-2=>P1-08 | FA L-6,L-7=>P1-09 | FA C-3=>P1-10 | FA L-11=>P2-22 | FA L-9 funnel=>P2-21 | FA S-2,P-3=>P2-08 | FA S-3=>P2-04 | FA S-6=>P2-07 | FA S-7=>P2-17 | FA P-1=>P2-09 | FA P-2=>P2-10 | FA P-4=>P2-12 | FA P-5=>P2-13 | FA P-6=>P2-14 | FA P-7=>P2-15 | FA L-12=>P2-07 | FA C-2=>P3-01 | FA C-4,L-10=>P3-03 | FA L-8=>P3-10 | FA P-8=>P4-00 | FA پیشنهاد۱..۵=>P3-02,P3-03,P3-04,P1-11,P2-20
R2 C-1=>P0-05 | R2 C-2=>P0-02 | R2 C-3=>P0-06 | R2 C-4=>P0-07 | R2 C-5,C-6=>P0-08,P0-09 | R2 C-7=>P0-10 | R2 S-1=>P0-11 | R2 S-2=>P0-12 | R2 S-3=>P2-01
GPT C-1..C-5=>P0-08..P0-12 | GPT C-6=>P0-13 | GPT L-1=>P0-07 | GPT L-2=>P0-15 | GPT L-3=>P1-06 | GPT L-4,L-5,L-6=>P1-01,P1-02,P1-03 | GPT L-7=>P1-04 | GPT L-8=>P1-08,P3-10 | GPT L-9=>P1-05 | GPT L-10=>P1-07 | GPT S-1=>P2-16 | GPT S-2=>P2-04 | GPT S-3=>P2-01 | GPT S-4,S-5=>P2-02,P2-03 | GPT S-6=>P0-14 | GPT مقیاس‌پذیری=>P2-09,P4-01..03 | GPT پیشنهاد محصولی=>P3-05,P3-06,P3-09,P1-10,P1-12 | GPT ۱۶ آیتم ناتمام=>بخش۵
GLM C-1..C-4=>P0-08..P0-11 | GLM C-5=>P0-07 | GLM S-1,S-2=>P2-04,P2-01 | GLM S-3,S-4=>P2-01,P2-02 | GLM S-5=>P2-05 | GLM S-6=>P2-06 | GLM S-7=>P2-16 | GLM S-8=>P2-19 | GLM L-1,L-2=>P0-15,P1-06 | GLM L-3..L-6=>P1-01..P1-04 | GLM L-7=>P1-08 | GLM L-8,L-9,L-10=>P1-05,P1-10,P1-07 | GLM P-1,P-2=>P2-09,P4-02 | GLM P-3,P-4=>P2-06,P2-07 | GLM P-5,P-6=>P2-11,P2-16 | GLM دو قابلیت غایب=>P3-07,P1-12
نقشه v1 P0-3,P0-4=>انجام شد | نقشه v1 P0-1,2,5,6,7,8=>V-11

## بخش ۴ — دروازه‌های Go-Live (تعریف بهترین)
بالاترین وین‌ریت تضمینی وجود ندارد؛ معیار درست expectancy خالص، maxDD، profit factor، ثبات خارج نمونه، کالیبراسیون.
۱ همه P0 بسته + contract test هر ۸ provider سبز.
۲ هیچ سیگنالی روی کندل مصنوعی یا اندیکاتور نامعتبر منتشر نشود.
۳ بک‌تست دو عدد وین‌ریت in-sample/out-of-sample + فاصله گزارش‌شده.
۴ مدل هزینه پویا + لیکویید پلکانی + فاندینگ تاریخی.
۵ حداقل ۹۰ روز سیگنال زنده ثبت‌شده با نتیجه واقعی قابل مشاهده در اپ.
۶ صفر شکست خاموش؛ هر خطا وضعیت صریح دارد.
۷ برای ادعای قبل پامپ و ۱۰۰۰ ارز، P4 اجرا شده باشد.

## بخش ۵ — تکمیل پوشش ممیزی
خواندن خط‌به‌خط همه data/ و engine/ و ui/ و store/ و worker/ و wallet/domain و wallet/gateway.
بازبینی همه تست‌ها برای assertion ضعیف و تست‌های تثبیت‌کننده implementation.
اجرای مستقل build/test/lint/JaCoCo/release.
استخراج پوشش به تفکیک package و branch.
بررسی dependency و CVE با نسخه دقیق.
اعتبارسنجی همه مدل‌های JSON با مستندات رسمی ۸ provider.
تست پویا روی APK: logcat/traffic/backup/deep link/storage.
فهرست نهایی همه فایل‌ها با وضعیت خوانده شد/سالم/دارای ایراد.
ماتریس پوشش شبکه/DEX/RPC/risk.
بنچمارک رقبا و قیمت‌گذاری.
ثبت شماره خط دقیق روی یک کامیت ثابت.

## بخش ۶ — پاسخ آماده به ایرادهای تکراری/نادرست
قرارداد هوشمند امن نیست؟ پروژه هیچ قرارداد هوشمندی ندارد؛ *.sol=صفر؛ ریسک=صحت تحلیل قرارداد دیگران.
نبود pinning بحرانی؟ بدون threat model متوسط است؛ cleartext سراسری بسته؛ schema validation+fail-closed عملی‌تر.
هزینه ۰.۳٪ تناقض؟ ندارد؛ ۰.۱+۰.۰۵ هر طرف=۰.۳ round-trip.
CI تزئینی؟ JaCoCo verification + امضای release pre-flight + contract test اجباری.
وین‌ریت دستکاری؟ EXP و LIQUIDATED در مخرج؛ کندل باز حذف؛ holdout جدا؛ داشبورد زنده عمومی.
کلید در مخزن؟ صفر secret هاردکد؛ keystore فقط از env.
tracker دارد؟ هیچ SDK تحلیل/کرش ثالث در dependencies نیست.

## بخش ۷ — جدول پیشرفت
P0-03 بسته | کامیت 607f8a33 | CI سبز | WalletForensicsMathTest
P0-04 بسته | کامیت bd935caf | CI سبز | QuickScannerMarketTypeTest
V-01..V-12 در انتظار
P0-01,P0-02,P0-05..P4-09 در صف

## بخش ۸ — زمینه اجرا (برای شروع در سشن جدید)
- مسیر پروژه: ~/PumpWatch3
- مخزن: https://github.com/hasanaskaryan1983/PumpWatch3 — شاخه main
- پکیج: com.pumpwatch.app
- محیط: Termux روی اندروید ARM64 (aarch64)
- پوش: git push origin main — credential از قبل کار می‌کند
- گریدل: gradlew واقعی نسخه 8.10 و gradle-wrapper.jar سالم (43583 بایت) جایگزین شده
- local.properties: sdk.dir=/data/data/com.termux/files/home/fake_sdk با licenses پذیرفته‌شده
- بیلد محلی: به‌دلیل AAPT2 نسخه x86_64 روی ARM64 شکست می‌خورد؛ مرجع تأیید فقط CI گیت‌هاب
- CI: assembleDebug + testDebugUnitTest + jacocoTestCoverageVerification
- خط مبنای تست: 877 تست
- مسیر کد: app/src/main/java/com/pumpwatch/app/{engine,data,ui,worker,store,wallet}
- مسیر تست: app/src/test/java/com/pumpwatch/app/...
- اسناد همراه: docs/AUDIT_VERIFICATION.md و گزارش‌های FA/Kimi/Claude/GPT/GLM
- وضعیت فعلی: P0-03 و P0-04 بسته با CI سبز
- قدم بعدی: اعتبارسنجی V-01 و V-02 و V-03 قبل از هر پچ P0
