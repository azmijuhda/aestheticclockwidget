#!/usr/bin/env bash
set -euo pipefail

PROJ_DIR="$(cd "$(dirname "$0")" && pwd)"
SDK_DIR="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Library/Android/sdk}}"
BUILD_TOOLS_VER="${ANDROID_BUILD_TOOLS:-35.0.0}"
PLATFORM_VER="${ANDROID_PLATFORM:-android-30}"

BT="$SDK_DIR/build-tools/$BUILD_TOOLS_VER"
PLAT="$SDK_DIR/platforms/$PLATFORM_VER/android.jar"

if [ -z "${JAVA_HOME:-}" ] && [ -d "/Applications/Android Studio.app/Contents/jbr/Contents/Home" ]; then
  export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
fi
if [ -n "${JAVA_HOME:-}" ]; then
  export PATH="$JAVA_HOME/bin:$PATH"
fi

rm -rf "$PROJ_DIR/build"
mkdir -p "$PROJ_DIR/build/gen" "$PROJ_DIR/build/classes" "$PROJ_DIR/build/dex"

"$BT/aapt2" compile --dir "$PROJ_DIR/res" -o "$PROJ_DIR/build/res.zip"
"$BT/aapt2" link -I "$PLAT" --manifest "$PROJ_DIR/AndroidManifest.xml" \
  -A "$PROJ_DIR/assets" --java "$PROJ_DIR/build/gen" \
  -o "$PROJ_DIR/build/unsigned.apk" "$PROJ_DIR/build/res.zip"

find "$PROJ_DIR/src" "$PROJ_DIR/build/gen" -name "*.java" > "$PROJ_DIR/build/sources.txt"
javac -source 8 -target 8 -cp "$PLAT" -d "$PROJ_DIR/build/classes" @"$PROJ_DIR/build/sources.txt"
"$BT/d8" --lib "$PLAT" --min-api 26 --output "$PROJ_DIR/build/dex" $(find "$PROJ_DIR/build/classes" -name "*.class")

(cd "$PROJ_DIR/build/dex" && zip -r "$PROJ_DIR/build/unsigned.apk" classes.dex >/dev/null)
"$BT/zipalign" -f -p 4 "$PROJ_DIR/build/unsigned.apk" "$PROJ_DIR/build/aligned.apk"

KEYSTORE="${KEYSTORE_PATH:-$HOME/.android/debug.keystore}"
if [ ! -f "$KEYSTORE" ]; then
  mkdir -p "$(dirname "$KEYSTORE")"
  keytool -genkey -v -keystore "$KEYSTORE" -storepass android \
    -alias androiddebugkey -keypass android -keyalg RSA \
    -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
fi

OUT_APK="$PROJ_DIR/build/AestheticClockWidget.apk"
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass pass:android --key-pass pass:android \
  --out "$OUT_APK" "$PROJ_DIR/build/aligned.apk"
"$BT/apksigner" verify "$OUT_APK"

echo "Built: $OUT_APK"
ls -lh "$OUT_APK"
