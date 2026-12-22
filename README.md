# Calculadora-de-Alan
Una calculadora para Alan.

## Aplicación Android 3.0 — fase 8
Proyecto en Kotlin. La fase 8 añade modo presentación, tema automático, conversor ampliado, daltonismo, bloqueo PIN, gestos y soporte para tabletas.

### Funciones disponibles
- Suma, resta, multiplicación, división y decimales.
- Porcentaje, borrado y limpieza.
- Modo científico: raíz cuadrada, cuadrado, potencia, π, seno, coseno, tangente y logaritmo.
- Expresiones como `2 + 3 * 4`, `(2 + 3) * 4` y `sqrt(9) + sin(30)`.
- Entrada de expresiones completas desde el menú Más.
- Cálculos financieros: interés compuesto, cuotas de préstamo, IVA y propina.
- Estadística: media, mediana, moda y desviación estándar.
- Permutaciones y combinaciones.
- Conversor de longitud, masa y temperatura.
- Fracciones exactas con operaciones básicas.
- Conversión entre decimal, binario, octal y hexadecimal.
- Números complejos: operaciones, módulo y argumento.
- Matrices: suma, multiplicación, determinante e inversa.
- Variables y funciones propias.
- Derivadas e integrales numéricas.
- Gráficas de funciones.
- Widget de pantalla principal con el último resultado.
- Comandos de voz en español.
- Exportación e importación de copias de seguridad JSON.
- Descripciones para lectores de pantalla y botones más grandes.
- Multiidioma básico: español e inglés.
- Temas claro, oscuro, alto contraste y OLED.
- Workflow de CI para ejecutar pruebas y compilar el APK.
- Modo presentación con letras y botones más grandes.
- Tema automático según la hora del día.
- Tema para daltonismo.
- Conversor ampliado: área, volumen, velocidad, tiempo, presión, energía y datos.
- Bloqueo opcional con PIN.
- Gestos de deslizar para borrar o copiar.
- Soporte para tabletas y Chromebooks.
- Historial de los últimos 50 cálculos guardado en el dispositivo.
- Tema claro u oscuro.
- Expresión visible mientras se escribe.
- Copiado del resultado al portapapeles.

Las demás funciones anunciadas para la 3.0 se agregarán en fases posteriores.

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
