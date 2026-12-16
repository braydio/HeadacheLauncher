#!/usr/bin/env bash
set -euo pipefail
ADB=$(command -v adb || true); ADB=${ADB:-${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/.local/share/custodian-android-sdk}}/platform-tools/adb}
"$ADB" get-state | grep -qx device
SERIAL=$("$ADB" get-serialno); USER_ID=$("$ADB" shell am get-current-user | tr -d '\r'); [[ "$USER_ID" =~ ^[0-9]+$ ]] || exit 1
KEYDIR="${XDG_DATA_HOME:-$HOME/.local/share}/custodian-launcher"
STATE="$KEYDIR/home-$(printf '%s:%s' "$SERIAL" "$USER_ID" | sha256sum | cut -c1-20).txt"
OLD=''; [[ ! -f "$STATE" ]] || OLD=$(cat "$STATE")
if [[ "$OLD" =~ ^[a-zA-Z0-9_.]+/[a-zA-Z0-9_.$]+$ && "$OLD" != com.custodian.field/* && "$OLD" != android/* ]] && "$ADB" shell cmd package set-home-activity --user "$USER_ID" "$OLD" && [[ $("$ADB" shell cmd package resolve-activity --brief --user "$USER_ID" -a android.intent.action.MAIN -c android.intent.category.HOME | tr -d '\r' | tail -n1) == "$OLD" ]]; then
  "$ADB" shell input keyevent KEYCODE_HOME
  if [[ ${1:-} == --remove ]]; then "$ADB" shell pm uninstall --user "$USER_ID" com.custodian.field; fi
else
  "$ADB" shell am start --user "$USER_ID" -a android.settings.HOME_SETTINGS
  echo 'Select your previous launcher in the phone settings. Uninstall Headache Launcher manually if desired.'
fi
