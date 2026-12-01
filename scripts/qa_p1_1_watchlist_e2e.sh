#!/usr/bin/env bash
set -u

APP_ID="$(grep -RhoE 'applicationId[[:space:]]+"[^"]+"' app/build.gradle* 2>/dev/null | head -1 | sed 's/.*"\(.*\)"/\1/')"
PKG="${1:-${APP_ID:-com.pumpwatch.app}}"
ACTIVITY="${2:-${PKG}/.MainActivity}"

echo "Package: $PKG"
echo "Activity: $ACTIVITY"
echo ""

if ! command -v adb >/dev/null 2>&1; then
  echo "❌ adb not found. Install Android platform-tools or run from a machine with adb."
  exit 1
fi

echo "=== adb devices ==="
adb devices
echo ""

read -rp "This QA script clears app data for $PKG. Continue? [y/N] " confirm
if [[ "${confirm,,}" != "y" ]]; then
  echo "Aborted."
  exit 0
fi

echo ""
echo "=== 1. Clear app data ==="
adb shell pm clear "$PKG" || true

echo ""
echo "=== 2. Grant notification permission ==="
adb shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS || true

echo ""
echo "=== 3. Launch app ==="
adb shell am start -n "$ACTIVITY" || true

echo ""
echo "Manual step:"
echo "  1. Open Watchlist"
echo "  2. Add BTC"
echo "  3. Create alert: ABOVE price = 1"
echo ""
read -rp "Press Enter after adding BTC and creating ABOVE $1 alert..."

echo ""
echo "=== 4. Force-stop and restart app ==="
adb shell am force-stop "$PKG" || true
adb shell am start -n "$ACTIVITY" || true

echo ""
echo "Manual check:"
echo "  Verify BTC and alert still exist after restart."
read -rp "Press Enter after confirming persistence..."

echo ""
echo "=== 5. Find WorkManager job ids ==="
adb shell dumpsys jobscheduler | grep -E "$PKG|JOB #" | sed -n '1,120p' || true

echo ""
read -rp "Enter WorkManager JOB_ID to force run (blank = wait manually/up to 30m): " job_id

if [[ -n "$job_id" ]]; then
  echo ""
  echo "=== 6. Force WorkManager job ==="
  adb shell cmd jobscheduler run -f "$PKG" "$job_id" || true
else
  echo ""
  echo "No job id supplied. Wait up to 30 minutes for MonitorWorker, or rerun with job id."
fi

echo ""
echo "=== 7. Recent WatchlistStore/MonitorWorker logs ==="
adb logcat -d -s MonitorWorker:V WatchlistStore:V | grep -E 'Watchlist alerts fired|checkAndFire|notify|failed' | tail -80 || true

echo ""
echo "=== 8. Notification dump ==="
adb shell dumpsys notification --noredact | grep -A 12 -i pumpwatch || true

echo ""
echo "Done. Fill docs/qa/P1-1-watchlist-e2e.md evidence template and save logs/screenshots."
