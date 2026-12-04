#!/usr/bin/env bash
# Captures every showcase screen in light and dark on a running emulator.
set -euo pipefail
cd "$(dirname "$0")"

PKG=com.walsoup.linen.showcase
OUT=../../screenshots
mkdir -p "$OUT"

adb install -r showcase/build/outputs/apk/debug/showcase-debug.apk
adb shell wm size 720x1560
adb shell wm density 320

demo() { adb shell am broadcast -a com.android.systemui.demo -e command "$@" > /dev/null; }
freeze_status_bar() {
  demo enter
  demo clock -e hhmm 0900
  demo battery -e level 100 -e plugged false
  demo network -e wifi show -e level 4 -e mobile hide
  demo notifications -e visible false
}
adb shell settings put global sysui_demo_allowed 1

# screen id, then the dialect used for that shot. "catalog" is the index, not a screen id.
shots=(
  "catalog botanical"
  "compare botanical"
  "list botanical"
  "detail hanko"
  "settings graphite"
  "search ochre"
  "editor botanical"
  "onboarding hanko"
  "dialog graphite"
  "sheet ochre"
  "snackbar hanko"
  "live botanical"
  "review botanical"
  "telemetry graphite"
  "hub hanko"
  "resources ochre"
  "lab botanical"
  "controls ochre"
  "colors botanical"
  "type graphite"
)

for mode in light dark; do
  if [ "$mode" = dark ]; then adb shell cmd uimode night yes; else adb shell cmd uimode night no; fi
  sleep 2
  for shot in "${shots[@]}"; do
    screen=${shot%% *}
    dialect=${shot##* }
    adb shell am force-stop "$PKG"
    adb shell am start -W -n "$PKG/.MainActivity" -e screen "$screen" -e dialect "$dialect" -e capture 1 > /dev/null
    freeze_status_bar
    sleep 3
    adb exec-out screencap -p > "$OUT/$screen-$mode.png"
    echo "captured $screen-$mode ($dialect)"
  done
done
