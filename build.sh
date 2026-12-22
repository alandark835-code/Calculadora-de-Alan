#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
: "${ANDROID_HOME:?Define ANDROID_HOME}"
: "${JAVA_HOME:?Define JAVA_HOME}"
export PATH="$JAVA_HOME/bin:$PATH"

BUILD_TOOLS="$ANDROID_HOME/build-tools/34.0.0"
PLATFORM="$ANDROID_HOME/platforms/android-34/android.jar"
OUT="$ROOT/app/build/manual"
TEST_CLASSES="$OUT/test-classes"
KEYSTORE="$ROOT/app/build/debug.keystore"
APK_DIR="$ROOT/app/build/outputs/apk/debug"
APK="$APK_DIR/Calculadora-de-Alan.apk"

rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex" "$TEST_CLASSES" "$APK_DIR" "$ROOT/dist"

javac -d "$TEST_CLASSES" \
    "$ROOT/app/src/main/java/com/alan/calculadora/CalculatorEngine.java" \
    "$ROOT/app/src/test/java/com/alan/calculadora/CalculatorEngineTest.java"
java -cp "$TEST_CLASSES" com.alan.calculadora.CalculatorEngineTest

"$BUILD_TOOLS/aapt2" compile --dir "$ROOT/app/src/main/res" -o "$OUT/resources.zip"
"$BUILD_TOOLS/aapt2" link \
    -o "$OUT/unsigned.apk" \
    -I "$PLATFORM" \
    --manifest "$ROOT/app/src/main/AndroidManifest.xml" \
    --java "$OUT/gen" \
    --min-sdk-version 23 \
    --target-sdk-version 34 \
    --version-code 2 \
    --version-name "2.0" \
    "$OUT/resources.zip"

find "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
echo "$ROOT/app/src/main/java/com/alan/calculadora/MainActivity.java" >> "$OUT/sources.txt"
echo "$ROOT/app/src/main/java/com/alan/calculadora/CalculatorEngine.java" >> "$OUT/sources.txt"
javac -source 8 -target 8 -bootclasspath "$PLATFORM" -classpath "$PLATFORM" \
    -d "$OUT/classes" @"$OUT/sources.txt"

"$BUILD_TOOLS/d8" --lib "$PLATFORM" --min-api 23 --output "$OUT/dex" \
    $(find "$OUT/classes" -name '*.class')
(cd "$OUT/dex" && zip -q "$OUT/unsigned.apk" classes.dex)
"$BUILD_TOOLS/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

if [ ! -f "$KEYSTORE" ]; then
    keytool -genkeypair \
        -keystore "$KEYSTORE" \
        -storepass android \
        -keypass android \
        -alias calculadora \
        -keyalg RSA \
        -keysize 2048 \
        -validity 10000 \
        -dname "CN=Calculadora de Alan"
fi

"$BUILD_TOOLS/apksigner" sign \
    --ks "$KEYSTORE" \
    --ks-pass pass:android \
    --key-pass pass:android \
    --out "$APK" \
    "$OUT/aligned.apk"
"$BUILD_TOOLS/apksigner" verify "$APK"
cp "$APK" "$ROOT/dist/Calculadora-de-Alan.apk"
echo "APK: $APK"
