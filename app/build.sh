#!/usr/bin/env bash
# ساخت APK واقعی «شکاف نور» با ابزارهای موجود اندروید در Termux
set -euo pipefail

HERE="$(cd "$(dirname "$0")" && pwd)"
ROOT="$(cd "$HERE/.." && pwd)"
BUILD="$HERE/build"
OUT="$ROOT/output"
FRAMEWORK_RES=/system/framework/framework-res.apk
FRAMEWORK_JAR=/system/framework/framework.jar
STORE="$HERE/keystore/lightrift.jks"
STOREPASS=lightrift
ALIAS=lightrift
VERSION=2.0.0

for f in "$FRAMEWORK_RES" "$FRAMEWORK_JAR"; do
  [ -f "$f" ] || { echo "خطا: $f یافت نشد"; exit 1; }
done

rm -rf "$BUILD"
mkdir -p "$BUILD/gen" "$BUILD/classes" "$BUILD/dex" "$OUT" "$(dirname "$STORE")"

echo "[1/7] کامپایل منابع"
aapt2 compile --dir "$HERE/res" -o "$BUILD/compiled.zip"

echo "[2/7] لینک منابع و مانیفست"
aapt2 link -o "$BUILD/unsigned.apk" \
  -I "$FRAMEWORK_RES" \
  --manifest "$HERE/AndroidManifest.xml" \
  -R "$BUILD/compiled.zip" \
  --java "$BUILD/gen" \
  --min-sdk-version 21 --target-sdk-version 31 \
  --auto-add-overlay

echo "[3/7] کامپایل Java (استابهای سبک اندروید + سورس بازی)"
mapfile -d '' SOURCES < <(find "$HERE/stub" "$HERE/src" "$BUILD/gen" -name '*.java' -print0)
javac -source 8 -target 8 -Xlint:-options -encoding UTF-8 \
  -d "$BUILD/classes" "${SOURCES[@]}"

echo "[4/7] تبدیل به DEX"
mapfile -d '' CLASSES < <(find "$BUILD/classes/com" -name '*.class' -print0)
d8 --min-api 21 --lib "$FRAMEWORK_JAR" --output "$BUILD/dex" "${CLASSES[@]}"

echo "[5/7] بستهبندی APK"
cp "$BUILD/dex/classes.dex" "$BUILD/classes.dex"
(cd "$BUILD" && zip -q -X unsigned.apk classes.dex)

echo "[6/7] امضای APK"
if [ ! -f "$STORE" ]; then
  keytool -genkeypair -keystore "$STORE" -storepass "$STOREPASS" -keypass "$STOREPASS" \
    -alias "$ALIAS" -dname "CN=Light Rift, OU=AI Factory, O=Light Rift, C=IR" \
    -validity 10000 -keyalg RSA -keysize 2048 >/dev/null 2>&1
fi
APK="$OUT/LightRift-v${VERSION}.apk"
rm -f "$APK"
apksigner sign --min-sdk-version 21 \
  --ks "$STORE" --ks-pass "pass:$STOREPASS" --key-pass "pass:$STOREPASS" \
  --out "$APK" "$BUILD/unsigned.apk"

echo "[7/7] تأیید و کپی"
apksigner verify --min-sdk-version 21 --verbose "$APK" | head -12
aapt2 dump badging "$APK" | head -6
cp "$APK" "$OUT/LightRift-latest.apk"
if [ -d /sdcard/Download ]; then
  cp "$APK" "/sdcard/Download/شکاف-نور-v${VERSION}.apk" && echo "APK در پوشه Download ذخیره شد."
else
  echo "هشدار: پوشه Download در دسترس نیست."
fi
echo "APK: $APK ($(stat -c%s "$APK") bytes)"
