#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")"
MODE=${1:-install}
[[ "$MODE" == install || "$MODE" == --build-only ]] || { echo 'Usage: ./install.sh [--build-only]'; exit 2; }
for cmd in java javac keytool curl unzip zip sha256sum; do command -v "$cmd" >/dev/null || { echo 'Missing prerequisites. On Arch: sudo pacman -S --needed jdk-openjdk curl unzip zip android-tools'; exit 1; }; done
export ANDROID_HOME="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/.local/share/custodian-android-sdk}}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
SDK="$ANDROID_HOME"; BT="$SDK/build-tools/35.0.0"; JAR="$SDK/platforms/android-35/android.jar"
mkdir -p "$SDK" build
if [[ ! -x "$BT/d8" || ! -x "$BT/aapt2" || ! -x "$BT/apksigner" || ! -f "$JAR" ]]; then
  SM="$SDK/cmdline-tools/latest/bin/sdkmanager"
  if [[ ! -x "$SM" ]]; then
    echo 'Downloading official Android SDK command-line tools (182 MB)...'
    TMP=$(mktemp -d); trap 'rm -rf "$TMP"' EXIT
    curl --fail --location --retry 2 --proto '=https' -o "$TMP/tools.zip" https://dl.google.com/android/repository/commandlinetools-linux-15859902_latest.zip
    echo '4e4c464f145a7512b57d088ac6c278c03c9eea610886b35a5e0804e74eedf583  '"$TMP/tools.zip" | sha256sum -c -
    unzip -q "$TMP/tools.zip" -d "$TMP"
    mkdir -p "$SDK/cmdline-tools"
    if [[ -e "$SDK/cmdline-tools/latest" ]]; then echo 'Existing incomplete SDK tools. Set ANDROID_HOME to a fresh directory.'; exit 1; fi
    mv "$TMP/cmdline-tools" "$SDK/cmdline-tools/latest"
  fi
  echo 'Android SDK licenses may require your acceptance.'
  "$SM" --sdk_root="$SDK" --licenses
  "$SM" --sdk_root="$SDK" 'platforms;android-35' 'build-tools;35.0.0' 'platform-tools'
fi
rm -rf build/classes build/dex build/generated build/res.zip build/unsigned.apk build/aligned.apk
mkdir -p build/classes build/dex build/generated
"$BT/aapt2" compile --dir res -o build/res.zip
"$BT/aapt2" link -I "$JAR" --manifest AndroidManifest.xml --java build/generated -o build/unsigned.apk build/res.zip
javac --release 8 -encoding UTF-8 -classpath "$JAR" -d build/classes $(find src build/generated -name '*.java' -print)
"$BT/d8" --lib "$JAR" --min-api 26 --output build/dex $(find build/classes -name '*.class' -print)
(cd build/dex && zip -q ../unsigned.apk classes.dex)
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk
KEYDIR="${XDG_DATA_HOME:-$HOME/.local/share}/custodian-launcher"; mkdir -p "$KEYDIR"; chmod 700 "$KEYDIR"
KEY="$KEYDIR/local-release.p12"; PASS="$KEYDIR/signing-password"
if [[ ! -f "$KEY" ]]; then
  umask 077; [[ -f "$PASS" ]] || { head -c 32 /dev/urandom | od -An -tx1 | tr -d ' \n' > "$PASS"; }
  keytool -genkeypair -keystore "$KEY" -storetype PKCS12 -storepass:file "$PASS" -alias custodian -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=CUSTODIAN Local Launcher'
fi
[[ -f "$PASS" ]] || { echo 'Missing local signing password; restore it from backup.'; exit 1; }
"$BT/apksigner" sign --ks "$KEY" --ks-key-alias custodian --ks-pass "file:$PASS" --out build/Headache-Launcher-v2.3.1.apk build/aligned.apk
"$BT/apksigner" verify --verbose build/Headache-Launcher-v2.3.1.apk
sha256sum build/Headache-Launcher-v2.3.1.apk > build/SHA256SUMS
printf '\nAPK ready: %s/build/Headache-Launcher-v2.3.1.apk\n' "$PWD"
[[ "$MODE" != --build-only ]] || exit 0
ADB=$(command -v adb || true); ADB=${ADB:-$SDK/platform-tools/adb}; [[ -x "$ADB" ]] || { echo 'Install android-tools and reconnect your phone.'; exit 1; }
"$ADB" get-state | grep -qx device || { echo 'Connect one unlocked phone, approve USB debugging, then rerun.'; exit 1; }
SERIAL=$("$ADB" get-serialno); USER_ID=$("$ADB" shell am get-current-user | tr -d '\r'); [[ "$USER_ID" =~ ^[0-9]+$ ]] || exit 1
STATE="$KEYDIR/home-$(printf '%s:%s' "$SERIAL" "$USER_ID" | sha256sum | cut -c1-20).txt"
if [[ ! -f "$STATE" ]]; then
  OLD=$("$ADB" shell cmd package resolve-activity --brief --user "$USER_ID" -a android.intent.action.MAIN -c android.intent.category.HOME | tr -d '\r' | tail -n1)
  printf '%s\n' "$OLD" > "$STATE"
fi
"$ADB" install -r --user "$USER_ID" build/Headache-Launcher-v2.3.1.apk
if "$ADB" shell cmd package set-home-activity --user "$USER_ID" com.custodian.field/.FieldActivity && "$ADB" shell cmd package resolve-activity --brief --user "$USER_ID" -a android.intent.action.MAIN -c android.intent.category.HOME | tr -d '\r' | tail -n1 | grep -q '^com\.custodian\.field/'; then
  "$ADB" shell input keyevent KEYCODE_HOME
else
  "$ADB" shell am start --user "$USER_ID" -a android.settings.HOME_SETTINGS
  echo 'Select Headache Launcher as your home app.'
fi
echo 'Done. Swipe up or tap the search icon.'
