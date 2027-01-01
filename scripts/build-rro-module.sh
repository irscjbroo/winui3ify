#!/usr/bin/env bash
set -euo pipefail

# Builds signed 4K-aligned WinUI3ifyFrameworkOverlay.apk and WinUI3ifySystemUIOverlay.apk
# and packages them into the strictly systemless KernelSU module WinUI3ify-FluentRRO.zip.

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SDK_DIR="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/opt/android-sdk}}"

if [[ ! -d "$SDK_DIR" ]]; then
  echo "ERROR: Android SDK not found at $SDK_DIR" >&2
  exit 1
fi

BUILD_TOOLS_DIR="$(find "$SDK_DIR/build-tools" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -n 1)"
AAPT2="$BUILD_TOOLS_DIR/aapt2"
ZIPALIGN="$BUILD_TOOLS_DIR/zipalign"
APKSIGNER="$BUILD_TOOLS_DIR/apksigner"

ANDROID_JAR=""
for api in 36 35 34; do
  if [[ -f "$SDK_DIR/platforms/android-$api/android.jar" ]]; then
    ANDROID_JAR="$SDK_DIR/platforms/android-$api/android.jar"
    break
  fi
done

if [[ -z "$ANDROID_JAR" ]]; then
  echo "ERROR: No android.jar found for API 34-36 under $SDK_DIR/platforms" >&2
  exit 1
fi

echo "==> Using build-tools: $BUILD_TOOLS_DIR"
echo "==> Using android.jar: $ANDROID_JAR"

WORK_DIR="$ROOT_DIR/build/rro-work"
OUT_DIR="$ROOT_DIR/build/outputs/ksu"
STAGE_DIR="$WORK_DIR/module-stage"
KEYSTORE_PATH="$WORK_DIR/rro-debug.jks"
KEY_ALIAS="winui3ify-rro"
KEY_PASS="winui3ify"

rm -rf "$WORK_DIR"
mkdir -p "$WORK_DIR" "$OUT_DIR" "$STAGE_DIR/system/product/overlay"

# Generate deterministic signing keystore for RRO overlay APKs
keytool -genkeypair -v \
  -keystore "$KEYSTORE_PATH" \
  -storepass "$KEY_PASS" \
  -keypass "$KEY_PASS" \
  -alias "$KEY_ALIAS" \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -dname "CN=WinUI3ify Fluent RRO, OU=FOSS, O=WinUI3ify, L=Android, C=US" \
  >/dev/null 2>&1

build_rro_apk() {
  local name="$1"
  local src_dir="$2"
  local apk_out="$3"

  local compiled_zip="$WORK_DIR/${name}-compiled.zip"
  local unaligned_apk="$WORK_DIR/${name}-unaligned.apk"
  local aligned_apk="$WORK_DIR/${name}-aligned.apk"

  echo "==> Compiling RRO resources: $name"
  "$AAPT2" compile --dir "$src_dir/res" -o "$compiled_zip"

  echo "==> Linking RRO APK: $name"
  "$AAPT2" link \
    -o "$unaligned_apk" \
    -I "$ANDROID_JAR" \
    --manifest "$src_dir/AndroidManifest.xml" \
    --auto-add-overlay \
    --min-sdk-version 34 \
    --target-sdk-version 35 \
    "$compiled_zip"

  echo "==> Aligning (4K page-aligned) & signing: $name"
  "$ZIPALIGN" -f -p 4 "$unaligned_apk" "$aligned_apk"
  "$APKSIGNER" sign \
    --ks "$KEYSTORE_PATH" \
    --ks-key-alias "$KEY_ALIAS" \
    --ks-pass "pass:$KEY_PASS" \
    --key-pass "pass:$KEY_PASS" \
    --v1-signing-enabled true \
    --v2-signing-enabled true \
    --v3-signing-enabled true \
    --v4-signing-enabled false \
    --out "$apk_out" \
    "$aligned_apk"

  "$APKSIGNER" verify --verbose "$apk_out" >/dev/null
  echo "    Verified signed RRO APK: $apk_out"
}

build_rro_apk \
  "framework-overlay" \
  "$ROOT_DIR/rro-module/framework-overlay" \
  "$STAGE_DIR/system/product/overlay/WinUI3ifyFrameworkOverlay.apk"

build_rro_apk \
  "systemui-overlay" \
  "$ROOT_DIR/rro-module/systemui-overlay" \
  "$STAGE_DIR/system/product/overlay/WinUI3ifySystemUIOverlay.apk"

cp "$ROOT_DIR/rro-module/ksu-template/module.prop" "$STAGE_DIR/module.prop"
cp "$ROOT_DIR/rro-module/ksu-template/customize.sh" "$STAGE_DIR/customize.sh"
chmod 0644 "$STAGE_DIR/module.prop" "$STAGE_DIR/customize.sh"

ZIP_PATH="$OUT_DIR/WinUI3ify-FluentRRO.zip"
rm -f "$ZIP_PATH"

(
  cd "$STAGE_DIR"
  python3 -c "
import os, zipfile
zip_path = '$ZIP_PATH'
with zipfile.ZipFile(zip_path, 'w', compression=zipfile.ZIP_DEFLATED) as zf:
    for root, dirs, files in os.walk('.'):
        dirs.sort()
        files.sort()
        for f in files:
            full = os.path.join(root, f)
            arc = os.path.relpath(full, '.')
            zf.write(full, arc)
"
)

echo "==> Packaged KernelSU module: $ZIP_PATH"
ls -lh "$ZIP_PATH"
