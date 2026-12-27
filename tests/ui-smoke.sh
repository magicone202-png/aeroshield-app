#!/usr/bin/env bash
set -u
adb shell wm size 1080x1920
adb shell wm density 440
status=0
gradle connectedDebugAndroidTest --stacktrace || status=1
mkdir -p build/qa/phone build/qa/tablet
cp -r app/build/reports/androidTests/connected/. build/qa/phone/ || true
adb shell wm size 1600x2560
adb shell wm density 240
gradle connectedDebugAndroidTest --rerun --stacktrace || status=1
cp -r app/build/reports/androidTests/connected/. build/qa/tablet/ || true
exit "$status"
