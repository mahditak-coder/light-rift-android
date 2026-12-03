#!/usr/bin/env bash
# تست headless موتور نور و پنج مرحله (بدون وابستگی به اندروید)
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
rm -rf build/test
mkdir -p build/test
javac -d build/test \
  app/src/com/lightrift/game/core/Direction.java \
  app/src/com/lightrift/game/core/Level.java \
  app/src/com/lightrift/game/core/Levels.java \
  app/src/com/lightrift/game/core/BeamTracer.java \
  app/src/com/lightrift/game/core/Session.java \
  tests/EngineTest.java
java -cp build/test EngineTest
