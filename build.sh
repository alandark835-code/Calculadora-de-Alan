#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
: "${ANDROID_HOME:?Define ANDROID_HOME}"
: "${JAVA_HOME:?Define JAVA_HOME}"
: "${KOTLIN_HOME:?Define KOTLIN_HOME}"
export PATH="$JAVA_HOME/bin:$KOTLIN_HOME/bin:$PATH"

BUILD_TOOLS="$ANDROID_HOME/build-tools/34.0.0"
PLATFORM="$ANDROID_HOME/platforms/android-34/android.jar"
OUT="$ROOT/app/build/manual"
TEST_CLASSES="$OUT/test-classes"
KEYSTORE="$ROOT/app/build/debug.keystore"
APK_DIR="$ROOT/app/build/outputs/apk/debug"
APK="$APK_DIR/Calculadora-de-Alan.apk"

rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/java-classes" "$OUT/kotlin-classes" "$OUT/dex" "$TEST_CLASSES" "$APK_DIR" "$ROOT/dist"

kotlinc \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/CalculatorEngine.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/ExpressionParser.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/FinancialCalculator.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/StatisticsCalculator.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/UnitConverter.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/Fraction.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/BaseConverter.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/ComplexNumber.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/Matrix.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/UserFunction.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/Calculus.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/VoiceParser.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/LanguageManager.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/Personalization.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/EquationSolver.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/Regression.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/BackupCrypto.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/CsvBackup.kt" \
    "$ROOT/app/src/test/kotlin/com/alan/calculadora/CalculatorEngineTest.kt" \
    -include-runtime \
    -d "$OUT/tests.jar"
java -cp "$OUT/tests.jar" com.alan.calculadora.CalculatorEngineTestKt

"$BUILD_TOOLS/aapt2" compile --dir "$ROOT/app/src/main/res" -o "$OUT/resources.zip"
"$BUILD_TOOLS/aapt2" link \
    -o "$OUT/unsigned.apk" \
    -I "$PLATFORM" \
    --manifest "$ROOT/app/src/main/AndroidManifest.xml" \
    --java "$OUT/gen" \
    --min-sdk-version 23 \
    --target-sdk-version 34 \
    --version-code 14 \
    --version-name "4.0-phase3" \
    "$OUT/resources.zip"

find "$OUT/gen" -name '*.java' > "$OUT/java-sources.txt"
javac -source 8 -target 8 -bootclasspath "$PLATFORM" -classpath "$PLATFORM" \
    -d "$OUT/java-classes" @"$OUT/java-sources.txt"

kotlinc \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/CalculatorEngine.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/ExpressionParser.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/FinancialCalculator.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/StatisticsCalculator.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/UnitConverter.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/Fraction.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/BaseConverter.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/ComplexNumber.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/Matrix.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/UserFunction.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/Calculus.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/FunctionGraphView.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/CalculatorWidgetProvider.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/VoiceParser.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/LanguageManager.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/Personalization.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/EquationSolver.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/Regression.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/BackupCrypto.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/CsvBackup.kt" \
    "$ROOT/app/src/main/kotlin/com/alan/calculadora/MainActivity.kt" \
    -classpath "$PLATFORM:$OUT/java-classes" \
    -jvm-target 1.8 \
    -d "$OUT/kotlin-classes"

jar cf "$OUT/app.jar" -C "$OUT/java-classes" . -C "$OUT/kotlin-classes" .
"$BUILD_TOOLS/d8" --lib "$PLATFORM" --min-api 23 --output "$OUT/dex" \
    "$OUT/app.jar" \
    "$KOTLIN_HOME/lib/kotlin-stdlib.jar"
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
