#!/usr/bin/env bash
# اجرای headless همان کد GameView و ثبت تصاویر واقعی از صفحات بازی
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
rm -rf build/preview
mkdir -p build/preview
mapfile -d '' SRC < <(find preview/shim app/src/com/lightrift/game/core \
  app/src/com/lightrift/game/ui app/src/com/lightrift/game/audio -name '*.java' -print0)
javac -encoding UTF-8 -d build/preview "${SRC[@]}" preview/PreviewMain.java preview/UiTest.java
java -cp build/preview UiTest
java -cp build/preview PreviewMain
