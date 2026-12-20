#!/usr/bin/env bash
# Emulator smoke test: installs the debug APK, walks the three destinations, captures
# screenshots, and fails if the app crashes. Run by the "smoke" CI job.
set -u
PKG=com.acegears.acedrive
OUT=smoke-out
mkdir -p "$OUT"

shot() { adb exec-out screencap -p > "$OUT/$1.png"; }

adb install -r app-debug.apk || exit 1
adb shell pm grant $PKG android.permission.ACCESS_FINE_LOCATION
adb logcat -c
adb shell am start -W -n $PKG/.MainActivity || exit 1
sleep 10
adb shell wm size | tee "$OUT/display.txt"
shot 01-dashboard-phone

# Bottom navigation bar on a 1080x2400 portrait display.
adb shell input tap 540 2230; sleep 4; shot 02-apps-phone
adb shell input tap 900 2230; sleep 4; shot 03-settings-phone
adb shell input swipe 540 1800 540 600 300; sleep 2; shot 04-settings-phone-scrolled
adb shell input tap 180 2230; sleep 3

# Head-unit sized landscape window.
adb shell wm size 1280x720
adb shell wm density 160
sleep 6
shot 05-dashboard-headunit
adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 && adb pull /sdcard/ui.xml "$OUT/headunit-ui.xml" >/dev/null 2>&1
adb shell wm size reset
adb shell wm density reset
sleep 3

adb logcat -d > "$OUT/logcat-full.txt"
grep -A 40 "FATAL EXCEPTION" "$OUT/logcat-full.txt" > "$OUT/crash.txt"
grep -E "AndroidRuntime|$PKG" "$OUT/logcat-full.txt" | tail -n 200 > "$OUT/logcat.txt"
rm "$OUT/logcat-full.txt"

if [ -s "$OUT/crash.txt" ]; then echo "CRASH"; echo crash > "$OUT/status.txt"; exit 1; fi
if ! adb shell pidof $PKG >/dev/null; then echo "NOT RUNNING"; echo not-running > "$OUT/status.txt"; exit 1; fi
echo ok > "$OUT/status.txt"
