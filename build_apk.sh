#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="/home/antigravity/the-wild-sovereign"
ANDROID_DIR="$PROJECT_DIR/android"
BUILD_DIR="$ANDROID_DIR/build"
SDK="/opt/android-sdk"
BUILD_TOOLS="$SDK/build-tools/35.0.0"
PLATFORM="$SDK/platforms/android-35/android.jar"
KEYSTORE="$ANDROID_DIR/the-wild-sovereign.jks"
OUT_APK="$PROJECT_DIR/website/downloads/TheWildSovereign-v1.0.0.apk"

rm -rf "$BUILD_DIR"
mkdir -p "$BUILD_DIR/compiled" "$BUILD_DIR/gen" "$BUILD_DIR/classes" "$BUILD_DIR/dex" "$(dirname "$OUT_APK")"

echo "[1/6] Compiling Android resources with aapt2..."
"$BUILD_TOOLS/aapt2" compile --dir "$ANDROID_DIR/res" -o "$BUILD_DIR/compiled/resources.zip"

echo "[2/6] Linking resources and generating R.java..."
"$BUILD_TOOLS/aapt2" link \
  -o "$BUILD_DIR/unsigned-unaligned.apk" \
  -I "$PLATFORM" \
  --manifest "$ANDROID_DIR/AndroidManifest.xml" \
  --java "$BUILD_DIR/gen" \
  --auto-add-overlay \
  "$BUILD_DIR/compiled/resources.zip"

echo "[3/6] Compiling Java sources..."
javac --release 11 \
  -classpath "$PLATFORM" \
  -d "$BUILD_DIR/classes" \
  "$BUILD_DIR/gen/com/abishek/thewildsovereign/R.java" \
  "$ANDROID_DIR/src/com/abishek/thewildsovereign/MainActivity.java" \
  "$ANDROID_DIR/src/com/abishek/thewildsovereign/WebViewActivity.java"

echo "[4/6] Converting bytecode to DEX with d8..."
"$BUILD_TOOLS/d8" \
  --lib "$PLATFORM" \
  --output "$BUILD_DIR/dex" \
  $(find "$BUILD_DIR/classes" -name '*.class')

echo "[5/6] Adding classes.dex and aligning APK..."
cp "$BUILD_DIR/dex/classes.dex" "$BUILD_DIR/classes.dex"
(cd "$BUILD_DIR" && zip -q -u unsigned-unaligned.apk classes.dex)
"$BUILD_TOOLS/zipalign" -f -p 4 "$BUILD_DIR/unsigned-unaligned.apk" "$BUILD_DIR/aligned.apk"

echo "[6/6] Signing and verifying APK..."
if [ ! -f "$KEYSTORE" ]; then
  keytool -genkeypair -v \
    -keystore "$KEYSTORE" \
    -storetype PKCS12 \
    -alias sovereign \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass wildsovereign \
    -keypass wildsovereign \
    -dname "CN=The Wild Sovereign, O=Abishek, C=IN" >/dev/null 2>&1
fi

"$BUILD_TOOLS/apksigner" sign \
  --ks "$KEYSTORE" \
  --ks-key-alias sovereign \
  --ks-pass pass:wildsovereign \
  --key-pass pass:wildsovereign \
  --out "$OUT_APK" \
  "$BUILD_DIR/aligned.apk"

"$BUILD_TOOLS/apksigner" verify --verbose "$OUT_APK"
ls -lh "$OUT_APK"
sha256sum "$OUT_APK"
