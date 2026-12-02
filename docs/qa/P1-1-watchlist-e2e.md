# P1-1 Watchlist E2E — Real Device QA Evidence

Baseline SHA: `d1f4abc5`

This checklist proves the real Android chain:

```text
Add coin → persist in WatchlistStore/SecureStorage → restart app → MonitorWorker runs → alert notification appears
```

CI unit/integration tests prove logic only. This document is for real-device evidence.

---

## Preconditions

- Device/emulator with Android 8+ preferred.
- Debug or release APK installed.
- `adb` available.
- Internet access for CoinGecko API.
- Notification permission granted.

---

## QA Script

Run:

```bash
bash scripts/qa_p1_1_watchlist_e2e.sh
```

The script is interactive and destructive: it clears app data.

---

## Manual Steps

### 1. Clear app data

```bash
adb shell pm clear com.pumpwatch.app
```

### 2. Grant notification permission

```bash
adb shell pm grant com.pumpwatch.app android.permission.POST_NOTIFICATIONS
```

### 3. Launch app

```bash
adb shell am start -n com.pumpwatch.app/.MainActivity
```

### 4. Add a watchlist coin

In UI:

- Open Watchlist
- Add coin
- Search/select `BTC`
- Confirm addition

Expected:

- BTC appears in the selected category.

### 5. Create an alert that must trigger

Create alert:

- Condition: ABOVE
- Price: `1`

Why:

- BTC current price should be greater than `$1`, so the alert should fire on next worker run.

### 6. Restart app

```bash
adb shell am force-stop com.pumpwatch.app
adb shell am start -n com.pumpwatch.app/.MainActivity
```

Expected:

- BTC still exists.
- Alert still exists.

This proves persistence beyond in-memory UI state.

### 7. Trigger MonitorWorker

Option A — wait up to 30 minutes.

Option B — force WorkManager job:

```bash
adb shell dumpsys jobscheduler | grep -E 'com.pumpwatch.app|JOB #'
adb shell cmd jobscheduler run -f com.pumpwatch.app <JOB_ID>
```

### 8. Verify alert fired

Check logs:

```bash
adb logcat -d -s MonitorWorker:V WatchlistStore:V | grep -E 'Watchlist alerts fired|checkAndFire|notify'
```

Expected:

```text
Watchlist alerts fired: 1
```

or similar.

Check notification:

```bash
adb shell dumpsys notification --noredact | grep -A 10 -i pumpwatch
```

Expected:

- A notification with title containing `واچ‌لیست` and BTC.

---

## Evidence Template

Fill this after running:

```text
Date:
Device:
Android version:
APK SHA / build:
App version:

Steps executed:
- [ ] pm clear
- [ ] notification permission granted
- [ ] BTC added
- [ ] ABOVE $1 alert created
- [ ] force-stop + restart
- [ ] data persisted after restart
- [ ] MonitorWorker triggered
- [ ] alert notification observed

Log excerpt:

Notification excerpt:

Screenshot:

Result:
- [ ] PASS
- [ ] FAIL
```

---

## Pass Criteria

P1-1 real E2E passes only if all are true:

1. Added coin survives app restart.
2. Created alert survives app restart.
3. Worker execution fires the alert.
4. Notification is displayed.
5. No crash occurs.

---

## Known Limitations

- Real network dependency: CoinGecko may rate-limit or fail.
- WorkManager timing can be delayed by battery optimization.
- Notification permission may be revoked by OEM settings.
- CI currently does not run connected Android tests.

---

## No-adb / Termux path: DEBUG-only manual trigger

If `adb` is not available, use the debug APK produced by CI.

### Steps

1. Download the latest `pumpdump-debug-apk` artifact from the successful CI run.
2. Install it on the Android device.
3. Open PumpWatch → Watchlist.
4. Add `BTC`.
5. Create an alert:
   - Condition: ABOVE
   - Price: `1`
6. Force-stop the app and reopen it.
7. Verify BTC and alert still exist.
8. In Watchlist, find the DEBUG card:
   - “بررسی دستی هشدارها (DEBUG)”
9. Tap:
   - “▶ اجرای checkAndFire”
10. Expected result:
   - Message like: `✅ بررسی انجام شد؛ هشدارهای فعال‌شده: 1`
   - A real notification appears with title containing `واچ‌لیست` and BTC.

### What this proves

- Real persistence through `WatchlistStore` / `SecureStorage`
- Real network fetch through `ApiClient.getTop1000Coins()`
- Real alert evaluation through `WatchlistStore.checkAndFire()`
- Real notification delivery path through `WatchlistStore.notify()`

### What this does NOT prove

- WorkManager periodic scheduling itself
- Automatic background execution after 30 minutes
- Connected Android instrumentation test

Those remain separate evidence requirements if full automated E2E is desired.

---

## P1-1 step 5c: alert persistence scope

- `ABOVE` / `BELOW` alerts are persisted via `WatchlistStore.addAlert` and restored on reload.
- `CHANGE_UP` / `CHANGE_DOWN` are NOT persisted in this step; UI shows an honest message.
- Adding an alert now shows «✅ هشدار ذخیره شد.» on success.

## DEBUG card availability

The DEBUG card only appears in debug builds (`FLAG_DEBUGGABLE`).
Use artifact `pumpdump-debug-apk`, not `pumpwatch-release-signed`.
