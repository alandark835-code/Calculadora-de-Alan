# Calculadora-de-Alan
Una calculadora para Alan.

## Aplicación Android 4.0 — fase 3
Calculadora nativa en Kotlin, sin Gradle ni dependencias externas. La fase 3 añade copias cifradas, CSV, bloqueo biométrico y exportación de gráficas.

### Funciones
- Operaciones básicas, decimales, porcentaje, borrado y limpieza.
- Expresiones con precedencia, paréntesis, potencias, funciones científicas y constantes.
- Modo científico: raíz cuadrada, cuadrado, potencia, π, seno, coseno, tangente y logaritmo.
- Cálculos financieros: interés compuesto, cuotas de préstamo, IVA y propina.
- Estadística: media, mediana, moda y desviación estándar.
- Permutaciones y combinaciones.
- Conversor de longitud, masa, temperatura, área, volumen, velocidad, tiempo, presión, energía y datos.
- Fracciones exactas y conversión entre decimal, binario, octal y hexadecimal.
- Números complejos y matrices.
- Variables y funciones propias.
- Derivadas, integrales numéricas y gráficas de funciones.
- Historial de los últimos 50 cálculos guardado en el dispositivo.
- Widget de pantalla principal con el último resultado.
- Comandos de voz en español.
- Exportación e importación de copias de seguridad JSON.
- Multiidioma básico: español e inglés.
- Temas claro, oscuro, alto contraste, OLED y daltonismo.
- Modo presentación y tema automático según la hora.
- Bloqueo opcional con PIN y gestos de deslizar.
- Accesibilidad con descripciones y botones más grandes.
- Soporte para tabletas y Chromebooks.
- Workflow de CI para ejecutar pruebas y compilar el APK.
- Colores de acento y fondo personalizables, con opción de degradado.
- Columnas de 2, 3 o 4 y orden de botones personalizable.
- Tamaño de fuente y espaciado adjustable.
- Sonido y vibración al presionar botones.
- Gestos configurables para borrar, copiar o cambiar de modo.
- Widget con color y opción de mostrar resultado personalizables.
- Modo una mano y restauración de valores predeterminados.
- Ecuaciones lineales, cuadráticas, sistemas 2x2 y raíces numéricas.
- Regresión lineal e intervalos de confianza.
- Matrices: transpuesta, traza y autovalores 2x2.
- Voz ampliada con más números y operadores.
- Traducciones ampliadas del menú en español e inglés.
- Copias de seguridad JSON cifradas con contraseña AES-GCM.
- Exportación e importación de historial en CSV.
- Bloqueo biométrico con fallback a PIN.
- Exportación de gráficas como imagen PNG.

### Requisitos
- JDK 17
- Kotlin Compiler 1.9.24
- Android SDK Platform 34
- Android Build Tools 34.0.0

### Compilar y probar
```bash
export ANDROID_HOME=/ruta/al/android-sdk
export JAVA_HOME=/ruta/al/jdk
export KOTLIN_HOME=/ruta/al/kotlin-compiler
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
