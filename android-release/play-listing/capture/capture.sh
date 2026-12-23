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
$A wm size 1170x2532; $A wm density 480
$A settings put global auto_time 0
$A setprop persist.sys.timezone Europe/London
$A date 122218412026.00            # Tuesday 22 Dec 2026, 18:41: when Spearfall scout 5 went out
$A settings put global sysui_demo_allowed 1
$A am broadcast -a com.android.systemui.demo -e command enter
$A am broadcast -a com.android.systemui.demo -e command clock -e hhmm 1841
$A am broadcast -a com.android.systemui.demo -e command battery -e level 100 -e plugged false
$A am broadcast -a com.android.systemui.demo -e command network -e wifi show -e level 4 -e mobile show -e datatype none -e level 4
$A am broadcast -a com.android.systemui.demo -e command notifications -e visible false
$A settings put secure navigation_mode 2 2>/dev/null

adb install -r app-debug.apk
$A pm grant ganda.intel android.permission.POST_NOTIFICATIONS

# 1. A decoded scout (Spearfall scout 3): objective 1, then objective 3
launch; shot scout3-obj1
tap_text Continue; tap_text Continue; shot scout3-obj3

# 2. A season's final scout (Red Horizon scout 11, as it really ran): through to the final boss
serve finale; launch; shot finale-obj1
tap_text Continue; tap_text Continue; tap_text Continue; shot finale-boss

# 3. New intel: a newly decoded week lands while Intel is closed (Spearfall scout 5)
$A am force-stop ganda.intel
serve scout5
$A dumpsys jobscheduler ganda.intel > jobs.txt
for id in $(grep -oE 'JOB #u0a[0-9]+/[0-9]+: [0-9a-f]+ ganda.intel' jobs.txt | sed -E 's|.*/([0-9]+):.*|\1|' | sort -u); do
  $A cmd jobscheduler run -f ganda.intel $id
done
sleep 15
$A dumpsys notification --noredact | grep -A3 "ganda.intel" | head -20
$A locksettings set-pin 1234 || true
$A input keyevent KEYCODE_SLEEP; sleep 3; $A input keyevent KEYCODE_WAKEUP; sleep 4
$A am broadcast -a com.android.systemui.demo -e command clock -e hhmm 1841
shot lock-notification
$A input keyevent KEYCODE_SLEEP; sleep 2; $A input keyevent KEYCODE_WAKEUP; sleep 6; shot lock-notification-2
cp jobs.txt ui.xml $OUT/ 2>/dev/null
ls -la $OUT
