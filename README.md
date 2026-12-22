# Calculadora-de-Alan
Una calculadora para Alan.

## Aplicación Android
Calculadora nativa en Java con suma, resta, multiplicación, división, decimales, porcentaje, borrado y limpieza. El proyecto no necesita Gradle ni dependencias externas.

### Requisitos
- JDK 17
- Android SDK Platform 34
- Android Build Tools 34.0.0

### Compilar y probar
```bash
export ANDROID_HOME=/ruta/al/android-sdk
export JAVA_HOME=/ruta/al/jdk
./build.sh
```

El script ejecuta las pruebas de la lógica y genera:
- `app/build/outputs/apk/debug/Calculadora-de-Alan.apk`
- `dist/Calculadora-de-Alan.apk`

### Instalar
```bash
adb install -r app/build/outputs/apk/debug/Calculadora-de-Alan.apk
```

El APK incluido en `dist` está firmado con una clave de depuración. Para publicarlo en Google Play se debe firmar con la clave de producción correspondiente.
