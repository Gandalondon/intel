#!/usr/bin/env bash
# Captures real Intel screens from the debug build on an emulator (listing-art branch only).
# Phone set to 1170 x 2532 at 3x (390 x 844 dp), the same shape as the Play listing's phone frame.
set -x
cd "$(dirname "$0")"
OUT=out; mkdir -p $OUT
A="timeout 60 adb shell"

serve() { cp "weeks/$1.json" srv/week.json; }
shot() { sleep 3; adb exec-out screencap -p > "$OUT/$1.png"; }
tap_text() { # tap the centre of the first view whose text is $1
  $A uiautomator dump /sdcard/ui.xml >/dev/null; adb pull /sdcard/ui.xml ui.xml >/dev/null
  b=$(python3 - "$1" <<'E'
import re,sys
x=open('ui.xml').read()
for m in re.finditer(r'text="([^"]*)"[^>]*?bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',x):
    if m.group(1)==sys.argv[1]:
        a,b,c,d=map(int,m.groups()[1:]); print((a+c)//2,(b+d)//2); break
E
)
  echo "tap $1 at $b"; [ -n "$b" ] && $A input tap $b; sleep 2
}
launch() { $A am force-stop ganda.intel; $A am start -n ganda.intel/com.gandalondon.intel.MainActivity; sleep 6; }

mkdir -p srv; serve scout3
(cd srv && python3 -m http.server 8000 --bind 0.0.0.0 >/dev/null 2>&1 &)

adb root; sleep 3
# UK phone: en-GB, 24-hour clock (restart the framework so the locale takes)
$A setprop persist.sys.locale en-GB
$A settings put system time_12_24 24
$A stop; sleep 2; $A start
adb wait-for-device; until [ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = 1 ]; do sleep 3; done; sleep 15
$A input keyevent KEYCODE_MENU
$A wm size; $A wm density   # native 1170 x 2532 at 480 dpi, set before boot
$A settings put global auto_time 0
$A setprop persist.sys.timezone Europe/London
$A date 122218412026.00            # Tuesday 22 Dec 2026, 18:41: when Spearfall scout 5 went out
$A settings put global sysui_demo_allowed 1
$A am broadcast -a com.android.systemui.demo -e command enter
$A am broadcast -a com.android.systemui.demo -e command clock -e hhmm 1841
$A am broadcast -a com.android.systemui.demo -e command battery -e level 100 -e plugged false
$A am broadcast -a com.android.systemui.demo -e command network -e wifi show -e level 4 -e fully true -e mobile hide -e airplane hide -e carriernetworkchange hide
$A am broadcast -a com.android.systemui.demo -e command notifications -e visible false
$A settings put secure navigation_mode 2 2>/dev/null

adb install -r app-debug.apk
$A pm grant ganda.intel android.permission.POST_NOTIFICATIONS

if [ "${MODE:-all}" = all ]; then
# 1. A decoded scout (Spearfall scout 3): objective 1, then objective 3
launch; shot scout3-obj1
tap_text Continue; tap_text Continue; shot scout3-obj3

# 2. A season's final scout (Red Horizon scout 11, as it really ran): through to the final boss
serve finale; launch; shot finale-obj1
tap_text Continue; tap_text Continue; tap_text Continue; shot finale-boss

fi
# 3. New intel: a newly decoded week lands while Intel is closed (Spearfall scout 5)
serve finale; launch            # Intel has seen the last week (Red Horizon scout 11)
$A input keyevent KEYCODE_HOME; sleep 3
serve scout5                   # then Spearfall scout 5 is decoded while Intel is closed
$A am broadcast -n ganda.intel/com.gandalondon.intel.CheckNow   # Intel's own background check, run now
sleep 15
$A dumpsys notification --noredact | grep -A3 "ganda.intel" | head -20
$A am broadcast -n ganda.intel/com.gandalondon.intel.PlainWallpaper; sleep 5   # plain charcoal, no light shapes
$A settings put global user_switcher_enabled 0                                  # no user icon on the lock screen
$A dumpsys battery unplug; $A dumpsys battery set level 100                     # not on charge, so no "Charged" line
$A locksettings set-pin 1234 || true
$A input keyevent KEYCODE_SLEEP; sleep 3; $A input keyevent KEYCODE_WAKEUP; sleep 4
$A am broadcast -a com.android.systemui.demo -e command clock -e hhmm 1841
$A am broadcast -a com.android.systemui.demo -e command network -e wifi show -e level 4 -e fully true -e mobile hide -e airplane hide
shot lock-notification
cp jobs.txt ui.xml $OUT/ 2>/dev/null
ls -la $OUT
adb emu kill || true
